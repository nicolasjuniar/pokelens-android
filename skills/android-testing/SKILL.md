---
name: android-testing
description: Use when writing or running JVM unit tests in an Android project, auditing 0% coverage, generating or refreshing a Kover HTML/XML report, or checking the coverage gate.
---

# Android Testing & Coverage

Read `references/unit-test-recipes.md` for copy-ready Kotest + Turbine + fake recipes and the 0% audit command.

## Key rules
- Kotest `StringSpec` + Turbine + `TestDispatcher` / `Dispatchers.setMain`; shared fakes/fixtures in a test-support module or test-local fakes.
- Wrap framework side effects (Room transactions, clock, connectivity) behind small `fun interface` ports so business logic is pure-JVM testable without Robolectric.
- Every non-excluded class touched needs tests (mappers, UseCases, ViewModel intents/effects, repository, error mapping).
- Never exclude real logic to raise coverage; exclude only generated code, platform/UI glue, and pure data holders.
- Keep report generation wired to the project's `check` task; when exclusion filters change, force fresh reports (`--rerun-tasks`) to avoid stale HTML.
- Report the HTML coverage path after verification.
