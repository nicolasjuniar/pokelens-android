---
name: PokeLens Conventions
description: Use on EVERY request in the PokeLens Android project — implementing features, fixing bugs, refactoring, adding dependencies, writing tests, updating docs, or reviewing code. Enforces Clean Architecture, MVI/UDF, multi-module boundaries, and verification.
---

# PokeLens Conventions

**Step 0: read `AGENTS.md` at the repository root before doing anything.** It is the single source of truth. Never rely on memory or on patterns from other Android projects.

## Mandatory routing on every request

1. Read root `AGENTS.md` and follow §0 Non-negotiable rules.
2. Identify the affected module(s) and respect §1 dependency rule (`feature` → `domain`/`model`/`common`; never `network`/`database`/`data` from features).
3. When implementing a feature, read the reference feature (`:feature:pokemonlist`) end-to-end and mirror its Contract / ViewModel / Route / Screen / Test structure.
4. When adding a dependency, declare it in `gradle/libs.versions.toml` first — no inline versions.
5. Verify with `./gradlew check` before reporting work as done.
6. **Never commit or push** unless the user explicitly asks. The project owner handles git.

## Contract recap

- **MVI + UDF:** immutable `UiState`, one-shot `UiIntent`, one-shot `UiEffect` consumed once in `...Route`; `StateFlow` via `stateIn`; `collectAsStateWithLifecycle()`.
- **Data:** Retrofit DTO → Domain model → Room Entity; Room is the single source of truth; `AppResult` + sealed `DataError` mapped once at the repository boundary.
- **DI:** Hilt; ViewModels inject interfaces from `:core:domain`; `@HiltViewModel` only in feature modules.
- **UI:** Compose + Material 3, Single Activity, Navigation 3 typed `@Serializable` routes, `enableEdgeToEdge()`.
- **Testing:** Kotest + Turbine + `TestDispatcher`; shared fakes in `:core:testing`; Kover XML via `./gradlew koverXmlReport`.
- **Toolchain:** Java toolchain 21, `minSdk 29`, `compileSdk`/`targetSdk 37`, Gradle wrapper.

For the full rules see `AGENTS.md`; for implemented features see `README.md → Progress`.
