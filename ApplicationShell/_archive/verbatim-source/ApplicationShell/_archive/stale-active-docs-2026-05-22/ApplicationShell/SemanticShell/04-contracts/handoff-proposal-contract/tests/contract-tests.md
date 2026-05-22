---
id: handoff-proposal-contract-contract-tests
status: draft
kind: contract-test
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/spec.md
testingDeps: []
---

# Handoff Proposal Contract Pack Tests

## Exact schema checks

- `examples/handoff-envelope.valid.json` must pass `schemas/handoff-envelope.schema.json`.
- `examples/handoff-proposal.invalid.json` must fail `schemas/handoff-envelope.schema.json` because command identifiers, selection kinds, review surface ids, status values, and payload types are invalid.
- `examples/handoff-envelope.valid.json#/contract` must pass `schemas/handoff-contract.schema.json`.
- `examples/handoff-envelope.valid.json#/proposal` must pass `schemas/handoff-proposal.schema.json`.

## Syntax checks

- JSON syntax: `python3 -m json.tool <file>` for every `*.json` file in this pack.

## Target implementation files

- `ApplicationShell/frontend/src/semantic-shell/handoffs/handoffTypes.ts`
- `ApplicationShell/frontend/src/semantic-shell/handoffs/handoffProposalStore.ts`
- `ApplicationShell/frontend/src/semantic-shell/components/ProposalReview.tsx`

## Target test files

- `ApplicationShell/frontend/src/semantic-shell/handoffs/handoffProposalStore.test.ts`
- `ApplicationShell/frontend/src/semantic-shell/components/ProposalReview.test.tsx`

## Required assertions

- Preview, apply, and discard commands are explicit command identifiers.
- Proposal review surfaces resolve to registered editor surface hosts.
- Change groups cannot move from pending to applied without the apply command path.
