# AGENTS.md — PokeLens

PokeLens is a **fan-made, portfolio-only Android app** powered by [PokeAPI](https://pokeapi.co/).
Not affiliated with Nintendo / Game Freak / The Pokémon Company. Not distributed commercially.

This file is the **single source of truth for agents** working in this repository.
Read it before writing or changing any code. When in doubt, follow the existing code over your preferences.

---

## 0. Non-negotiable rules

1. **Mirror the reference feature.** Before adding a screen/feature, read one existing feature module end-to-end (`:feature:pokemonlist` is the reference) and copy its structure, naming, and state handling. Do not invent a new pattern per feature.
2. **No new dependency without asking.** Every library must be declared in `gradle/libs.versions.toml` first.
3. **No hardcoded versions, SDK values, URLs, or UI text** in module `build.gradle.kts` or Composables.
4. **Do not skip checks.** Run `./gradlew check` (or targeted tests + ktlint/Detekt) before reporting work as done.
5. **Keep this file and `docs/architecture.md` in sync** whenever a module, boundary, or contract changes.

---

## 1. Architecture: Clean Architecture + Multi-module

Dependency rule: **inner layers never know about outer layers** (`feature` → `domain` → `model/common`; `data` implements `domain`).

```
:app                     Single Activity, @HiltAndroidApp, NavHost, DI aggregation
:core:model              Pure Kotlin domain models & value types (no Android deps)
:core:common             DataError, AppResult, DispatcherProvider, shared extensions
:core:domain             Repository interfaces + UseCases
:core:network            Retrofit, DTOs, OkHttp, DTO -> Domain mappers
:core:database           Room DB, Entities, DAOs, Entity <-> Domain mappers
:core:data               Repository implementations, @Binds modules, paging source if needed
:feature:pokemonlist     Reference feature (list + filter + load more)
:feature:pokemondetail   Detail screen (stats, abilities, sprites)
:build-logic             Convention plugins (see §6)
```

Rules:
- Feature modules **never** depend on `:core:network`, `:core:database`, or `:core:data`. Only `:core:domain`, `:core:model`, `:core:common`.
- Domain models are distinct from DTOs and Room Entities. Mapping happens at the boundary (`:core:network`, `:core:database`).
- Repository interfaces live in `:core:domain`; implementations live in `:core:data`. UI and UseCases inject **interfaces**, never implementations.
- UseCases are single-purpose and optional — do not wrap every one-line repository call in a UseCase.

---

## 2. MVI + UDF: State / Intent / Effect

Every feature follows the same contract, in a `...Contract.kt`:

```kotlin
data class XxxUiState(
    val isLoading: Boolean = false,
    val items: List<XxxItem> = emptyList(),
    val error: DataError? = null,
    // ...screen-specific fields
)

sealed interface XxxUiIntent {          // user / system intentions, one-shot
    data object Load : XxxUiIntent
    data class QueryChanged(val q: String) : XxxUiIntent
}

sealed interface XxxUiEffect {          // one-shot side effects, consumed once
    data class NavigateToDetail(val id: Int) : XxxUiEffect
    data class ShowMessage(val message: UiMessage) : XxxUiEffect
}
```

- `ViewModel`:
  - Exposes `val uiState: StateFlow<XxxUiState>` via `.stateIn(viewModelScope, WhileSubscribed(5_000), XxxUiState())`.
  - Exposes `val uiEffect: Flow<XxxUiEffect>` via `Channel` (or `MutableSharedFlow`), consumed once.
  - Single entry point `fun onIntent(intent: XxxUiIntent)`; `viewModelScope` only.
  - **No** `NavController`, Activity, Context, or Composable references in ViewModels.
- Composable:
  - `...Route` owns `hiltViewModel()`, collects state with `collectAsStateWithLifecycle()`, consumes `uiEffect` in one `LaunchedEffect` + `repeatOnLifecycle`, and passes `(XxxUiIntent) -> Unit` down.
  - `...Screen` is **stateless**: state in, intent lambda out. No business logic in UI.
- Never store `UiIntent` or `UiEffect` inside `UiState`.

---

## 3. Data flow: Room as Single Source of Truth

- Network responses are **mapped → written to Room → observed from Room** (`Flow` from DAO). UI never reads Retrofit directly.
- `DataError` (sealed interface in `:core:common`: `Network`, `Http(status)`, `Serialization`, `Offline`, `Unknown`) is created at the repository boundary and mapped to UI messages by **one shared mapper**. No ad-hoc `try/catch` in ViewModels or Composables.
- Base URL from `BuildConfig`; OkHttp `HttpLoggingInterceptor` **debug builds only**; explicit timeouts.
- Serialization: `kotlinx.serialization` (Retrofit `kotlinx-serialization-json` converter).
- Pagination: see §9 open decisions.

---

## 4. DI (Hilt)

- `@HiltAndroidApp` on `PokeLensApplication` in `:app`; `@AndroidEntryPoint` on `MainActivity`.
- `@Binds` for repository bindings in `:core:data`.
- `@Provides` for Retrofit/OkHttp/Room in `:core:network` / `:core:database`, `@InstallIn(SingletonComponent::class)`.
- `@HiltViewModel` only in feature modules; inject `:core:domain` interfaces.
- If Navigation 3 + Hilt requires aggregated modules, isolate that wiring in `:app` only.

---

## 5. UI (Compose + Single Activity)

- **One Activity** (`MainActivity`): `setContent { PokeLensApp() }`, `enableEdgeToEdge()`, one `NavHost`. No other Activities.
- Typed `@Serializable` routes; no large objects passed as navigation arguments (pass IDs only).
- Navigation transitions are triggered from `UiEffect` in the route-level composable.
- All strings/colors/dimens from resources & theme; `contentDescription` for images (including Pokémon sprites).
- Prefer stateless composables + state hoisting; avoid unstable parameters where practical.

---

## 6. Build consistency

- **All versions** (AGP, Kotlin, Compose, Hilt, Retrofit, Room, Kotest, Kover, ktlint, Detekt) in `gradle/libs.versions.toml`. Zero inline version strings in module scripts.
- **Convention plugins** in `build-logic/convention/`: `pokelens.android.application`, `pokelens.android.library`, `pokelens.android.compose`, `pokelens.android.test`, `pokelens.android.feature`.
- Java toolchain **21**; Gradle **8.14.5**, AGP **8.13.2**, Kotlin **2.2.21**.
- `applicationId` / `namespace` root: `juniar.nicolas.pokelens`; `minSdk` **29** (Android 10); `compileSdk` & `targetSdk` **37**.
- Formatting & static analysis: **ktlint** + **Detekt** + Android **Lint**, wired to `./gradlew check`.
- Gradle wrapper (`gradlew`) is committed; no global Gradle install required.

---

## 7. Testing & coverage

- **Kotest** as test framework + **Turbine** for `StateFlow` assertions + `TestDispatcher` / `MainDispatcherRule`.
- Shared fakes/fixtures (fake repositories, sample DTOs/Entities) in `:core:testing` or `src/testFixtures`.
- Required coverage per change:
  - Boundary mappers (DTO→Domain, Entity↔Domain)
  - UseCases with fake repositories
  - ViewModels: every `UiIntent` branch + `UiEffect` emission
  - Room DAO/DB with in-memory database
  - At least one Compose UI test for each feature's key screen
- **Kover** enabled; coverage gate threshold set once the first feature exists (do not invent an arbitrary percentage).
- **CI (GitHub Actions)**: `./gradlew check` + Kover XML report on PR/push to main.

---

## 8. Agent workflow

**On EVERY user request, first call `skill({ id: "pokelens-conventions" })` before reading code or making changes.** This file is auto-loaded into every session; the skill is the entry point that routes every task back to this contract.

1. Read `AGENTS.md` → `docs/architecture.md` (if present) → reference feature module.
2. State which files will change before editing when the task is non-trivial.
3. Make the smallest change that conforms to this contract.
4. Run `./gradlew check` (or targeted `:module:testDebugUnitTest` + formatter/Detekt).
5. Report what changed, what was verified, and any contract decision that needs the user's approval.

---

## 9. Locked decisions

| Topic | Decision |
|---|---|
| Application ID | `juniar.nicolas.pokelens` |
| minSdk / targetSdk / compileSdk | `29` (Android 10) / `37` / `37` |
| Navigation | **Navigation 3** (typed `@Serializable` routes), single `NavHost` in `:app` |
| Pagination | **Manual offset + load more in `UiState`**, network → Room upsert (Paging 3 can be introduced later if needed) |
| Hilt + multi-module nav | Hilt wiring kept in `:app`; `:core:network`, `:core:database`, `:core:data`, `:feature:*` only declare bindings/modules |
| Serialization | `kotlinx.serialization` via Retrofit converter |
| Git policy | Owner reviews and creates commits; **never push** from an agent |

### Current state
Scaffold only: no feature logic implemented yet. `:feature:pokemonlist` will be the first feature and the reference implementation for all later features. Update `README.md → Progress` whenever a feature is completed.
