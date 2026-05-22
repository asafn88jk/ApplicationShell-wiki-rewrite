---
id: state-management-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/state-management-contract/requirements.md
testingDeps: []
---

# State Management Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-state-management-snapshot-examples: Validate `examples/valid-state-snapshot.json` and `examples/invalid-state-snapshot.json` against `schemas/state-snapshot.schema.json`; covers `REQ-state-management-snapshot`, `AC-state-management-valid-snapshot-accepted`, and `AC-state-management-invalid-snapshot-rejected`.
- TEST-state-management-patch-examples: Validate `examples/valid-state-patch.json` and `examples/invalid-state-patch.json` against `schemas/state-patch.schema.json`; covers `REQ-state-management-patch-fields`, `AC-state-management-valid-patch-accepted`, and `AC-state-management-invalid-patch-rejected`.
- TEST-state-management-server-key-shape: Check `schemas/server-state-key.schema.json` requires an array with at least two non-empty string prefix items; covers `REQ-state-management-server-key` while leaving selection and patch-semantics gaps open.
