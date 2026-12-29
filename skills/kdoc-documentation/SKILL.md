---
name: kdoc-documentation
description: Use when adding or reviewing Kotlin code documentation — write concise KDoc on non-obvious public APIs, architecture workarounds, SDK quirks, and contracts. Avoid documenting self-explanatory code.
---

# KDoc Documentation

Read `references/kdoc-guide.md` for when to document, exact format, and examples.

## Core rule
**Document WHY, not WHAT.** If the name and signature already explain it, do not add KDoc. Document when a reader would otherwise need to inspect call sites, external docs, or git history.

## Triggers
- Platform/SDK workarounds (locale application, `attachBaseContext`, migrations, `TypeConverters`)
- Non-obvious contracts (`UiEffect` consumed once, `TransactionRunner` DIP port, `AppResult` error type)
- Security-sensitive logic (password hashing, constant-time comparison, session handling)
- Public module boundaries / ports used by other modules
- Generated/paging orchestration (`RemoteMediator`, `PagingSource` + Room transaction ordering)

## Rules
1. Use `/** ... */` KDoc with `@param`, `@return`, `@throws` only when they add information.
2. Keep it 1–4 lines; prefer a short `WHY` sentence over a paragraph.
3. Never repeat the function name in prose ("Gets the user" on `getUser()`).
4. Never add KDoc to trivial data classes, one-line mappings, or composables whose parameters are obvious.
5. Link to `AGENTS.md` / design docs instead of duplicating long rationale.
6. Verify with `./gradlew check -q` (ktlint/Detekt/Lint + tests) after edits.
