---
id: handoff-proposal-contract-requirements
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Handoff Proposal Contract Requirements

Traceable requirements for [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/spec.md]].

## Requirements

- REQ-handoff-proposal-contract-shape: Handoff contracts require ids, title, trigger command id, allowed selection kinds, input/output kinds, provider capability, review surface hosts, and preview/apply/discard command ids.
- REQ-handoff-proposal-envelope: Handoff envelopes pair one handoff contract with one proposal.
- REQ-handoff-proposal-change-group: Handoff proposals require operation details and a change group.
- REQ-handoff-proposal-review-surfaces: Review surface host ids are limited to registered editor surface host kinds.
- REQ-handoff-proposal-apply-path: Change groups cannot move from pending to applied without the apply command path.

## Acceptance Criteria

- AC-handoff-proposal-valid-envelope-accepted: `handoff-envelope.valid.json` validates against `handoff-envelope.schema.json`.
- AC-handoff-proposal-invalid-envelope-rejected: `handoff-proposal.invalid.json` fails for invalid command identifiers, selection kinds, review surface ids, status values, and payload types.
- AC-handoff-proposal-subschemas-accepted: The valid example `contract` and `proposal` sections validate against their individual schemas.
- AC-handoff-proposal-apply-command-required: Pending changes are not treated as applied unless the apply command path is used.
