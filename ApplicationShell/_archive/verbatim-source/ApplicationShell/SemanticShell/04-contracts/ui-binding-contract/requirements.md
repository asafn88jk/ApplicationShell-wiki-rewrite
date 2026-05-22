---
id: ui-binding-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Ui Binding Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec.md]].

## Requirements

- REQ-ui-binding-envelope: UI bindings require `id`, `owner`, `target`, and `primitive`.
- REQ-ui-binding-owner-and-primitive-enums: `owner` is limited to `shell` or `contribution`, and `primitive` is limited to the declared shell primitive list.
- REQ-ui-binding-target-boundary: Bindings target shell regions, surface slots, panel tabs, secondary content, or overlays only.
- REQ-ui-binding-command-reference: Backend-changing primitives reference command identifiers using the declared command id pattern.
- REQ-ui-binding-state-expression-boundary: State expressions are symbolic names and not arbitrary frontend code.

## Acceptance Criteria

- AC-ui-binding-valid-binding-accepted: `ui-binding.valid.json` validates against `ui-binding.schema.json`.
- AC-ui-binding-invalid-binding-rejected: `ui-binding.invalid.json` fails for invalid owner, target kind, primitive, id, and command identifier constraints.
- AC-ui-binding-targets-limited: Bindings outside shell-owned targets are rejected.
- AC-ui-binding-backend-command-required: Backend-changing primitives without valid command identifiers are rejected.
