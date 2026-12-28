# Atomic Design → Design System (generic)

Methodology: Brad Frost's [Atomic Design](https://atomicdesign.bradfrost.com/chapter-2/) (atoms → molecules → organisms → templates → pages).
In Android/Compose, the artifact is called a **Design System** (Material 3 / *Custom design systems in Compose*); **Atomic Design** is the internal taxonomy. Avoid "UIKit" (Apple iOS framework name).

## Atomic Design vs Shared Component vs Single-screen component

| | Atomic Design (Design System) | Shared Component | Single-screen component |
|---|---|---|---|
| **Basis** | Composition hierarchy | Reuse (DRY) | Local to one screen |
| **Domain knowledge** | **NONE** | Allowed | Allowed |
| **Dependencies** | `:core:common` + Compose/M3/image lib only; **never** domain/data/feature modules | May depend on domain models | Whatever the feature uses |
| **Naming** | Generic: `ImageThumbnail`, `LabelChip`, `IconToggleButton`, `LoadingIndicator`, `RetryMessage`, `AppScaffold` | Domain-named: `<Domain>Row` | `private fun ...` |
| **Location** | `:core:designsystem` | feature `component/` or `:core:shared` | Inside the screen file |
| **Extract when** | Generic primitive used in **≥2 modules** | Same domain UI used in **≥2 screens** | **Do not extract** |

All design-system components are shared, but not all shared components are atoms/molecules.

## Layers (domain-agnostic only)
| Layer | Definition | Generic examples |
|---|---|---|
| **Token / Theme** | Colors, typography, spacing, shapes, `<AppName>Theme` | `Color.kt`, `Type.kt`, `Spacing.kt`, `Shape.kt`, `Theme.kt` |
| **Atom** | Smallest functional element | `ImageThumbnail`, `LabelChip`, `IconToggleButton`, `LoadingIndicator`, `BodyText` |
| **Molecule** | 2+ atoms as one unit | `MediaListRow`, `RetryMessage` |
| **Organism** | Distinct UI section | `BottomTabBar`, `ListStateFooter` |
| **Template** | Layout skeleton, no real data | `AppScaffold` |
| **Page** | Feature screen with real MVI state | `<Feature>Screen` |

## Color & Theme uniformity
- **One** `<AppName>Theme` (light/dark `ColorScheme` via `isSystemInDarkTheme()`), applied at the single Activity; features never call `MaterialTheme` with ad-hoc colors.
- **Semantic color tokens**: `primary`, `onPrimary`, `secondary`, `surface`, `surfaceVariant`, `background`, `onSurface`, `onSurfaceVariant`, `error`, `onError`, `outline`. Zero hardcoded `Color.*` in features.
- **Typography** (`Type.kt`), **Spacing** (`Spacing.kt`), **Shapes** (`Shape.kt`): zero inline `fontSize`/`fontWeight`/magic `dp` in features.
- **Strings & error copy** from resources; shared error-to-message mapping lives in `:core:designsystem` (depends only on shared `DataError`) so wording is identical everywhere.

## Audit procedure (project-specific results belong in `AGENTS.md`)
1. List composables in each feature screen.
2. Classify each as DS atom/molecule (generic, ≥2 modules), shared component (domain, ≥2 screens), or screen-local (1 screen).
3. Flag `Poke*`/`<Domain>*` names or domain model deps inside `:core:designsystem` — violation.
4. Flag hardcoded colors, `dp`, `fontSize`, or strings in features — violation.
5. Record project-specific findings in `AGENTS.md`, not in this generic reference.
