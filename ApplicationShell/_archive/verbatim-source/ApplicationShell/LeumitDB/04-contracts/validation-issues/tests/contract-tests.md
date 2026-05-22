---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Validation Issues Contract Tests

## Traceability checks

- TEST-validation-issues-valid-examples: Covers REQ-validation-issues-issue-envelope, REQ-validation-issues-target-routing, AC-validation-issues-valid-code-range, and AC-validation-issues-valid-table-cell by validating the valid issue examples.
- TEST-validation-issues-invalid-target-kind: Covers REQ-validation-issues-issue-envelope and AC-validation-issues-invalid-target-kind by expecting `examples/invalid-target-kind.json` to fail validation.
- TEST-validation-issues-command-rejections: Covers REQ-validation-issues-command-results and AC-validation-issues-command-rejection-shape by checking compile/publish rejected command results carry schema-valid `issues[]`.
- TEST-validation-issues-jena-mapping: Covers REQ-validation-issues-jena-source by asserting SHACL findings become `source: jena-shacl` issues without backend-only graph internals.
- TEST-validation-issues-focusable-targets: Covers REQ-validation-issues-target-routing and AC-validation-issues-focusable-targets by checking each target kind can route to an owning activity or surface.

- Validate `examples/valid-code-range-issue.json` and `examples/valid-table-cell-warning.json` against `schemas/validation-issue.schema.json` and expect success.
- Validate `examples/invalid-target-kind.json` against `schemas/validation-issue.schema.json` and expect failure because the code prefix and target kind are invalid.
- For compile/publish rejection, assert command results carry `issues[]` using these schemas.
- For Jena validation, assert SHACL findings are converted to `source: jena-shacl` issues and do not expose backend-only graph internals.
- For each target kind, assert frontend routing can focus or highlight the target in the owning activity.
