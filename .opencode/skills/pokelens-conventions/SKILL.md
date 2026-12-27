---
name: PokeLens Conventions
description: Use on EVERY request in the PokeLens Android project — implementing features, fixing bugs, refactoring, adding dependencies, writing tests, updating docs, or reviewing code. Enforces Clean Architecture, MVI/UDF, SOLID, Paging 3, multi-module boundaries, Kotest/Kover, and verification.
---

# PokeLens Conventions

**Step 0: read root `AGENTS.md` first.** It is the single source of truth (auto-loaded each session). All rules, locked decisions, module map, SOLID mapping, and API pitfalls live there.

## Mandatory routing on every request

1. **User names a feature only** → agent decides UI and implements architecture, logic, tests, and verification without asking for UI details.
2. Follow `AGENTS.md` §0–§10; mirror `:feature:pokemonlist` end-to-end (Contract → ViewModel → Route → Screen → Kotest test).
3. Declare any new dependency in `gradle/libs.versions.toml` first — no inline versions.
4. Verify with `./gradlew check -q` (quiet; includes ktlint, Detekt, Lint, Kotest, Kover gate ≥25%) before reporting done.
5. **Never commit or push** — owner handles git.

## Locked stack (do not re-experiment)

`juniar.nicolas.pokelens` · Java 21 toolchain · `minSdk 29` / `compileSdk=targetSdk 37` · Gradle 8.14.5 · AGP 8.13.2 · Kotlin 2.2.21 · Hilt 2.58 · lifecycle 2.10.0 · Paging 3.5.3 · Room 2.8.5 · Coil 2.7.0 · Compose BOM 2026.06.01 · Navigation 3 (1.2.1) · Kotest 6.2.4 + Turbine 1.2.1 · Kover 0.9.11.

## Contract recap

- **Single Activity + bottom nav:** `MainActivity` → `PokeLensApp()` → one `NavDisplay` with typed `@Serializable PokeLensDestination`, tabs Pokemon & Favorites.
- **MVI + UDF:** `UiState` (`StateFlow` via `stateIn`), `UiIntent`, `UiEffect` (`Channel`, consumed once in `Route` with `lifecycle.repeatOnLifecycle`); stateless `Screen`.
- **Data:** Retrofit DTO → Domain → Room Entity; Room SSOT via `Pager` + `PokemonRemoteMediator`; `AppResult` + sealed `DataError`, mapped once in `DataErrorUi.kt`.
- **DI & SOLID:** constructor-injected interfaces from `:core:domain`; narrow interfaces/callbacks; single responsibility per class.

## High-frequency API pitfalls (details in AGENTS.md §11)

- `items(count = pagingItems.itemCount, key = pagingItems.itemKey { ... })` — no `items(LazyPagingItems)` extension.
- `import androidx.paging.map as mapPagingData` to avoid `Flow.map` clash.
- `Icons.Filled.Star` / `Icons.Outlined.Star` (no `StarBorder` in core).
- `@TypeConverters` annotation required on `@Database` for KSP; `object` converter.
- `import kotlinx.serialization.encodeToString` / `decodeFromString` for reified calls.
- AGP 9 is NOT compatible with current KSP/Hilt here — stay on AGP 8.13.2.

For full rules, SOLID mapping, and decision log see `AGENTS.md`; for implemented features see `README.md → Progress`.
