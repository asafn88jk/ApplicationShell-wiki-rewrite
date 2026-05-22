---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Provider Input Output Contract Tests

## Traceability checks

- TEST-provider-input-output-valid-request: Covers REQ-provider-input-output-request-shape, REQ-provider-input-output-backend-built-context, and AC-provider-input-output-valid-request by validating `examples/valid-provider-request-metadata.json`.
- TEST-provider-input-output-valid-result: Covers REQ-provider-input-output-result-boundary and AC-provider-input-output-valid-result by validating `examples/valid-provider-result-virtual-database.json`.
- TEST-provider-input-output-direct-save: Covers REQ-provider-input-output-result-boundary and AC-provider-input-output-direct-save-rejected by expecting `examples/invalid-provider-result-direct-save.json` to fail validation.
- TEST-provider-input-output-context-boundaries: Covers REQ-provider-input-output-secret-redaction and REQ-provider-input-output-metadata-input-location by checking provider request context excludes raw secrets and keeps metadata inputs in `contextSnapshot.metadataSetInputs`.
- TEST-provider-input-output-preview-apply-gate: Covers REQ-provider-input-output-preview-apply-gate and AC-provider-input-output-one-change-group by checking proposed changes wait for preview/apply commands.

## Request checks

1. Validate provider requests with `schemas/provider-request.schema.json`.
2. Assert request context is built by the backend from a valid primary selection and optional active secondary selection.
3. Assert connection credentials and raw secrets are absent; only redacted summaries or ids are allowed.
4. Assert metadata set input SQL names appear inside `contextSnapshot.metadataSetInputs`, not as tree node selections.

## Result checks

1. Validate provider results with `schemas/provider-result.schema.json`.
2. Reject `examples/invalid-provider-result-direct-save.json` because providers cannot send `directMutations`.
3. Assert a successful result contains at most one proposed change group.
4. Assert proposed change payload paths are reviewed by preview/apply commands before saved data changes.
5. Assert failed/rejected provider results route to typed errors or Panel/toast messages and do not create proposals.
