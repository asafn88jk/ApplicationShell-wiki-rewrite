---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Code Editor Surface Contract Tests

## Traceability checks

- TEST-code-editor-valid-sql-binding: Covers REQ-code-editor-shell-host, REQ-code-editor-language-id, REQ-code-editor-provider-boundary, REQ-code-editor-command-routing, REQ-code-editor-readonly, REQ-code-editor-secondary-selection, and AC-code-editor-valid-sql-binding by validating `examples/valid-sql-code-editor-binding.json`.
- TEST-code-editor-invalid-product-host: Covers REQ-code-editor-shell-host and AC-code-editor-invalid-product-host by expecting `examples/invalid-product-owned-host.json` to fail validation.
- TEST-code-editor-provider-boundary: Covers AC-code-editor-provider-boundary by checking SemanticShell contract accepts provider ids without product model schemas.
