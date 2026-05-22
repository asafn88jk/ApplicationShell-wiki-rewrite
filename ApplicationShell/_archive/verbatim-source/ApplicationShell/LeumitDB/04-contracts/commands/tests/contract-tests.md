---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Commands Contract Tests

## Traceability checks

- TEST-commands-valid-import-request: Covers REQ-commands-stable-command-ids, REQ-commands-request-envelope, and AC-commands-valid-import-request by validating `examples/valid-import-command-request.json` against `schemas/command-request.schema.json`.
- TEST-commands-invalid-id: Covers REQ-commands-stable-command-ids and AC-commands-invalid-id-rejected by expecting `examples/invalid-command-id.json` to fail command request validation.
- TEST-commands-registry-boundaries: Covers REQ-commands-activity-boundaries and AC-commands-registry-schema-alignment by comparing `commands/command-registry.yaml` ids and flags with `schemas/command-id.schema.json`.
- TEST-commands-rejected-result: Covers REQ-commands-result-envelope and AC-commands-rejected-result-shape by validating `examples/valid-rejected-result.json` and checking rejected results do not imply partial saved-data success.
- TEST-commands-secret-exclusion: Covers REQ-commands-secret-exclusion and AC-commands-no-secret-payloads by scanning command request examples for forbidden password fields.

## JSON Schema checks

- Validate every `examples/valid-*.json` request/result against the matching schema.
- Validate `examples/invalid-command-id.json` against `schemas/command-request.schema.json` and expect failure because `importIbmiMetadata` is not in `schemas/command-id.schema.json`.

## Registry checks

- Every id in `commands/command-registry.yaml` must be present in `schemas/command-id.schema.json`.
- `testConnectionProfile`, `connectConnectionProfile`, `disconnectConnectionProfile`, `importMetadata`, `refreshMetadata`, `compileVirtualDatabase`, and `publishVirtualDatabase` must set `operationOverlayRequired: true`.
- `importMetadata` and `refreshMetadata` must set `activeRuntimeConnectionRequired: true`.
- No command request example may contain a key named `password`, `ibmiPassword`, or `avaticaPassword`.

## Runtime checks

- Unknown command ids are rejected before handler execution.
- Backend-changing commands return `status: applied` only after validation succeeds.
- Rejected command results may include validation issues and must not imply partial saved-data success.
