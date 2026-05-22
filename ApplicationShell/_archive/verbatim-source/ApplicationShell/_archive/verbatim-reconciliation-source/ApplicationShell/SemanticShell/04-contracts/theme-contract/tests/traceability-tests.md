---
id: theme-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/theme-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/theme-contract/requirements.md
testingDeps: []
---

# Theme Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/theme-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-theme-state-examples: Validate `examples/theme-state.valid.json` and `examples/theme-state.invalid.json` against `schemas/theme-state.schema.json`; covers `REQ-theme-state-enums`, `AC-theme-valid-state-accepted`, and `AC-theme-invalid-color-mode-rejected`.
- TEST-theme-surface-context-css-variables: Validate SurfaceThemeContext CSS variable names against `schemas/surface-theme-context.schema.json`; covers `REQ-theme-surface-context`, `REQ-theme-css-variable-prefix`, and `AC-theme-surface-context-variable-prefix-enforced`.
- TEST-theme-provider-boundaries: Run the component and lint checks listed in `tests/contract-tests.md`; covers `REQ-theme-shell-owned-provider`, `REQ-theme-contribution-boundary`, `AC-theme-provider-propagates`, and `AC-theme-contribution-provider-rejected`.
