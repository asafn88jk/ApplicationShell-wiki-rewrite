---
id: event-bus-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/event-bus-contract/requirements.md
testingDeps: []
---

# Event Bus Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-event-bus-shell-event-examples: Validate `examples/valid-shell-event.json` and `examples/invalid-shell-event.json` against `schemas/shell-event.schema.json`; covers `REQ-event-bus-envelope`, `AC-event-bus-valid-event-accepted`, and `AC-event-bus-invalid-toast-rejected`.
- TEST-event-bus-event-type-catalog: Check `events/event-types.yaml` for the base events and rules; covers `REQ-event-bus-base-event-map`, `REQ-event-bus-non-storage`, and `AC-event-bus-catalog-rules-present`.
