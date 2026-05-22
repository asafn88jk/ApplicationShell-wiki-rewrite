---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Function Packs Contract Tests

## Traceability checks

- TEST-function-packs-valid-version: Covers REQ-function-packs-public-use, REQ-function-packs-version-pin, REQ-function-packs-immutable-published, and AC-function-packs-valid-version by validating `examples/valid-function-pack-version.json`.
- TEST-function-packs-invalid-user-authored: Covers REQ-function-packs-admin-authoring and AC-function-packs-invalid-user-authored by expecting `examples/invalid-user-authored.json` to fail validation against `schemas/function-pack.schema.json`.
- TEST-function-packs-code-editor: Covers REQ-function-packs-code-editor by checking `functionSource.code` uses SemanticShell code editor binding with `languageId: java` and `hostOwner: shell`.
- TEST-function-packs-vdb-pin: Covers REQ-function-packs-vdb-pin and AC-function-packs-vdb-pin by checking VDB compile output includes selected function pack version IDs.
