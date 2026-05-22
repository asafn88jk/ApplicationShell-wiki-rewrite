---
id: editor-surface-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/requirements.md
testingDeps: []
---

# Editor Surface Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-editor-surface-binding-examples: Validate `examples/generated-surface.valid.json` and `examples/generated-surface.invalid.json` against `schemas/editor-surface-binding.schema.json`; covers `REQ-editor-surface-binding-envelope`, `REQ-editor-surface-kind-registry`, `AC-editor-surface-valid-binding-accepted`, and `AC-editor-surface-invalid-binding-rejected`.
- TEST-editor-surface-command-change-handling: Check the invalid example fails when command change handling lacks required command identifiers; covers `REQ-editor-surface-command-change-handling` and `AC-editor-surface-command-change-ids-required`.
- TEST-editor-surface-shell-owned-targets: Check generated surface templates use shell slots only; covers `REQ-editor-surface-shell-owned-hosts` and `AC-editor-surface-shell-slot-targets-only`.
