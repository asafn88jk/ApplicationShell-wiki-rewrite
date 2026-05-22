---
id: node-selection-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/node-selection-contract/requirements.md
testingDeps: []
---

# Node Selection Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-node-selection-envelope-examples: Validate `examples/selection-envelope.valid.json` and `examples/selection-envelope.invalid.json` against `schemas/selection-envelope.schema.json`; covers `REQ-node-selection-envelope`, `REQ-node-selection-cause-enum`, `AC-node-selection-valid-envelope-accepted`, and `AC-node-selection-invalid-envelope-rejected`.
- TEST-node-selection-node-class-examples: Validate `examples/node-class.valid.json` and `examples/node-class.invalid.json` against `schemas/node-class.schema.json`; covers `REQ-node-selection-node-class`, `AC-node-selection-valid-node-class-accepted`, and `AC-node-selection-invalid-node-class-rejected`.
- TEST-node-selection-store-assertions: Check selection assertions for secondary-clear behavior and absence of backend write behavior; covers `REQ-node-selection-surface-binding`, `REQ-node-selection-no-write-behavior`, and `AC-node-selection-secondary-clears-on-primary-change`.
