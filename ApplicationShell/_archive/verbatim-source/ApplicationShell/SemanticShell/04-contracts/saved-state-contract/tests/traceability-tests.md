---
id: saved-state-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/saved-state-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/saved-state-contract/requirements.md
testingDeps: []
---

# Saved State Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-saved-state-payload-examples: Validate `examples/valid-saved-state-payload.json` and `examples/invalid-saved-state-payload.json` against `schemas/saved-state-payload.schema.json`; covers `REQ-saved-state-payload`, `AC-saved-state-valid-payload-accepted`, and `AC-saved-state-invalid-payload-rejected`.
- TEST-saved-state-action-examples: Validate `examples/valid-saved-state-action.json` and `examples/invalid-saved-state-action.json` against `schemas/saved-state-action.schema.json`; covers `REQ-saved-state-action-enum`, `AC-saved-state-valid-action-accepted`, and `AC-saved-state-invalid-action-rejected`.
- TEST-saved-state-action-catalog: Check `commands/saved-state-actions.yaml` for the current saved-state id requirements; covers `REQ-saved-state-action-catalog`, `REQ-saved-state-manual-recovery`, and `AC-saved-state-action-catalog-preserved`.
