---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Saved States Contract Tests

## Traceability checks

- TEST-saved-states-valid-manifest: Covers REQ-saved-states-manifest-shape, REQ-saved-states-state-metadata, and AC-saved-states-valid-manifest by validating `examples/valid-saved-state-manifest.json`.
- TEST-saved-states-session-exclusion: Covers REQ-saved-states-authoring-scope and AC-saved-states-session-exclusion by expecting `examples/invalid-session-included.json` to fail validation.
- TEST-saved-states-command-runtime: Covers REQ-saved-states-command-runtime and AC-saved-states-command-ids by asserting save/restore/delete dispatch through the declared command ids.
- TEST-saved-states-secret-exclusion: Covers REQ-saved-states-secret-exclusion and AC-saved-states-no-passwords by checking manifests exclude IBM i and Avatica passwords.
- TEST-saved-states-restore-boundary: Covers REQ-saved-states-authoring-scope and AC-saved-states-restore-boundary by asserting restore does not claim external IBM i state or active JDBC sessions.

- Validate `examples/valid-saved-state-manifest.json` against `schemas/saved-state-manifest.schema.json` and expect success.
- Validate `examples/invalid-session-included.json` against `schemas/saved-state-manifest.schema.json` and expect failure because active JDBC sessions are excluded from saved states.
- Assert save/restore/delete operations dispatch through command runtime ids `saveState`, `restoreState`, and `deleteSavedState`.
- Assert saved-state manifests do not include IBM i passwords or Avatica passwords.
- Assert restore does not claim to restore IBM i external state or active JDBC client sessions.
