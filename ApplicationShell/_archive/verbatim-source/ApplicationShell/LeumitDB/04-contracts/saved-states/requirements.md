---
id: leumitdb-saved-states-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/saved-states/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB Saved States Requirements

These requirements trace the saved-state schemas, commands, persistence notes, examples, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]]. Storage engine details, included field lists, retention, naming collision, and restore conflict policies remain governed by [[ApplicationShell/LeumitDB/04-contracts/saved-states/open-gaps]].

## Requirements

- REQ-saved-states-manifest-shape: `schemas/saved-state-manifest.schema.json` requires a `savedState`, `scope: leumitdb-authoring-data`, `includes`, and `excludes`.
- REQ-saved-states-state-metadata: `schemas/saved-state.schema.json` requires `id`, `title`, and `createdAt`, with optional `note` and `createdByUserId`.
- REQ-saved-states-command-runtime: `saveState`, `restoreState`, and `deleteSavedState` dispatch through SemanticShell command runtime as declared in `commands/saved-state-commands.yaml`.
- REQ-saved-states-authoring-scope: Saved states cover LeumitDB saved application authoring data and do not claim to restore IBM i external state or active JDBC client sessions.
- REQ-saved-states-secret-exclusion: Saved-state manifests and saved-state artifacts must exclude IBM i passwords and Avatica passwords.

## Acceptance Criteria

- AC-saved-states-valid-manifest: `examples/valid-saved-state-manifest.json` validates against `schemas/saved-state-manifest.schema.json`.
- AC-saved-states-session-exclusion: `examples/invalid-session-included.json` fails validation because active JDBC client sessions are excluded from saved states.
- AC-saved-states-command-ids: Save, restore, and delete operations dispatch through `saveState`, `restoreState`, and `deleteSavedState`.
- AC-saved-states-no-passwords: Saved-state manifests do not include IBM i passwords or Avatica passwords.
- AC-saved-states-restore-boundary: Restore behavior does not claim to restore IBM i external state or active JDBC client sessions.
