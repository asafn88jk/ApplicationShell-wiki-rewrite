---
id: command-validation-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Command Validation Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec.md]].

## Requirements

- REQ-command-validation-request-envelope: CommandRequest requires `commandId` and `source`; `primarySelection`, `secondarySelection`, and `payload` stay product-neutral extension fields declared by the schema.
- REQ-command-validation-result-status: CommandResult `status` is limited to `previewed`, `applied`, or `rejected`; rejected results may carry schema-valid ValidationIssue entries.
- REQ-command-validation-issue-shape: ValidationIssue requires `severity`, `code`, and `message`; `severity` is limited to `info`, `warning`, or `error`.
- REQ-command-validation-command-kinds: The command-kind catalog declares `preview` as non-writing with `previewed` result status and `apply` as writing only after boundary validation.
- REQ-command-validation-open-extension-boundaries: The command kind location and the detailed selection, payload, focus, and panel shapes remain outside this pack as recorded in open gaps.

## Acceptance Criteria

- AC-command-validation-valid-request-accepted: `valid-command-request.json` validates against `command-request.schema.json`.
- AC-command-validation-invalid-request-rejected: `invalid-command-request.json` fails `command-request.schema.json` because `commandId` is required.
- AC-command-validation-result-enums-enforced: `invalid-command-result.json` fails `command-result.schema.json` when result status or issue severity is outside the declared enums.
- AC-command-validation-command-kind-catalog-preserved: `command-kinds.yaml` keeps the declared preview/apply write and result-status rules.
