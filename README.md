# PokeLens

A **full-agentic, portfolio-only Android app** that explores Pokémon data from [PokeAPI](https://pokeapi.co/).

> Fan-made project for learning and portfolio purposes. Not affiliated with, endorsed by, or connected to Nintendo, Game Freak, or The Pokémon Company.

---

## What "full agentic" means here

Every production line in this repository is produced by an AI coding agent following a **written, enforceable contract** — not ad-hoc prompting.

| Piece | Role |
|---|---|
| [`AGENTS.md`](AGENTS.md) (symlinked as `CLAUDE.md`) | Single source of truth: project-specific facts, module boundaries, MVI/UDF, SOLID, locked decisions, API pitfalls, agent workflow |
| **Generic skills (6, portable)** | Canonical sources in `skills/` following the [Agent Skills](https://agentskills.io) open standard; symlinked into `.agents/skills`, `.claude/skills`, `.opencode/skills`, `~/.agents/skills`, `~/.config/opencode/skills`: |
| ↳ [`agentic-conventions`](skills/agentic-conventions/SKILL.md) | Router loaded on every request; `references/feature-template.md`, delegates to the smallest relevant skill |
| ↳ [`design-system`](skills/design-system/SKILL.md) | Atomic Design / Design System boundaries (`references/atomic-design.md`) |
| ↳ [`compose-previews`](skills/compose-previews/SKILL.md) | Mandatory `@PreviewLightDark` on stateless screens/components (`references/preview-recipes.md`) |
| ↳ [`android-testing`](skills/android-testing/SKILL.md) | Kotest / Turbine / Kover, 0% audit & coverage gate (`references/unit-test-recipes.md`) |
| ↳ [`kdoc-documentation`](skills/kdoc-documentation/SKILL.md) | KDoc on non-obvious code only (`references/kdoc-guide.md`) |
| ↳ [`agentic-maintenance`](skills/agentic-maintenance/SKILL.md) | README / skill / agent updates (`references/readme-maintenance.md`) |
| **Generic subagents (3)** | In `agents/`, symlinked into `.claude/agents`, `.opencode/agents`, `~/.config/opencode/agents`: [`contract-maintainer`](agents/contract-maintainer.md), [`design-system-auditor`](agents/design-system-auditor.md), [`readme-maintainer`](agents/readme-maintainer.md) |
| `gradle/libs.versions.toml` + `build-logic/convention/` | One version source + convention plugins applied uniformly to every module |
| `ktlint` + `Detekt` + Android Lint + Kover | Automated consistency & coverage gate via `./gradlew check` |
| `.github/workflows/check.yml` | CI: `check` + `koverXmlReport`, uploads Kover HTML/XML artifacts (release build to be added later) |

**Human role:** name the feature, decide architecture, review diffs, write commits, and push.
**Agent role:** load router skill + `AGENTS.md`, decide UI, implement architecture/logic/tests/previews uniformly, verify with `./gradlew check -q`, report concisely.

This setup is intentional portfolio material: it shows an Android developer directing agents to produce **uniform, maintainable code** instead of patchwork.

---

## Stack

- **Architecture:** Clean Architecture · Multi-module · Repository pattern · MVI + UDF (`UiState` / `UiIntent` / `UiEffect`) · SOLID
- **UI & i18n:** Jetpack Compose · Material 3 · Single Activity (`ComponentActivity`) · Bottom Navigation · Navigation 3 · Coil · Edge-to-edge · **Design System** (`:core:designsystem`: `PokeLensTheme` system/light/dark, semantic tokens, `PrimaryButton`/`SecondaryButton`/`AvatarImage`/`InfoChip`/`EmptyStateView`/`LoadingIndicator`/`RetryMessage`) + **Atomic Design** taxonomy · English + Bahasa Indonesia (`values-in`) via `LocaleManager` (API 33+) / `attachBaseContext` (API 29–32)
- **Auth & profile photo:** Room `user` (unique username, salted PBKDF2WithHmacSHA256 hash, `profile_image_path`) · DataStore Preferences session & settings · CameraX front camera + Photo Picker → app-private `filesDir/profile/` · guest mode with lazy login gates
- **DI:** Hilt (KSP)
- **Network:** Retrofit · OkHttp · `kotlinx.serialization`
- **Persistence & Pagination:** Room (single source of truth, per-user favorites) · Paging 3 + `RemoteMediator`
- **Quality & test:** ktlint · Detekt · Android Lint · Kotest · Turbine · Kover (gate ≥25% line coverage) · 23 `@PreviewLightDark` previews · KDoc on non-obvious code via `kdoc-documentation` skill
- **Toolchain:** Java 21 toolchain · Gradle 8.14.5 · AGP 8.13.2 · Kotlin 2.2.21 · Compose BOM 2026.06.01
- **SDK:** `minSdk 29` (Android 10) · `targetSdk / compileSdk 37`

---

## Libraries & what each does

| Library | Purpose in PokeLens |
|---|---|
| **Jetpack Compose + Material 3** | Declarative UI, theming (`PokeLensTheme`), components, bottom sheets & dialogs |
| **Navigation 3** (`navigation3-runtime`, `navigation3-ui`) | Typed `@Serializable` routes, single `NavDisplay`, back stack & per-entry ViewModel store |
| **Hilt (KSP)** | Compile-time dependency injection across modules; binds interfaces from `:core:domain` |
| **Retrofit + OkHttp** | HTTP client to `https://pokeapi.co/`; converters, timeouts, debug-only request logging |
| **`kotlinx.serialization`** | JSON parsing of PokeAPI DTOs with `ignoreUnknownKeys` |
| **Coil** | Loads & caches Pokémon sprites and profile photos (`ImageThumbnail`, `AvatarImage`) |
| **Room + Paging 3** | Local DB as single source of truth (`pokemon`, `favorite_pokemon`, `page_meta`, `user`, migrations 1→4); `PagingSource` + `RemoteMediator` for infinite scroll |
| **DataStore Preferences** | Persists session user id (`pokelens_session`), language tag & theme mode (`pokelens_settings`) as reactive `Flow` |
| **CameraX** (`camera-core`, `camera-camera2`, `camera-lifecycle`, `camera-view`) | Front-camera `PreviewView` + `ImageCapture` for profile photos |
| **Activity Result / Photo Picker** | Runtime camera permission & gallery image selection |
| **Kotlin Coroutines & Flow** | Async data streams from Room/DataStore, `viewModelScope`, `stateIn`, `Channel` effects |
| **material-icons-core / extended** | Iconography across lists, forms, settings menu and sheets |
| **Kotest + Turbine** | Unit tests for ViewModels, UseCases, mappers & repositories; `StateFlow`/`Flow` assertions |
| **Kover** | Aggregates coverage across modules, generates HTML/XML reports & enforces the coverage gate |
| **ktlint + Detekt + Android Lint** | Static analysis & formatting consistency enforced by `./gradlew check` |
| **Gradle Version Catalog + Convention Plugins** | Single source of dependency versions and shared Gradle configuration per module |

## Documentation

- **KDoc** is written on non-obvious code only — architecture workarounds (`attachBaseContext`, locale application, Room migrations), security-sensitive logic (PBKDF2, constant-time hash comparison), DIP ports (`TransactionRunner`, `LocaleController`, `ProfileImageStorage`), and contracts (`UiEffect` one-shot, per-user favorites). Enforced by the generic `kdoc-documentation` skill; self-explanatory code is intentionally left undocumented.
- **Compose `@PreviewLightDark`** previews (23) cover light/dark and key states of all screens and design-system/shared components; enforced by the `compose-previews` skill.
- Project-wide agent rules, locked decisions, module boundaries and verified API pitfalls live in [`AGENTS.md`](AGENTS.md).

---

## Modules

```
:app                     Single Activity, @HiltAndroidApp, NavDisplay, global snackbar, DI
:core:model              Pure Kotlin domain models
:core:common             AppResult, DataError, DispatcherProvider, TransactionRunner, theme enums
:core:domain             Repository interfaces, UseCases, AuthValidationRules, ports
:core:network            Retrofit, DTOs, mappers, OkHttp/Retrofit Hilt module
:core:database           Room DB v4 (pokemon, favorites per user, page_meta, user), DAOs, migrations
:core:data               Repository implementations, RemoteMediator, auth/profile storage, @Binds
:core:designsystem       Domain-agnostic Design System: tokens, atoms/molecules, DataErrorUi
:core:shared             Domain-aware shared UI: type colors, PokemonTypeBadge, PokemonListRow
:core:testing            Shared fakes, fixtures, test helpers
:feature:auth            Splash language gate, Login, Register
:feature:settings        Settings (profile hero + menu rows + bottom sheets), first-run LanguageSelection
:feature:pokemonlist     Reference feature (Paging 3 list + favorites)
:feature:pokemondetail   PokeAPI detail screen
:build-logic             Gradle convention plugins
```

---

## Features

- **Browse** 1000+ Pokémon from PokeAPI with infinite scroll (`Paging 3 + RemoteMediator`), pull-to-refresh, official type colors, detail screen (sprite, height/weight, types, abilities, base stats)
- **Guest first:** lands directly on Home; login only when saving favorites or managing account; explicit Back arrow
- **Auth:** register (name, unique username, password, confirmation), login, salted PBKDF2 hashing, per-user favorites, profile photo via CameraX or gallery, change password, logout with confirmation bottom sheet
- **Settings:** profile hero at top, grouped menu rows, bottom sheets for **Language / Theme / Change password / Photo / Logout**, theme **System / Light / Dark**, **EN / ID** i18n applied per-app without flicker
- **Validation & feedback:** live field rules from a single `AuthValidationRules` source, auto enabled/disabled buttons, inline field errors, app-wide success/error snackbars

---

## Progress

### Done
- [x] Agent contract (`AGENTS.md` + 6 portable generic skills + 3 generic subagents) + convention plugins + version catalog
- [x] Multi-module scaffold, Hilt, Single Activity, Navigation 3 bottom navigation
- [x] `:core:*` layers + Kotest/Turbine unit tests with hand-written fakes; Kover aggregation & gate (≥25%; measured **93.5% — 760/813**, 0% classes = 0)
- [x] Paging 3 + `RemoteMediator`, Room SSOT, `:feature:pokemonlist` + `:feature:pokemondetail`
- [x] `:core:designsystem` + `:core:shared`, UI/UX redesign with official type colors, neutral tokens, bottom sheets & global snackbars
- [x] `:feature:auth` + `:feature:settings`: PBKDF2 + DataStore session/settings, guest mode, per-user favorites (Room v4), CameraX/gallery profile photo, change password, theme & EN/ID i18n
- [x] `compose-previews` skill + **23 `@PreviewLightDark`** across all screens & components
- [x] CI: `check` + `koverXmlReport` + Kover HTML/XML artifacts (debug APK build intentionally deferred until release setup)

### Next
- [ ] Room DAO in-memory test (Robolectric)
- [ ] Compose UI tests for key screens
- [ ] `docs/architecture.md` (ADR / decision log)
- [ ] README screenshots & signed release build

---

## Build, verify & CI

```bash
./gradlew check                 # ktlint + Detekt + Lint + Kotest + Kover verify + HTML/XML reports
./gradlew :app:assembleDebug    # debug APK
```

Or open this folder in **Android Studio** → Sync → Run `app`. Coverage HTML: `build/reports/kover/html/index.html`.

**GitHub Actions** (`.github/workflows/check.yml`) runs on push to `main` and every PR:
`./gradlew check koverXmlReport --no-daemon`, then uploads `kover-coverage` (HTML + XML) as an artifact. APK build/release will be added later.

---

## Git policy

- **Commits are created by the project owner** after reviewing the agent's diff, using conventional commit messages.
- **Push stays with the owner.** Agents never push.
- This keeps the commit history a readable, intentional portfolio narrative.

---

## Credits

Data provided by [PokeAPI](https://pokeapi.co/) (open-source, CC0-licensed Pokémon data).
