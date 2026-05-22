---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Theme Contract Tests

- Validate `theme-state.valid.json` against `theme-state.schema.json`; expect pass.
- Validate `theme-state.invalid.json` against `theme-state.schema.json`; expect enum rejection for `colorMode`.
- Validate `SurfaceThemeContext` rejects CSS variable names that do not start with `--`.
- Component test ThemeProvider updates shell regions, primitives, editor hosts, Panel, and OverlayHost after a color-mode change.
- Lint test rejects contribution code that creates a separate theme provider.
