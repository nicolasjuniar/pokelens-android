# @Preview Recipes

## State matrix (pick every state a user can actually see)
| State | Annotation / function |
|---|---|
| Default content | `@Preview(showBackground = true)` |
| Dark mode | `@PreviewLightDark` (requires `androidx.compose.ui:ui-tooling-preview`) |
| Loading | `<Screen>LoadingPreview` with `isLoading = true` |
| Error | `<Screen>ErrorPreview` with `DataError.Network` / `Http(500)` |
| Empty / gated | `<Screen>EmptyPreview` / `<Screen>GuestPreview` |
| Form validation | `<Screen>ErrorPreview` with inline field errors set |

## Template
```kotlin
@PreviewLightDark
@Composable
private fun ExampleContentPreview() {
    AppTheme {
        ExampleScreen(
            state = ExampleUiState(items = sampleItems),
            onIntent = {},
        )
    }
}
```

## Pitfalls
- **Never preview `...Route`**: it calls `hiltViewModel()` and crashes preview rendering. Preview the stateless `...Screen` or sheet content instead.
- **CameraX `PreviewView` / AndroidView** can fail in Compose preview: skip previewing camera preview surfaces; preview the surrounding controls instead.
- Use **the app's own theme** (`PokeLensTheme`) in previews so tokens are realistic.
- Fake data must be local `private val` constants, not repository calls.
- `@Preview` belongs in `src/main` (with `ui-tooling-preview` dependency) or `src/debug` (debug-only); keep it consistent across modules.
