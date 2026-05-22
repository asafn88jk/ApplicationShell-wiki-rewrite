---
id: leumitdb-object-permissions-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/object-permissions/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Object Permissions Requirements

## Requirements

- REQ-object-permissions-action-set: The action set is exactly `list`, `view`, `use`, `clone`, `edit`, `delete`, and `publish`.
- REQ-object-permissions-visibility-set: Visibility is exactly `private` or `public` when present.
- REQ-object-permissions-public-vdb-use: A public VDB permission DTO for a non-owner may grant `view`, `use`, and `clone`, but must not grant `edit`, `delete`, or `publish`.
- REQ-object-permissions-owner-private: A private object is not returned to other regular users by list endpoints.
- REQ-object-permissions-backend-final: DTOs are UI hints; backend action checks still run before saved-data or runtime actions.

## Acceptance Criteria

- AC-object-permissions-valid-public-vdb: `examples/valid-public-vdb-other-user.json` validates against `schemas/object-permission.schema.json`.
- AC-object-permissions-invalid-extra-action: `examples/invalid-extra-action.json` fails because unknown action keys are not allowed.
- AC-object-permissions-avatica-use: Avatica session opening requires `use=true` on the selected VDB and resolves the selected profile for the authenticated user.
