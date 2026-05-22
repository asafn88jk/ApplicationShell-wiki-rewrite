---
id: workbench-contribution-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/requirements.md
testingDeps: []
---

# Workbench Contribution Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-workbench-contribution-manifest-examples: Validate `examples/contribution-manifest.valid.yaml` and `examples/contribution-manifest.invalid.yaml` against `schemas/contribution-manifest.schema.json`; covers `REQ-workbench-contribution-manifest`, `AC-workbench-contribution-valid-manifest-accepted`, and `AC-workbench-contribution-invalid-manifest-rejected`.
- TEST-workbench-contribution-custom-renderer-examples: Validate `examples/custom-renderer.valid.yaml` and `examples/custom-renderer.invalid.yaml` against `schemas/contribution-manifest.schema.json`; covers `REQ-workbench-contribution-optional-bindings`, `REQ-workbench-contribution-render-adapter-boundary`, `AC-workbench-contribution-valid-custom-renderer-accepted`, and `AC-workbench-contribution-invalid-custom-renderer-rejected`.
- TEST-workbench-contribution-startup-integrity: Check startup validation assertions for duplicate ids, missing references, and no unmanaged regions; covers `REQ-workbench-contribution-reference-integrity`, `REQ-workbench-contribution-shell-frame-boundary`, and `AC-workbench-contribution-reference-integrity-enforced`.
