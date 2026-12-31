# PokeLens

A **full-agentic, portfolio-only Android app** that explores Pokémon data from [PokeAPI](https://pokeapi.co/).

> Fan-made project for learning and portfolio purposes. Not affiliated with, endorsed by, or connected to Nintendo, Game Freak, or The Pokémon Company.

---

## What "full agentic" means here

Every line of production code in this repository is produced by an AI coding agent following a **written, enforceable contract** — not ad-hoc prompting.

| Piece | Role |
|---|---|
| [`AGENTS.md`](AGENTS.md) | Single source of truth: module boundaries, MVI/UDF, SOLID, locked decisions, API pitfalls, workflow |
| **AGENTS.md / CLAUDE.md** | Project-specific contract (package, SDK/toolchain, locked decisions, module map, verification); `CLAUDE.md` is a symlink so Claude Code and other tools share it |
| **Generic skills (6, portable)** | Canonical sources in `skills/` following the [Agent Skills](https://agentskills.io) open standard; symlinked into `.agents/skills`, `.claude/skills`, `.opencode/skills`, `~/.agents/skills`, `~/.config/opencode/skills` for cross-tool access: |
| ↳ [`agentic-conventions`](skills/agentic-conventions/SKILL.md) | Router loaded on every request; `references/feature-template.md`, delegates to the smallest relevant skill |
| ↳ [`design-system`](skills/design-system/SKILL.md) | Generic Atomic Design / Design System, `references/atomic-design.md` |
| ↳ [`android-testing`](skills/android-testing/SKILL.md) | Kotest / Turbine / Kover, `references/unit-test-recipes.md`, 0% audit & coverage gate |
| ↳ [`agentic-maintenance`](skills/agentic-maintenance/SKILL.md) | README / skill / agent updates, `references/readme-maintenance.md` |
| ↳ [`kdoc-documentation`](skills/kdoc-documentation/SKILL.md) | Concise KDoc on non-obvious code (`references/kdoc-guide.md`); document WHY, skip self-explanatory code |
| ↳ [`compose-previews`](skills/compose-previews/SKILL.md) | Mandatory `@PreviewLightDark` on stateless screens/components (`references/preview-recipes.md`), never on Route |
| **Generic subagents (3, portable)** | Canonical sources in `agents/`, symlinked into `.claude/agents`, `.opencode/agents`, `~/.config/opencode/agents`: [`contract-maintainer`](agents/contract-maintainer.md) (contract & templates), [`design-system-auditor`](agents/design-system-auditor.md) (UI boundaries & tokens), [`readme-maintainer`](agents/readme-maintainer.md) (README sync) |
| `gradle/libs.versions.toml` | One place for every dependency & SDK version |
| `build-logic/convention/` | Convention plugins that apply the same Gradle configuration to every module |
| `ktlint` + `Detekt` + Android Lint | Automated consistency guard via `./gradlew check -q` |
| `Kotest` + `Turbine` + `Kover` | Test & coverage foundation (HTML/XML reports; gate ≥25% line coverage) |
| `.github/workflows/check.yml` | CI verification on every push / PR |

**Human role:** name the feature, define architecture decisions, review diffs, write commits, and push.
**Agent role:** consult the router skill + `AGENTS.md`, decide the UI, implement architecture/logic/tests uniformly, verify with `./gradlew check -q`, and report deviations.

This setup is intentional portfolio material: it demonstrates that an Android developer can direct agents to produce **uniform, maintainable code** instead of patchwork.

---

## Stack

- **Architecture:** Clean Architecture · Multi-module · Repository pattern · MVI + UDF (`UiState` / `UiIntent` / `UiEffect`) · SOLID
- **UI & i18n:** Jetpack Compose · Material 3 · Single Activity · Bottom Navigation · Navigation 3 · Coil · Edge-to-edge · **Design System** (`:core:designsystem`: `PokeLensTheme` system/light/dark, semantic color/typography/spacing/shape tokens, generic `ImageThumbnail`/`LoadingIndicator`/`RetryMessage` atoms & molecules) with **Atomic Design** taxonomy · English + Bahasa Indonesia (`values-in`, Android's ISO 639-1 qualifier) via framework `LocaleManager` (API 33+) / `attachBaseContext` (API 29–32), pure `ComponentActivity`; no "UIKit"
- **Auth & profile photo:** Room (`user` table: name, unique username, salted PBKDF2WithHmacSHA256 hash, `profile_image_path`) · DataStore Preferences session · CameraX (front camera) + Photo Picker → app-private `filesDir/profile/` · guest mode
- **DI:** Hilt (KSP)
- **Network:** Retrofit · OkHttp · `kotlinx.serialization`
- **Persistence & Pagination:** Room (single source of truth) · Paging 3 + `RemoteMediator`
- **Async:** Kotlin Coroutines & Flow
- **Quality:** ktlint · Detekt · Android Lint
- **Test:** Kotest · Turbine · Kover (gate ≥25% line coverage) · Compose UI Test
- **Toolchain:** JDK 21 toolchain · Gradle 8.14.5 · AGP 8.13.2 · Kotlin 2.2.21
- **SDK:** `minSdk 29` (Android 10) · `targetSdk / compileSdk 37`

---

## Modules

```
:app                     Single Activity, @HiltAndroidApp, NavHost, DI aggregation
:core:model              Pure domain models
:core:common             DataError, Result, DispatcherProvider, shared utils
:core:domain             Repository interfaces + UseCases
:core:network            Retrofit, DTOs, mappers
:core:database           Room DB, Entities, DAOs, mappers
:core:data               Repository implementations, @Binds
:core:testing            Shared fakes, fixtures, test helpers
:feature:pokemonlist     Reference feature (list + filter + load more)
:feature:pokemondetail   Detail screen
:build-logic             Gradle convention plugins
```

---

## Progress

Status is updated as each feature is completed and verified.

### Done
- [x] Agent contract (`AGENTS.md` + 4 portable generic skills + 3 generic subagents) + convention plugins + version catalog
- [x] Multi-module scaffold, Hilt application, Single Activity shell
- [x] ktlint / Detekt / Lint / Kover / Kotest setup + GitHub Actions check
- [x] `:core:common` — `AppResult`, `DataError`, `DispatcherProvider`
- [x] `:core:model` — `Pokemon`, `PokemonId`, `PokemonType`, `PokemonStat`, `PokemonPage`
- [x] `:core:domain` — `PokemonRepository`, `GetPokemonPageUseCase`, `SetFavoriteUseCase`
- [x] `:core:network` — PokeAPI service, DTOs, mappers, OkHttp/Retrofit Hilt module
- [x] `:core:database` — Room entities, DAOs, type converters, favorites & page meta
- [x] `:core:data` — repository implementation (Room as SSOT), error mapping, `@Binds`
- [x] `:core:testing` — `FakePokemonRepository`, `TestDispatcherProvider`, sample fixtures
- [x] Core unit tests (Kotest: mapper, converters, use cases, `safeCall`, `PokeApiUrl`, `PokemonRepositoryImpl`, `PokemonRemoteMediator` with hand-written fakes; 91.2% Kover — 291/319 lines, 0% classes = 0)

- [x] Paging 3 + `RemoteMediator` (PokeAPI → Room SSOT, infinite scroll)
- [x] `:feature:pokemonlist` — reference feature: Contract, ViewModel, Route, Screen, Kotest tests
- [x] Favorites tab + bottom navigation (`Pokemon` / `Favorites`) in Single Activity
- [x] Navigation 3 `NavDisplay` + typed routes + detail placeholder
- [x] Kover aggregation + coverage gate (≥25%; measured 93.5% — 760/813, 0% classes = 0)
- [x] `:core:designsystem` — `PokeLensTheme` (system/light/dark), semantic color/typography/spacing/shape tokens, generic `ImageThumbnail`/`InfoChip`/`LoadingIndicator`/`RetryMessage`/`EmptyStateView`, `DataErrorUi`
- [x] UI/UX redesign (no feature changes): official type colors + `:core:shared`, compact cards & pull-to-refresh list, type-tinted hero detail + stat bars, Settings profile hero + grouped menu rows + `ModalBottomSheet` (language/theme/password/photo/logout), branded Login/Register with leading icons & toolbar back, live validation rules, global success/error snackbars, favorites scoped per user, material-icons-extended
- [x] `compose-previews` skill + 23 `@PreviewLightDark` across all screens and DS/shared components
- [x] `:feature:pokemondetail` — PokeAPI detail (sprite, height/weight, types, abilities, base stats, favorite toggle), mirrors reference feature + Kotest tests

- [x] `:feature:auth` — Splash first-run language gate, Login (username/password + guest), Register (name/username/password/confirm), lazy login gate on favorites & change password, PBKDF2 hashing + DataStore session + Room migration 1→2, Kotest tests
- [x] `:feature:settings` — LanguageSelection first-run gate, Settings tab (language EN/ID, theme System/Light/Dark, change password, profile photo via CameraX or gallery, account + logout), DataStore settings + `LocaleController` (`LocaleManager`/`attachBaseContext`), i18n across all modules, Kotest tests

### Next
- [ ] Room DAO in-memory test (Robolectric)
- [ ] Compose UI tests for key screens
- [ ] `docs/architecture.md` (ADR / decision log)
- [ ] README screenshots & release build

---

## Build & verify

```bash
./gradlew check                 # ktlint + Detekt + Lint + unit tests
./gradlew koverXmlReport        # coverage XML
./gradlew :app:assembleDebug    # debug APK
```

Or open this folder in **Android Studio** → Sync → Run `app`.

---

## Git policy

- **Commits are created by the project owner** after reviewing the agent's diff, using conventional commit messages.
- **Push stays with the owner.** Agents never push.
- This keeps the commit history a readable, intentional portfolio narrative.

---

## Credits

Data provided by [PokeAPI](https://pokeapi.co/) (open-source, CC0-licensed Pokémon data).
