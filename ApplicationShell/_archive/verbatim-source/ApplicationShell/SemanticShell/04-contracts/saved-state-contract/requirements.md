---
id: saved-state-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/saved-state-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Saved State Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract/spec.md]].

## Requirements

- REQ-saved-state-payload: SavedStatePayload requires `id`, `title`, and `createdAt`; `note` is optional.
- REQ-saved-state-action-enum: SavedStateAction `action` is limited to `save-current-state`, `list-saved-states`, `restore-saved-state`, or `delete-saved-state`.
- REQ-saved-state-action-catalog: The saved-state action catalog marks restore and delete as requiring a saved-state id, and save/list as not requiring one.
- REQ-saved-state-manual-recovery: Manual save and restore is the current recovery mechanism declared by this pack.
- REQ-saved-state-open-content-gap: Restorable saved data contents beyond id, title, createdAt, and note metadata remain an open gap.

## Acceptance Criteria

- AC-saved-state-valid-payload-accepted: `valid-saved-state-payload.json` validates against `saved-state-payload.schema.json`.
- AC-saved-state-invalid-payload-rejected: `invalid-saved-state-payload.json` fails because `title` is required.
- AC-saved-state-valid-action-accepted: `valid-saved-state-action.json` validates against `saved-state-action.schema.json`.
- AC-saved-state-invalid-action-rejected: `invalid-saved-state-action.json` fails because `action` is outside the declared enum.
- AC-saved-state-action-catalog-preserved: `saved-state-actions.yaml` keeps the current saved-state id requirements.
