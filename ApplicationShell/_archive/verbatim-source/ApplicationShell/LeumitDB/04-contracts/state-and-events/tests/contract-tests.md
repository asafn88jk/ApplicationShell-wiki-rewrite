---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# State And Events Contract Tests

## Traceability checks

- TEST-state-and-events-valid-product-event: Covers REQ-state-and-events-product-event-envelope and AC-state-and-events-valid-product-event by validating `examples/valid-product-event.json`.
- TEST-state-and-events-valid-query-key: Covers REQ-state-and-events-query-key-prefix and AC-state-and-events-valid-query-key by validating `examples/valid-query-key.json`.
- TEST-state-and-events-invalid-password: Covers REQ-state-and-events-no-object-bodies and AC-state-and-events-invalid-password by expecting `examples/invalid-product-event-password.json` to fail validation.
- TEST-state-and-events-prefix: Covers REQ-state-and-events-product-event-envelope and AC-state-and-events-prefix-check by asserting every declared event type starts with `leumitdb.`.
- TEST-state-and-events-command-boundary: Covers REQ-state-and-events-command-boundary and AC-state-and-events-query-invalidates-not-mutate by checking events do not replace command-driven saved-data changes.

- Validate `examples/valid-product-event.json` against `schemas/product-event.schema.json` and expect success.
- Validate `examples/valid-query-key.json` against `schemas/query-key.schema.json` and expect success.
- Validate `examples/invalid-product-event-password.json` against `schemas/product-event.schema.json` and expect failure because product events do not carry undeclared password fields.
- Assert every LeumitDB product event starts with `leumitdb.`.
- Assert product events do not replace query invalidation after saved-data commands.
