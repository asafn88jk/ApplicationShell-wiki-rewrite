---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# L0 Relationships Contract Tests

## Traceability checks

- TEST-l0-rel-valid-example: Covers REQ-l0-rel-uuid-identity, REQ-l0-rel-column-pairs, REQ-l0-rel-cardinality, and AC-l0-rel-valid-example by validating the valid example.
- TEST-l0-rel-repeated-data-invalid: Covers REQ-l0-rel-no-display-copy and AC-l0-rel-repeated-data-invalid by expecting the repeated-display-data example to fail schema validation.
- TEST-l0-rel-collection-valid: Covers AC-l0-rel-collection-valid by validating a collection with the valid relationship.
- TEST-l0-rel-delete-warning: Covers REQ-l0-rel-validation and AC-l0-rel-delete-warning by deleting an object with relationships and asserting warning-before-delete behavior.
- TEST-l0-rel-converse-duplicate: Covers REQ-l0-rel-validation and AC-l0-rel-converse-duplicate by trying to create the exact reversed relationship.

- Validate `examples/valid-l0-relationship.json` against `schemas/l0-relationship.schema.json` and expect success.
- Validate `examples/invalid-repeated-display-data.json` against `schemas/l0-relationship.schema.json` and expect failure.
- Backend validation resolves UUID endpoints before checking types and duplicate/converse duplicate rules.
