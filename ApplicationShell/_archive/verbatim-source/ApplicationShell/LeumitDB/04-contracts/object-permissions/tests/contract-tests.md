---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Object Permissions Contract Tests

## Traceability checks

- TEST-object-permissions-valid-public-vdb: Covers REQ-object-permissions-action-set, REQ-object-permissions-visibility-set, and AC-object-permissions-valid-public-vdb by validating `examples/valid-public-vdb-other-user.json` against `schemas/object-permission.schema.json`.
- TEST-object-permissions-invalid-extra-action: Covers REQ-object-permissions-action-set and AC-object-permissions-invalid-extra-action by expecting `examples/invalid-extra-action.json` to fail validation.
- TEST-object-permissions-public-vdb-non-owner: Covers REQ-object-permissions-public-vdb-use by asserting public VDB list response for a non-owner grants `view/use/clone` and denies `edit/delete/publish`.
- TEST-object-permissions-private-not-listed: Covers REQ-object-permissions-owner-private by asserting private VDB owned by another regular user is not listed.
- TEST-object-permissions-avatica-use-gate: Covers REQ-object-permissions-backend-final and AC-object-permissions-avatica-use by asserting Avatica open-session rejects when the current user lacks `use` for the VDB.
