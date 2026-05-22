---
id: operation-overlay-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/requirements.md
testingDeps: []
---

# Operation Overlay Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-operation-overlay-request-examples: Validate `examples/valid-operation-overlay-request.json` and `examples/invalid-operation-overlay-request.json` against `schemas/operation-overlay-request.schema.json`; covers `REQ-operation-overlay-request`, `AC-operation-overlay-valid-request-accepted`, and `AC-operation-overlay-invalid-request-rejected`.
- TEST-operation-overlay-event-examples: Validate `examples/valid-operation-overlay-event.json` and `examples/invalid-operation-overlay-event.json` against `schemas/operation-overlay-event.schema.json`; covers `REQ-operation-overlay-event-catalog`, `AC-operation-overlay-valid-event-accepted`, and `AC-operation-overlay-invalid-event-rejected`.
- TEST-operation-overlay-state-and-close-policy: Check state/action schemas and close-policy catalog rules; covers `REQ-operation-overlay-state`, `REQ-operation-overlay-close-policy`, `REQ-operation-overlay-action-shape`, and `AC-operation-overlay-close-policy-enforced`.
