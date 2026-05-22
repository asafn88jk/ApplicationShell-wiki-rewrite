---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Client Integration Contract Tests

- Valid client adapter examples must match `schemas/client-command-adapter.schema.json`.
- Invalid client adapter examples must fail because command and model ids are absent and correlation is not required.
- Runtime client tests must prove cancellation and typed error mapping before external client support is accepted.
