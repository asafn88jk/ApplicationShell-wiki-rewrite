---
id: leumitdb-provider-input-output-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# LeumitDB Provider Input Output Requirements

These requirements trace the provider request/result schemas, examples, tests, and open gaps in [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec]]. Provider capability naming, maximum context size, artifact retention, and proposal diff path grammar remain governed by [[ApplicationShell/LeumitDB/04-contracts/provider-input-output/open-gaps]].

## Requirements

- REQ-provider-input-output-request-shape: `schemas/provider-request.schema.json` requires `requestId`, `providerCapability`, `intent`, `primarySelection`, `userContext`, and `contextSnapshot`.
- REQ-provider-input-output-backend-built-context: Provider inputs are built by the backend from a valid primary selection and optional active secondary selection.
- REQ-provider-input-output-secret-redaction: Provider requests must omit raw credentials and secrets; only redacted summaries or ids are allowed.
- REQ-provider-input-output-metadata-input-location: Metadata set input SQL names appear inside `contextSnapshot.metadataSetInputs`, not as tree node selections.
- REQ-provider-input-output-result-boundary: Provider results can return messages, typed failure/rejection, or at most one proposed change group; they cannot directly mutate saved LeumitDB data.
- REQ-provider-input-output-preview-apply-gate: Proposed change payload paths are reviewed by preview/apply commands before saved data changes.

## Acceptance Criteria

- AC-provider-input-output-valid-request: `examples/valid-provider-request-metadata.json` validates with `schemas/provider-request.schema.json`.
- AC-provider-input-output-valid-result: `examples/valid-provider-result-virtual-database.json` validates with `schemas/provider-result.schema.json`.
- AC-provider-input-output-direct-save-rejected: `examples/invalid-provider-result-direct-save.json` is rejected because providers cannot send `directMutations`.
- AC-provider-input-output-one-change-group: Successful provider results contain at most one `proposedChangeGroup`.
- AC-provider-input-output-failure-routing: Failed or rejected provider results route to typed errors or Panel/toast messages and do not create proposals.
