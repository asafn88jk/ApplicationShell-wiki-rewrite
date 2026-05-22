---
id: node-selection-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Node Selection Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec.md]].

## Requirements

- REQ-node-selection-envelope: Selection envelopes require `contractVersion`, `primarySelection`, and `cause`; `secondarySelection` and `timestamp` are optional schema fields.
- REQ-node-selection-cause-enum: `cause` is limited to `explorer`, `surface`, `command`, `restore`, or `clear-secondary`.
- REQ-node-selection-node-class: Node classes require `kind`, `label`, `editorSurface`, and `commandIds`.
- REQ-node-selection-surface-binding: Each editable node class resolves to exactly one surface binding.
- REQ-node-selection-no-write-behavior: Selection envelopes carry selection state only and do not carry backend write behavior.

## Acceptance Criteria

- AC-node-selection-valid-envelope-accepted: `selection-envelope.valid.json` validates against `selection-envelope.schema.json`.
- AC-node-selection-invalid-envelope-rejected: `selection-envelope.invalid.json` fails for invalid selection ids, secondary selection shape, and cause.
- AC-node-selection-valid-node-class-accepted: `node-class.valid.json` validates against `node-class.schema.json`.
- AC-node-selection-invalid-node-class-rejected: `node-class.invalid.json` fails for invalid node kind, surface kind, binding id, label, and command identifiers.
- AC-node-selection-secondary-clears-on-primary-change: Secondary selection clears when primary selection changes.
