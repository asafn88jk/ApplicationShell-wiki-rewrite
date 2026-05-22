---
id: leumitdb-l0-relationships-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB L0 Relationships Requirements

## Requirements

- REQ-l0-rel-uuid-identity: `schemas/l0-relationship.schema.json` requires UUID `id`, `sourceObjectId`, `targetObjectId`, and column-pair column ids.
- REQ-l0-rel-no-display-copy: saved relationship records reject repeated display fields such as object names, column names, and resolved data types.
- REQ-l0-rel-column-pairs: every relationship has one or more column mappings.
- REQ-l0-rel-cardinality: cardinality is one of `ONE_TO_ONE`, `ONE_TO_MANY`, `MANY_TO_ONE`, or `MANY_TO_MANY`.
- REQ-l0-rel-global: L0 relationships belong to the global L0 metadata pool and are only projected through metadata sets.
- REQ-l0-rel-validation: validation resolves endpoint objects/columns, checks type compatibility, rejects exact duplicates and converse duplicates, and warns before delete of any touched object.

## Acceptance Criteria

- AC-l0-rel-valid-example: `examples/valid-l0-relationship.json` validates against `schemas/l0-relationship.schema.json`.
- AC-l0-rel-repeated-data-invalid: `examples/invalid-repeated-display-data.json` fails schema validation.
- AC-l0-rel-collection-valid: a collection containing the valid example validates against `schemas/l0-relationship-collection.schema.json`.
- AC-l0-rel-delete-warning: deleting an object with relationships produces a warning listing affected relationship count before deletion.
- AC-l0-rel-converse-duplicate: creating the exact reversed object/column-pair relationship is rejected by backend validation.
