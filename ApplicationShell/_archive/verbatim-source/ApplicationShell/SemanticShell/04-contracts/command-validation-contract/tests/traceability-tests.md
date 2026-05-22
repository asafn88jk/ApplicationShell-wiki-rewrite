---
id: command-validation-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract/requirements.md
testingDeps: []
---

# Command Validation Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-command-validation-request-examples: Validate `examples/valid-command-request.json` and `examples/invalid-command-request.json` against `schemas/command-request.schema.json`; covers `REQ-command-validation-request-envelope`, `AC-command-validation-valid-request-accepted`, and `AC-command-validation-invalid-request-rejected`.
- TEST-command-validation-result-examples: Validate `examples/valid-command-result.json` and `examples/invalid-command-result.json` against `schemas/command-result.schema.json`; covers `REQ-command-validation-result-status` and `AC-command-validation-result-enums-enforced`.
- TEST-command-validation-command-kind-catalog: Check `commands/command-kinds.yaml` for the declared `preview` and `apply` write/result-status pairs; covers `REQ-command-validation-command-kinds` and `AC-command-validation-command-kind-catalog-preserved`.
