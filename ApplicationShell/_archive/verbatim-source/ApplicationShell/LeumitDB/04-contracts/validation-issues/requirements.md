---
id: leumitdb-validation-issues-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/validation-issues/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB Validation Issues Requirements

These requirements trace the issue and target schemas, examples, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]]. Stable rule ids and SHACL-to-target mapping tables remain governed by [[ApplicationShell/LeumitDB/04-contracts/validation-issues/open-gaps]].

## Requirements

- REQ-validation-issues-issue-envelope: `schemas/validation-issue.schema.json` requires `severity`, `code`, and `message`, constrains severity to `info|warning|error`, and requires `code` values to use the `leumitdb.` prefix.
- REQ-validation-issues-target-routing: `schemas/validation-target.schema.json` defines frontend-routing targets for explorer nodes, metadata objects, virtual database objects, graph nodes/edges/handles, table rows/cells, code ranges, form fields, and Panel rows.
- REQ-validation-issues-command-results: Compile and publish rejection paths return issues through command results before execution completes.
- REQ-validation-issues-jena-source: Jena/SHACL findings map to `source: jena-shacl` validation issues without exposing backend-only graph internals in the primary UI payload.
- REQ-validation-issues-proposal-reference: Issues may carry `proposalId`, but the exact proposal payload shape remains owned by the proposal and handoff contracts.

## Acceptance Criteria

- AC-validation-issues-valid-code-range: `examples/valid-code-range-issue.json` validates against `schemas/validation-issue.schema.json`.
- AC-validation-issues-valid-table-cell: `examples/valid-table-cell-warning.json` validates against `schemas/validation-issue.schema.json`.
- AC-validation-issues-invalid-target-kind: `examples/invalid-target-kind.json` fails validation because the code prefix and target kind are invalid.
- AC-validation-issues-command-rejection-shape: Compile/publish rejected command results carry `issues[]` conforming to these schemas.
- AC-validation-issues-focusable-targets: Each declared target kind has enough fields for the owning activity or surface to focus or highlight the issue.
