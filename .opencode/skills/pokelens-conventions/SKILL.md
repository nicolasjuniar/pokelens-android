---
name: PokeLens Conventions
description: Use on EVERY request in the PokeLens Android project — implementing features, fixing bugs, refactoring, adding dependencies, writing tests, updating docs, or reviewing code. Routes all work to AGENTS.md and the verified feature template.
---

# PokeLens Conventions

**Step 0 — read root `AGENTS.md`.** It is the single source of truth for rules, locked decisions, SOLID mapping, and API pitfalls. Do not duplicate or override it here.

## Execution playbook

1. **User names a feature only** → decide UI, implement architecture + logic + tests; never ask for UI details.
2. Copy `references/feature-template.md` and mirror `:feature:pokemonlist` end-to-end; write unit tests using `references/unit-test-recipes.md` for every non-excluded class touched (mapper, UseCase, ViewModel intent/effect, repository).
3. New dependency → declare in `gradle/libs.versions.toml` first; no inline versions.
4. Before writing code that uses a changing API → check `AGENTS.md` §11 pitfalls (and jar/docs if still unsure). Never experiment with AGP/Kotlin versions.
5. Verify fast: `./gradlew :feature:<name>:testDebugUnitTest :app:compileDebugKotlin -q`, then `./gradlew check -q` once at the end (runs Kotest + Kover verify + generates HTML report automatically). Max 2 compile-error retries; on the 3rd, stop and inspect the API.
6. **Audit 0% classes** in `build/reports/kover/report.xml` (recipe §8 of `references/unit-test-recipes.md`): generated/glue → add exclusion pattern; real logic → add unit test. Never exclude real logic to raise coverage.
7. **Always report the HTML coverage report path** after finishing: `file:///Users/a2171/project/pokelens-android/build/reports/kover/html/index.html`. If filters changed, force `--rerun-tasks` first so the HTML is not stale.
8. **Never commit or push** — owner handles git.
9. **Self-maintenance (automatic, no user reminder):** after every feature or any repeated mistake/lookup, launch the `pokelens-maintainer` subagent to update `AGENTS.md` §10/§11, this skill, or `references/`. Do not just promise to remember it.

## Consistency target
One feature ≈ 1 template read → ~5 files written → 1× `./gradlew check -q` → concise report.
If a feature needs >3 build cycles, fix `references/feature-template.md` or `AGENTS.md` §11 instead of adding more prose.

Full rules: `AGENTS.md`. Implemented features: `README.md → Progress`.
