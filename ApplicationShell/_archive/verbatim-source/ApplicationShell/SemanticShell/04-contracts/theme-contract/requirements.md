---
id: theme-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/theme-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Theme Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/theme-contract/spec.md]].

## Requirements

- REQ-theme-state-enums: ThemeState requires `colorMode`, `resolvedColorMode`, and `density` with the declared enum values.
- REQ-theme-surface-context: SurfaceThemeContext requires `theme`, `cssVariables`, and `density`.
- REQ-theme-css-variable-prefix: Surface theme CSS variable names start with `--`.
- REQ-theme-shell-owned-provider: Theme state is shell-owned UI state propagated to shell regions, primitives, editor hosts, Panel, and OverlayHost.
- REQ-theme-contribution-boundary: Contributions do not define separate theme providers; repeated product-specific colors map to semantic variants or graph style hints.
- REQ-theme-density-values: Regular and compact density values are defined by SemanticShell CSS variables.

## Acceptance Criteria

- AC-theme-valid-state-accepted: `theme-state.valid.json` validates against `theme-state.schema.json`.
- AC-theme-invalid-color-mode-rejected: `theme-state.invalid.json` fails for invalid `colorMode`.
- AC-theme-surface-context-variable-prefix-enforced: SurfaceThemeContext rejects CSS variable names that do not start with `--`.
- AC-theme-provider-propagates: ThemeProvider updates shell regions, primitives, editor hosts, Panel, and OverlayHost after a color-mode change.
- AC-theme-contribution-provider-rejected: Contribution code that creates a separate theme provider is rejected by the style-boundary check.
- AC-theme-density-compact-applied: Compact density updates the app root `data-density` attribute and compact control/table/tree variables.
