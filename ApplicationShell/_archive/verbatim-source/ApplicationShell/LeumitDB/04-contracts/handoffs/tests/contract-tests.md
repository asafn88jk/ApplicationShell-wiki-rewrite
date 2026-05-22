---
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests]]"
---

# Handoffs Contract Tests

## Traceability checks

- TEST-handoffs-valid-manifest: Covers REQ-handoffs-manifest-shape, REQ-handoffs-command-resolution, and AC-handoffs-valid-manifest by validating `examples/valid-handoff-manifest.json`.
- TEST-handoffs-valid-request-proposal-result: Covers REQ-handoffs-provider-input, REQ-handoffs-review-surfaces, and AC-handoffs-valid-request-proposal-result by validating the valid request, proposal, and previewed result examples.
- TEST-handoffs-settings-selection: Covers REQ-handoffs-selection-boundary and AC-handoffs-settings-rejected by expecting `examples/invalid-handoff-settings-selection.json` to fail validation.
- TEST-handoffs-reference-resolution: Covers REQ-handoffs-command-resolution, REQ-handoffs-review-surfaces, and AC-handoffs-reference-resolution by resolving command ids and review surface binding ids.
- TEST-handoffs-lifecycle: Covers REQ-handoffs-lifecycle and AC-handoffs-no-late-apply by checking discarded or rejected proposals cannot be applied without a new operation id.

## Manifest checks

1. Validate `examples/valid-handoff-manifest.json` with `schemas/handoff-manifest.schema.json`.
2. Assert `triggerCommandId`, `previewCommandId`, `applyCommandId`, and `discardCommandId` resolve in [[ApplicationShell/LeumitDB/04-contracts/commands]].
3. Assert every `reviewSurfaceBindingIds[*]` resolves in [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]].
4. Assert no handoff allows `settings` as a selection kind.

## Request/proposal/result checks

1. Validate `examples/valid-handoff-request.json` with `schemas/handoff-request.schema.json`.
2. Validate `examples/valid-handoff-proposal.json` with `schemas/handoff-proposal.schema.json`.
3. Validate `examples/valid-handoff-result-previewed.json` with `schemas/handoff-result.schema.json`.
4. Reject `examples/invalid-handoff-settings-selection.json`.
5. Assert proposed changes do not apply until `applyProposal` returns success.
6. Assert discarded/rejected proposals cannot be applied later without a new handoff operation id.
