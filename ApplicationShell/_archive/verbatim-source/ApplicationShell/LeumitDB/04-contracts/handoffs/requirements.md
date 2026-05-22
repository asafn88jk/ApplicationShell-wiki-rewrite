---
id: leumitdb-handoffs-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/handoffs/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB Handoffs Requirements

These requirements trace the handoff manifest, request, proposal, result schemas, examples, tests, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/handoffs/spec]]. External evidence ingestion, review diff rendering, operation retention, and cancellation cleanup remain governed by [[ApplicationShell/LeumitDB/04-contracts/handoffs/open-gaps]].

## Requirements

- REQ-handoffs-manifest-shape: `schemas/handoff-manifest.schema.json` requires `contractId: leumitdb.handoffs`, semantic `version`, and at least one handoff declaration.
- REQ-handoffs-command-resolution: Manifest `triggerCommandId`, `previewCommandId`, `applyCommandId`, and `discardCommandId` resolve in the commands pack.
- REQ-handoffs-selection-boundary: Handoff requests are created from valid LeumitDB primary selection plus optional active secondary selection; settings/modal content is not an allowed selection kind.
- REQ-handoffs-provider-input: Handoff requests carry a provider request shaped by the provider-input-output contract.
- REQ-handoffs-review-surfaces: Handoff proposals are reviewed through declared LeumitDB surface bindings before apply.
- REQ-handoffs-lifecycle: `previewProposal`, `applyProposal`, and `discardProposal` are the only proposal lifecycle commands declared here, and proposed changes do not apply until `applyProposal` succeeds.

## Acceptance Criteria

- AC-handoffs-valid-manifest: `examples/valid-handoff-manifest.json` validates with `schemas/handoff-manifest.schema.json`.
- AC-handoffs-valid-request-proposal-result: The valid handoff request, proposal, and previewed result examples validate with their corresponding schemas.
- AC-handoffs-settings-rejected: `examples/invalid-handoff-settings-selection.json` is rejected because settings are not handoff selections.
- AC-handoffs-reference-resolution: Manifest command ids resolve in the commands pack and review surface binding ids resolve in the surface-bindings pack.
- AC-handoffs-no-late-apply: Discarded or rejected proposals cannot be applied later without a new handoff operation id.
