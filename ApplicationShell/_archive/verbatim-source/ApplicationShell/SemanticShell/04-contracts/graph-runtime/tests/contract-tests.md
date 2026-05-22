---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Graph Runtime Contract Tests

- Valid graph surface examples must match `schemas/graph-surface.schema.json`.
- Invalid graph surface examples must fail because required projection and graph identifiers are absent.
- Valid command candidate examples must match `schemas/graph-command-candidate.schema.json`.
- Runtime implementation tests must prove candidates are dispatched to backend commands before durable graph state changes.
