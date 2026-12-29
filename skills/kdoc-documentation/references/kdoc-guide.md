# KDoc Guide (Kotlin)

## Decision checklist — add KDoc only if at least one applies
- [ ] Explains **why** an unusual API/order/cast is required (e.g. `attachBaseContext` before Hilt injection, Room `withTransaction` before `page_meta` upsert).
- [ ] Documents a non-obvious contract for callers (e.g. `UiEffect` is one-shot; `TransactionRunner` exists so Room can be faked in JVM tests).
- [ ] Security or data-integrity sensitive (hash parameters, constant-time compare, unique index semantics).
- [ ] Public port/interface crossing module boundaries where the implementer chooses the strategy.
- [ ] SDK version-specific behavior (`Build.VERSION.SDK_INT >= 33` vs `< 33`, `minSdk` limitations).

**Skip KDoc for:** DTOs, entities, value classes, trivial `data class`, one-line `map`/`format`, stateless composables with obvious names, `data object` intents, standard CRUD DAO queries.

## Format
```kotlin
/**
 * Applies the per-app locale without AppCompat.
 *
 * API 33+ uses framework [LocaleManager]; below 33, [MainActivity.attachBaseContext]
 * wraps the Activity context and [apply] recreates the active Activity.
 */
@Singleton
class AndroidLocaleController @Inject constructor(...)

/** Fakes [androidx.room.withTransaction] so repositories stay pure-JVM testable. */
fun interface TransactionRunner {
    suspend operator fun invoke(block: suspend () -> Unit)
}
```

- First line = summary sentence, ends with a period.
- Blank `*` line before extra detail.
- Use `[Symbol]` links, not raw backticks for symbols.
- `@param` / `@return` only when the parameter's meaning or nullability is not obvious from its name/type.
- `@throws` only for non-obvious checked behaviour.
- Keep under ~4 lines for most declarations.

## Verification
- `./gradlew check -q` — ktlint, Detekt, Android Lint, unit tests, Kover.
- Detekt's `UndocumentedPublicClass` / `UndocumentedPublicFunction` are **intentionally disabled** in this project's `config/detekt/detekt.yml`; documentation is quality-driven, not 100% coverage-driven.
