---
id: handoff-proposal-contract-traceability-tests
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/spec.md
  - ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/requirements.md
testingDeps: []
---

# Handoff Proposal Contract Traceability Tests

These test ids map [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/requirements.md]] to the existing schemas, examples, catalogs, and assertions in this pack.

## Tests

- TEST-handoff-proposal-envelope-examples: Validate `examples/handoff-envelope.valid.json` and `examples/handoff-proposal.invalid.json` against `schemas/handoff-envelope.schema.json`; covers `REQ-handoff-proposal-envelope`, `AC-handoff-proposal-valid-envelope-accepted`, and `AC-handoff-proposal-invalid-envelope-rejected`.
- TEST-handoff-proposal-subschemas: Validate the valid example `contract` and `proposal` sections against their specific schemas; covers `REQ-handoff-proposal-contract-shape`, `REQ-handoff-proposal-change-group`, and `AC-handoff-proposal-subschemas-accepted`.
- TEST-handoff-proposal-apply-path: Check review assertions for explicit preview/apply/discard command ids and apply-only completion; covers `REQ-handoff-proposal-review-surfaces`, `REQ-handoff-proposal-apply-path`, and `AC-handoff-proposal-apply-command-required`.
