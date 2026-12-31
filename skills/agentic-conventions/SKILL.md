---
name: agentic-conventions
description: Use on EVERY request in an agentic Android project. Loads the generic architecture contract and routes to the smallest relevant skill (design system, testing, or maintenance). Project-specific facts come from AGENTS.md.
---

# Agentic Conventions (Router)

**Step 0 — read root `AGENTS.md`.** It holds project-specific facts (package, SDK/toolchain, locked decisions, module map, verification command) plus the agent workflow for this project.

## Route to the smallest relevant skill
| Task | Skill |
|---|---|
| New feature / Contract / ViewModel / Gradle | this skill + `references/feature-template.md` |
| UI / Compose / theme / design system | `design-system` + `compose-previews` (mandatory for any new/changed screen or component) |
| Non-obvious Kotlin code documentation | `kdoc-documentation` |
| Tests / coverage / report audit | `android-testing` |
| Updating skills, agents, README, codifying patterns | `agentic-maintenance` |

## Always-on rules
1. **User names a feature only** → decide UI, implement architecture + logic + tests; never ask for UI details.
2. Mirror the reference feature end-to-end (named in `AGENTS.md`); do not invent new patterns per feature.
3. Declare every new dependency in the version catalog first; never change toolchain/AGP versions mid-feature.
4. Apply SOLID: interface-based DI, single responsibility per class, framework side effects behind small `fun interface` ports.
5. Verify with a fast targeted compile/test loop, then run the project's full check once. Max 2 compile-error retries; on the 3rd stop and inspect library signatures.
6. Audit 0% coverage classes via `android-testing`; never exclude real logic to inflate coverage.
7. Post-feature maintenance is automatic (no user reminder): launch the relevant maintenance subagents listed in `AGENTS.md`.
8. **Never commit or push** unless explicitly asked by the owner.
