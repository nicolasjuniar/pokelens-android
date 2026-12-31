# AGENTS.md — PokeLens

PokeLens is a **fan-made, portfolio-only Android app** powered by [PokeAPI](https://pokeapi.co/).
Not affiliated with Nintendo / Game Freak / The Pokémon Company. Not distributed commercially.

This file is the **single source of truth for agents** working in this repository.
Read it before writing or changing any code. When in doubt, follow the existing code over your preferences.

---

## 0. Non-negotiable rules

1. **User only names the feature.** The agent consults `AGENTS.md` + skill `agentic-conventions`, decides the UI, and implements architecture, logic, tests, and verification without asking for UI details. User reviews architecture & decisions.
2. **Mirror the reference feature.** Before adding a screen/feature, read `:feature:pokemonlist` end-to-end and copy its Contract / ViewModel / Route / Screen / Test structure. Do not invent a new pattern per feature.
3. **Every dependency is declared in `gradle/libs.versions.toml` first** — no inline versions in module scripts.
4. **No hardcoded versions, SDK values, URLs, or UI text** in `build.gradle.kts` or Composables.
5. **SOLID is mandatory** (see §10). No god ViewModels, no concrete dependencies in features, no duplicated logic.
6. **Do not skip checks.** Run `./gradlew check -q` before reporting work as done.
7. **Keep this file, the skill, and `README.md → Progress` in sync** whenever a module, boundary, or contract changes.
8. **Never commit or push.** The project owner handles git.

---

## 1. Architecture: Clean Architecture + Multi-module

Dependency rule: **inner layers never know about outer layers** (`feature` → `domain` → `model/common`; `data` implements `domain`).

```
:app                     Single Activity, @HiltAndroidApp, bottom navigation, NavDisplay (Navigation 3)
:core:model              Pure Kotlin domain models & value types (no Android deps)
:core:common             DataError, AppResult, DispatcherProvider
:core:domain             Repository interfaces + UseCases
:core:network            Retrofit, DTOs, mappers, OkHttp/Retrofit Hilt module
:core:database           Room DB, Entities, DAOs, TypeConverters, Hilt module
:core:data               Repository implementations, RemoteMediator, error mapping, @Binds
:core:designsystem       Generic domain-agnostic Design System: PokeLensTheme (system/light/dark), Color/Type/Spacing/Shape tokens, atoms & molecules (`ImageThumbnail`, `InfoChip`, `LoadingIndicator`, `RetryMessage`, `EmptyStateView`), `DataErrorUi`
:core:shared             Domain-aware shared UI reused by ≥2 features: `PokemonTypeColors` (18 official type colors), `PokemonTypeBadge`, `PokemonListRow`
:core:testing            FakePokemonRepository, FakeAuthRepository, FakeSessionStorage, fixtures
:feature:auth            Splash, Login, Register (Room + DataStore + PBKDF2)
:feature:settings        LanguageSelection, Settings (language, theme, account/logout)
:feature:pokemonlist     Reference feature (Paging 3 list + favorites + bottom nav tabs)
:feature:pokemondetail   Detail screen (PokeAPI detail, favorite, stats/abilities)
:build-logic             Gradle convention plugins (see §6)
```

Rules:
- Feature modules **never** depend on `:core:network`, `:core:database`, or `:core:data`. Only `:core:domain`, `:core:model`, `:core:common`.
- Domain models are distinct from DTOs and Room Entities. Mapping happens at the boundary.
- Repository interfaces live in `:core:domain`; implementations live in `:core:data`. UI and UseCases inject **interfaces**, never implementations.
- UseCases are single-purpose and optional — do not wrap every one-line repository call in a UseCase.

---

## 2. MVI + UDF: State / Intent / Effect

Every feature follows the same contract, in a `...Contract.kt`:

```kotlin
data class XxxUiState(val favoriteIds: Set<PokemonId> = emptySet())

sealed interface XxxUiIntent {
    data class PokemonClicked(val id: PokemonId) : XxxUiIntent
}

sealed interface XxxUiEffect {
    data class NavigateToDetail(val id: PokemonId) : XxxUiEffect
    data class ShowMessage(val error: DataError) : XxxUiEffect
}
```

- `ViewModel`:
  - Exposes `val uiState: StateFlow<XxxUiState>` via `.stateIn(viewModelScope, WhileSubscribed(5_000), XxxUiState())`.
  - Exposes `val uiEffect: Flow<XxxUiEffect>` via `Channel` (or `MutableSharedFlow`), consumed once.
  - Single entry point `fun onIntent(intent: XxxUiIntent)`; `viewModelScope` only.
  - **No** `NavController`, Activity, Context, or Composable references in ViewModels.
- Composable:
  - `...Route` owns `hiltViewModel()`, collects state with `collectAsStateWithLifecycle()`, consumes `uiEffect` once via `LaunchedEffect` + `lifecycle.repeatOnLifecycle`, and passes `(XxxUiIntent) -> Unit` down.
  - `...Screen` is **stateless**: state in, intent lambda out. No business logic in UI.
- Never store `UiIntent` or `UiEffect` inside `UiState`.

---

## 3. Data flow: Room as Single Source of Truth + Paging 3

- **Pagination:** `Pager` + `PokemonRemoteMediator` + Room `PagingSource` (`PagingConfig(pageSize = 20, enablePlaceholders = false)`). `RemoteMediator` fetches `/api/v2/pokemon?offset=&limit=`, fetches missing details, upserts Room inside `withTransaction`, stores `nextOffset` in `page_meta`. UI consumes `collectAsLazyPagingItems()` + `items(count = pagingItems.itemCount, key = pagingItems.itemKey { ... })`.
- Network → map DTO → write Room → observe Room/PagingSource. UI never reads Retrofit directly.
- `DataError` (`:core:common`: `Network`, `Http(status)`, `Serialization`, `Offline`, `Unknown`) created at repository boundary; mapped once to UI text by `DataErrorUi.kt` in `:feature:pokemonlist`.
- Base URL from `BuildConfig`; OkHttp `HttpLoggingInterceptor` **debug builds only**; explicit timeouts.
- Serialization: `kotlinx.serialization` via Retrofit converter.
- **Import alias rule:** always use `import androidx.paging.map as mapPagingData` when `kotlinx.coroutines.flow.map` is also imported.

---

## 4. DI (Hilt)

- `@HiltAndroidApp` on `PokeLensApplication` in `:app`; `@AndroidEntryPoint` on `MainActivity`.
- `@Binds` for repository bindings in `:core:data`.
- `@Provides` for Retrofit/OkHttp/Room in `:core:network` / `:core:database`, `@InstallIn(SingletonComponent::class)`.
- `@HiltViewModel` only in feature modules.

---

## 5. UI (Compose + Single Activity + Bottom Navigation)

- **Exactly one Activity** (`MainActivity`): `enableEdgeToEdge()`, `setContent { PokeLensApp() }`. No other Activities.
- **One `NavDisplay`** (Navigation 3) in `:app` with typed `@Serializable : PokeLensDestination : NavKey` routes, `rememberNavBackStack`, `rememberSaveableStateHolderNavEntryDecorator()`, `rememberViewModelStoreNavEntryDecorator()`.
- Bottom navigation: `PokeLensBottomBar` with tabs **Pokemon** (`PokemonListRoute`) and **Favorites** (`FavoritesRoute`); hidden on detail destination; switching tabs clears back stack.
- **Design System / Atomic Design:** see `skills/design-system/references/atomic-design.md`. Generic domain-free atoms/molecules live in `:core:designsystem` (`ImageThumbnail`, `InfoChip`, `LoadingIndicator`, `RetryMessage`, `EmptyStateView`, `DataErrorUi`) with one `PokeLensTheme(themeMode)` (SYSTEM default, LIGHT/DARK, semantic color tokens, `Type`, `Spacing`, `Shape`) wrapping `PokeLensApp()`; domain-specific reuse (`PokemonRow`) is a **shared component**, single-screen UI stays local. No `Poke*`/`Pokemon*` component names or `:core:model` deps in design system; no hardcoded colors/dimens in features.
- Agent decides UI freely — user cares about architecture, SOLID, and consistency.

---

## 6. Build consistency

- **All versions** in `gradle/libs.versions.toml`. Zero inline version strings in module scripts.
- **Convention plugins** in `build-logic/convention/`: `pokelens.android.application`, `pokelens.android.library`, `pokelens.android.compose`, `pokelens.android.hilt`, `pokelens.android.feature`.
- Java toolchain **21**; Gradle **8.14.5**, AGP **8.13.2**, Kotlin **2.2.21**, Hilt **2.58**, lifecycle **2.10.0**, Paging **3.5.3**, Room **2.8.5**.
- `applicationId` / root `namespace`: `juniar.nicolas.pokelens`; `minSdk` **29** (Android 10); `compileSdk` & `targetSdk` **37** (`android.suppressUnsupportedCompileSdk=37.0`).
- **ktlint** + **Detekt** + Android **Lint** + **Kover verify** wired to `./gradlew check -q`.

---

## 7. Testing & coverage

- **Kotest** (StringSpec) + **Turbine** for `StateFlow`/`Flow` assertions + `TestDispatcher`/`Dispatchers.setMain`.
- Shared fakes/fixtures in `:core:testing` (`FakePokemonRepository`, `TestDispatcherProvider`, `samplePikachu`, `sampleBulbasaur`).
- Required coverage per change:
  - Boundary mappers (DTO→Domain, Entity↔Domain, Domain→UiModel)
  - UseCases with fake repositories
  - ViewModels: every `UiIntent` branch + `UiEffect` emission
  - Room DAO/DB with in-memory database (Robolectric deps ready)
  - At least one Compose UI test per key screen
- **Kover** root merges all modules (`kover(project(":..."))`). `tasks.named("check")` explicitly depends on `:koverVerify`, `:koverHtmlReport`, `:koverXmlReport` (root has no AGP plugin).
- **Excluded from unit-test coverage & HTML report** (`build.gradle.kts → excludedFromUnitTestCoverage`, rationale in §11): generated (`*Dagger*`, `*Hilt*`, `*.hilt.*`, `*.dagger.*`, `*hilt_aggregated_deps*`, `*_Factory`, `*_Impl*`, `*_MembersInjector`, `*.ComposableSingletons*`, `*DefaultImpls`), Android/Compose/DI glue (`*Activity`, `*Application`, `*AppKt*`, `*RouteKt*`, `*ScreenKt*`, `*RowKt*`, `*.di.*`, `*Module`, `*DataErrorUi*`), pure data holders (`*Dto*`, `*Entity*`, `*PokemonSummary`, `juniar.nicolas.pokelens.core.domain.repository.PokemonRepository`, `*DataError$*`), and 1-line PagingData bridging lambdas (`*observePagedPokemon$2$1`, `*pokemonPagingData$1$1`).
- **Coverage gate:** `minBound(25)` line coverage on testable classes only (measured 93.5% — 760/813 lines, 0% classes = 0; `*PreviewsKt` excluded as design-time code). Raise gradually as tests are added.
- **Mandatory unit tests:** every non-excluded class touched must have tests following `skills/android-testing/references/unit-test-recipes.md` (mappers, UseCases, ViewModel intents/effects, repository error mapping).
- **Mandatory after every feature:** run `./gradlew check -q` (generates unit-test results + HTML coverage) and report the openable path `file:///Users/a2171/project/pokelens-android/build/reports/kover/html/index.html` to the user. If `excludedFromUnitTestCoverage` changed, force fresh reports with `./gradlew :koverHtmlReport :koverXmlReport --rerun-tasks -q` (Kover can leave HTML `UP-TO-DATE` with stale numbers).
- **CI (GitHub Actions):** `./gradlew check` + upload `build/reports/kover/html/` as artifact.

---

## 8. Agent workflow

**On EVERY user request, first call `skill({ id: "agentic-conventions" })` before reading code or making changes.** This file auto-loads in every session and holds **project-specific facts**; skills in `skills/` are **generic and portable** across projects/tools. The router delegates to the smallest relevant skill (no overkill):

| Skill (generic) | Load when |
|---|---|
| `agentic-conventions` | Every request (router + `references/feature-template.md`) |
| `design-system` | UI / Compose / theme / design system (`references/atomic-design.md`) |
| `android-testing` | Tests / Kotest / Kover / 0% audit / HTML report (`references/unit-test-recipes.md`) |
| `agentic-maintenance` | Updating skills/agents/README or codifying patterns (`references/readme-maintenance.md`) |
| `kdoc-documentation` | Adding KDoc to non-obvious code (`references/kdoc-guide.md`); document WHY, skip self-explanatory code |
| `compose-previews` | Creating/changing any Compose screen or component (`references/preview-recipes.md`): add `@PreviewLightDark` on stateless Screen/components for every visible state, never on Route |

**Cross-tool registration:** canonical generic skills live in `skills/` and generic agents in `agents/` (Agent Skills open standard `agentskills.io`: `SKILL.md` with lowercase hyphenated `name` matching directory). Symlinked into `.agents/skills`, `.claude/skills`, `.opencode/skills`, `.claude/agents`, `.opencode/agents`, `~/.config/opencode/{skills,agents}`, and `~/.agents/skills` so OpenCode, Claude Code, Codex/AGENTS.md-compatible tools, and other agentic clients discover the same definitions. `CLAUDE.md` → `AGENTS.md`. Verify with `opencode api get /api/skill` and `/api/agent`. Project `opencode.json` allows the `skill` action with no approval prompt.

1. Read `AGENTS.md` → skill `agentic-conventions` → `skills/agentic-conventions/references/feature-template.md` → reference feature (`:feature:pokemonlist`).
2. State which files will change before non-trivial edits.
3. Copy the template & mirror the reference feature; make the smallest change that conforms to this contract.
4. **Fast loop:** `./gradlew :feature:<name>:testDebugUnitTest :app:compileDebugKotlin -q` (~10s). Final gate: `./gradlew check -q` once. Always `-q`; never dump verbose Gradle logs.
5. **Max 2 compile-error retries.** On the 3rd, stop and inspect the library signature / §11 pitfalls instead of guessing. Never change AGP/Kotlin/dependency versions while implementing a feature.
6. Report concisely what changed and what was verified, plus any decision needing approval.

**Consistency target:** one feature ≈ 1 template read → ~5 files → 1× `./gradlew check -q` → short report.
If a feature exceeds 3 build cycles, update `references/feature-template.md` or §11 — do not add more prose to this file.

**Self-maintenance (automatic, no user reminder):**
- After every feature (or repeated mistake/lookup) → launch `contract-maintainer` subagent to capture project-specific pitfalls in `AGENTS.md` and generic recipes in `skills/`.
- For any UI work → consult `skills/design-system/references/atomic-design.md` and launch `design-system-auditor` subagent to classify composables and guard `:core:designsystem` boundaries.
- After every finished feature or optimization → launch `readme-maintainer` subagent to sync `README.md → Progress` / coverage / agentic table.

---

## 9. Locked decisions

| Topic | Decision |
|---|---|
| Application ID | `juniar.nicolas.pokelens` |
| minSdk / targetSdk / compileSdk | `29` (Android 10) / `37` / `37` |
| Navigation | **Navigation 3** (`NavDisplay`, typed `@Serializable` routes), single Activity & single `NavDisplay` |
| Bottom navigation | Two tabs: **Pokemon** + **Favorites**, hosted in `:app` |
| Pagination | **Paging 3 + `RemoteMediator`**, Room as SSOT, manual `nextOffset` in `page_meta` |
| Hilt + multi-module nav | Hilt wiring in `:app`; `rememberViewModelStoreNavEntryDecorator()` for per-entry ViewModels |
| Serialization | `kotlinx.serialization` via Retrofit converter |
| Auth storage | Room `user` table (name, unique username, salted PBKDF2 password hash, `profile_image_path` relative filename) + DataStore Preferences session (`pokelens_session`); Room migrations 1→2 and 2→3 preserve existing data |
| Profile photo | CameraX (`PreviewView` + `ImageCapture` front camera) or Photo Picker via Settings; `ProfileImageStorage` port copies into app-private `filesDir/profile/user_<id>.jpg`, only filename stored in Room (no expiring `content://` URI) |
| Auth flow | **Lazy authentication:** Splash checks language tag only → LanguageSelection if unset, then **always Home** (guest can browse Pokemon list/detail); Login is triggered on demand when tapping Favorite (list/detail), Favorites tab, or Login in Settings. Login/Register have an explicit **Back** arrow (no "Continue as guest" button); login is pushed onto back stack so back returns to guest Home. |
| Favorites scoping | `favorite_pokemon.user_id` (Room migrations 1→2→3→4) scopes favorites per logged-in user; guests observe empty favorites, so logout never leaks the previous user's list |
| Settings & i18n | DataStore `pokelens_settings` stores `language_tag` (nullable) & `theme_mode` (default SYSTEM); app locale via `AndroidLocaleController` (`LocaleManager` 33+ / `attachBaseContext` 29–32) on pure `ComponentActivity`; English default + Indonesian `values-in`. Settings = profile hero at top (avatar + camera badge opens photo sheet) + grouped menu rows; **Language / Theme / Change Password / Photo** open `ModalBottomSheet`; Logout is a destructive menu row |
| UI ownership | Agent decides UI; user specifies feature name only and reviews architecture |
| Git policy | Owner reviews and creates commits; **never push** from an agent |

### Current state
All core + design system + `:feature:pokemonlist`, `:feature:pokemondetail`, `:feature:auth`, `:feature:settings` implemented (Room+DataStore+PBKDF2 auth, guest mode, Settings tab with language/theme/logout, Splash language gate, i18n EN/ID, bottom nav, Paging 3 list, favorites gating). Next: Compose UI tests, Room DAO in-memory test, `docs/architecture.md`, screenshots. Update `README.md → Progress` whenever a feature is completed.

---

## 10. SOLID principles (mandatory)

| Principle | How it is applied here |
|---|---|
| **S**ingle Responsibility | One class = one job: `PokeApiService` (HTTP), mapper (DTO↔Domain), `RoomConverters` (serialization), `PokemonRemoteMediator` (network paging), `PokemonRepositoryImpl` (orchestration), ViewModel (state/intent/effect), Screen (rendering) |
| **O**pen/Closed | Add new screens/features by adding modules implementing existing interfaces (`NavKey`, `PokemonRepository`), not by modifying core classes |
| **L**iskov Substitution | `FakePokemonRepository` and `PokemonRepositoryImpl` are interchangeable behind `PokemonRepository`; any consumer works with both |
| **I**nterface Segregation | Lean interfaces (`PokemonRepository`, `DispatcherProvider`, `XxxUiIntent`); `PokemonRow` takes two narrow callbacks instead of a feature-specific intent type |
| **D**ependency Inversion | High-level ViewModels/UseCases depend on `:core:domain` interfaces injected via Hilt constructors; no concrete network/DB types in features. Framework-boundary side effects (e.g. Room `withTransaction`) are wrapped in small `fun interface` ports (`TransactionRunner` in `:core:common`, Hilt-provided in `:core:database`) so they can be faked in pure JVM unit tests without Robolectric |

---

## 11. Known API pitfalls (verified in this project)

- `androidx.paging.compose.items(LazyPagingItems)` **removed** in paging-compose 3.3.6 → use `items(count = pagingItems.itemCount, key = pagingItems.itemKey { ... })`.
- `androidx.paging.map` vs `kotlinx.coroutines.flow.map` clash → alias `import androidx.paging.map as mapPagingData`.
- `material-icons-core` has `Icons.Filled.Star` / `Icons.Outlined.Star`, **not** `Icons.Rounded.StarBorder`.
- Material3 `Scaffold` has an overload without `PaddingValues` lambda → prefer `Box` + `SnackbarHost` overlay in `...Route`, and `Scaffold { padding -> }` only in `...Screen`.
- Room `@TypeConverters` must be annotated on `@Database` (with an `object` converter) for KSP schema validation; `apply` via `.addTypeConverter` alone fails KSP.
- `@ColumnInfo(name = "added_at")` needed when SQL queries use `snake_case`.
- `kotlinx.serialization` reified `encodeToString` / `decodeFromString` require `import kotlinx.serialization.encodeToString` / `decodeFromString`.
- `AppResult` is an interface → helper functions cannot be `inline`.
- AGP 9 + KSP 2.2.21 + Hilt 2.58 are incompatible → stay on AGP 8.13.2 / Gradle 8.14.5 / Kotlin 2.2.21 / Hilt 2.58.

### Compose / resource pitfalls
- Android Lint `LocalContextGetResourceValueCall`: inside Compose, never call `LocalContext.current.getString(...)` (stale on config/locale change) — hoist `stringResource(...)` into a val and use it inside callbacks/snackbars.
- An on-demand `StateFlow` gate in a ViewModel (e.g. `isLoggedIn`) must use `SharingStarted.Eagerly`; `WhileSubscribed` leaves it `false` until collected separately, causing guest-redirect bugs.
- **i18n / per-app language (verified on API 37 emulator, pure `ComponentActivity`, NO AppCompat):** Indonesian resource qualifier **must be `values-in/`**, NOT `values-id/` (`aapt2` accepts `values-id` but Android `Resources` never matches it to locale `id`, so UI stays English). `AndroidLocaleController` implements `LocaleController` with two paths: **API 33+** → framework `LocaleManager.applicationLocales = LocaleList(...)` (works directly with `ComponentActivity`, syncs with system per-app language settings); **API 29–32** → `MainActivity.attachBaseContext` wraps context via `createConfigurationContext` using stored tag resolved from `SettingsRepository`, and `apply()` calls `activeActivity.recreate()`. `PokeLensApplication.onCreate` sets `MainActivity.earlyLocaleController` so `attachBaseContext` works before Hilt field injection. `androidResources { generateLocaleConfig = true }` + `res/resources.properties` (`unqualifiedResLocale=en`) generates `LocaleConfig` with `en` & `in`. Lint `MissingTranslation` enforces Indonesian counterparts for every default string. Verify on device: `adb shell cmd locale set-app-locales <pkg> --locales ""` → pick Bahasa Indonesia → `uiautomator dump` shows Indonesian strings.

### Kover exclusion & 0% audit (recurring pitfall)
- Kotlin JVM file facades end in `Kt`: exclude `*AppKt*`, `*RouteKt*`, `*ScreenKt*`, `*RowKt*`, `*DataErrorUi*`, not just `*App` / `*Route`.
- Generated Room/Hilt nested classes need wildcard suffixes: `*_Impl*` (not `*_Impl`), `*.hilt.*`, `*.dagger.*`, `*hilt_aggregated_deps*` (case-sensitive!), `*_HiltComponents*`.
- Pure data holders have no unit-testable logic: `*Dto`, `*Dto$*`, `*Entity`, `*Entity$*`, `*PokemonSummary`, `*DataError$*`, `*UiEffect$*`, `*DefaultImpls`.
- 1-line PagingData bridging lambdas (`*observePagedPokemon$2$1`, `*pokemonPagingData$1$1`) are compiler-generated glue; exclude exact suffixes, never the enclosing repository/UseCase.
- **Never exclude real logic** (`*RepositoryImpl`, `*RemoteMediator`, `*UseCase`, `*ViewModel`, mappers) to inflate coverage — add unit tests instead.
- After every filter change, force fresh reports: `./gradlew :koverHtmlReport :koverXmlReport --rerun-tasks -q` (Kover leaves HTML `UP-TO-DATE` otherwise), then audit 0% classes:
  `python3 -c "import xml.etree.ElementTree as ET; [print(c.get('name')) for p in ET.parse('build/reports/kover/report.xml').getroot().findall('package') for c in p.findall('class') if any(x.get('type')=='LINE' and x.get('covered')=='0' for x in c.findall('counter'))]"`.
  Classify each 0% hit as *generated/glue → add exclusion* or *real logic → add unit test*.
