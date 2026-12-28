---
name: design-system
description: Use when writing or reviewing UI in a Jetpack Compose project — screens, composables, theme, colors, typography, spacing, navigation bars, or extracting reusable components. Applies Atomic Design.
---

# Design System (Atomic Design)

Read `references/atomic-design.md` for layer definitions, the Atomic Design vs Shared Component distinction, color/theme token rules, and the audit procedure.

## Key rules
- **Design System** = domain-agnostic module (`:core:designsystem`); **Atomic Design** = internal taxonomy (`atom/`, `molecule/`, `organism/`, `template/`). Avoid "UIKit".
- **Domain-agnostic:** design-system composables are generic (`ImageThumbnail`, `LabelChip`, `IconToggleButton`, `LoadingIndicator`, `RetryMessage`) — no domain-named components, no domain model dependencies.
- **Atomic Design ≠ Shared Component:** domain-specific reuse is a shared component (feature `component/` or `:core:shared`); single-screen UI stays local.
- **Uniformity:** one app theme (light/dark semantic color tokens), shared typography/spacing/shape tokens, strings from resources; zero hardcoded colors/dimens in features.
- `...Route` owns DI + effect consumption; `...Screen` is stateless; design-system composables take primitives + callbacks only.
- For a UI audit, launch the `design-system-auditor` subagent.
