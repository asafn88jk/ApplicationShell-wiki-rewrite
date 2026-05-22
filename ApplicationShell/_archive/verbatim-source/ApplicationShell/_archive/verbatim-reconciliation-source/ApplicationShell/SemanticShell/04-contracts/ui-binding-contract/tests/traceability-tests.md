---
id: ui-binding-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/requirements.md
testingDeps: []
---

# Ui Binding Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-ui-binding-examples: Validate `examples/ui-binding.valid.json` and `examples/ui-binding.invalid.json` against `schemas/ui-binding.schema.json`; covers `REQ-ui-binding-envelope`, `REQ-ui-binding-owner-and-primitive-enums`, `AC-ui-binding-valid-binding-accepted`, and `AC-ui-binding-invalid-binding-rejected`.
- TEST-ui-binding-target-and-command-rules: Check UI binding assertions for shell-owned targets and command identifiers; covers `REQ-ui-binding-target-boundary`, `REQ-ui-binding-command-reference`, `AC-ui-binding-targets-limited`, and `AC-ui-binding-backend-command-required`.
- TEST-ui-binding-state-expression-boundary: Check state expressions remain symbolic names; covers `REQ-ui-binding-state-expression-boundary`.
