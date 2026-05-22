---
id: graph-surface-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/requirements.md
testingDeps: []
---

# Graph Surface Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-graph-surface-envelope-examples: Validate `examples/graph-surface.valid.json` and `examples/graph-surface.invalid.json` against `schemas/graph-surface-envelope.schema.json`; covers `REQ-graph-surface-envelope`, `AC-graph-surface-valid-envelope-accepted`, and `AC-graph-surface-invalid-envelope-rejected`.
- TEST-graph-surface-subschemas: Validate the valid example `instance`, `session`, and `change` sections against their specific schemas; covers `REQ-graph-surface-instance-shape`, `REQ-graph-surface-session-state`, and `AC-graph-surface-subschemas-accepted`.
- TEST-graph-surface-change-and-adapter-boundaries: Check graph assertions for separate change kinds and narrow render adapters; covers `REQ-graph-surface-change-separation`, `REQ-graph-surface-adapter-boundary`, and `AC-graph-surface-runtime-state-not-saved-data`.
