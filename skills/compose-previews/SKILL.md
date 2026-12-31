---
name: compose-previews
description: Use whenever creating or changing a Jetpack Compose screen or reusable component — add @Preview functions covering key visual states (default, loading, error, empty, dark theme) using stateless content and fake data.
---

# Compose Previews

Read `references/preview-recipes.md` for state matrix, fake-data patterns, and pitfalls.

## Mandatory when creating/changing a screen or component
1. Keep **Route** (`hiltViewModel()`, effects, navigation) separate from **Screen** (stateless content). Put `@Preview` on **Screen** and presentational components — never on Route.
2. Provide previews for the states that actually change the UI: default/content, loading, error, empty/gated, and **dark theme** (`@PreviewLightDark` or `uiMode = UI_MODE_NIGHT_YES`).
3. Use local fake/static data; never call network, Room, or Hilt in a preview.
4. For design-system atoms/molecules, group variants in one `Preview.kt` beside the component.
5. Verify compilation with the project's fast check (`./gradlew check -q`); previews must not break release builds.

## Naming convention
`fun <Component>Preview()` / `fun <Component>LoadingPreview()` / `fun <Component>DarkPreview()` in `<Component>Preview.kt` or a dedicated `Preview.kt` in the same package.
