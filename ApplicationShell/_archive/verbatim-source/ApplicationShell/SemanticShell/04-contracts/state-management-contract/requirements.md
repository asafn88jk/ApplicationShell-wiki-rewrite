---
id: state-management-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# State Management Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec.md]].

## Requirements

- REQ-state-management-snapshot: ShellStateSnapshot requires active activity id, primary selection, secondary selection, layout, panel, and overlays.
- REQ-state-management-patch-fields: ShellStatePatch accepts only the declared partial-state fields: active activity id, primary selection, secondary selection, layout, panel, and overlays.
- REQ-state-management-server-key: ServerStateKey is an array-shaped cache key.
- REQ-state-management-selection-boundary: Concrete primary and secondary selection schemas remain owned outside this pack.
- REQ-state-management-patch-semantics-gap: Patch application semantics remain open; this pack only defines the partial-state field shape.

## Acceptance Criteria

- AC-state-management-valid-snapshot-accepted: `valid-state-snapshot.json` validates against `state-snapshot.schema.json`.
- AC-state-management-invalid-snapshot-rejected: `invalid-state-snapshot.json` fails because required selections are missing and overlay kind is outside the enum.
- AC-state-management-valid-patch-accepted: `valid-state-patch.json` validates against `state-patch.schema.json`.
- AC-state-management-invalid-patch-rejected: `invalid-state-patch.json` fails because unknown state fields are not declared patch fields.
