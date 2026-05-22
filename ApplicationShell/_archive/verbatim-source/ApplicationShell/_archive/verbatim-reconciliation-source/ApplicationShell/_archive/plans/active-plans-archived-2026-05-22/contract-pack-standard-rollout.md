---
id: applicationshell-contract-pack-standard-rollout-plan
status: completed
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/tools/validate-resource-standard.py
testingDeps: []
---

# ApplicationShell Contract Pack Standard Rollout Plan

Goal: turn prose/TypeScript-sketch contracts into cold-implementation contract packs with schemas, API/command boundaries, persistence rules, examples, and tests where applicable.

Baseline commit: `59ffd0c` (`docs(appshell): apply resource standard`).

## Operating rules

- [x] Keep this plan updated after every work session.
  - [x] Main thread owns checkbox updates after integrating subagent output.
- [x] Use subagents by lane, not by random file batch.
  - [x] Each subagent owns only the contract paths listed below.
- [x] Do not invent behavior.
  - [x] If a contract detail is unknown, record the exact gap in that contract pack instead of fabricating it.
- [x] Prefer real artifacts over prose.
  - [x] JSON Schema, OpenAPI, command YAML, SQL DDL/rules, examples, and tests are preferred over TypeScript sketches.
- [x] Keep existing readable entry notes.
  - [x] Existing `04-contracts/*.md` notes may become short indexes that link their contract pack artifacts.
- [x] Preserve product boundaries.
  - [x] SemanticShell stays product-neutral; LeumitDB carries IBM i, Calcite, Avatica, and product-specific contracts.

## Contract pack shape

- [x] Add this canonical shape to [[ApplicationShell/spec-system]].
  - [x] Document when a contract needs each folder and which checks make it cold-ready.

```text
ApplicationShell/<Bundle>/04-contracts/<contract-name>/
  spec.md
  schemas/
    *.schema.json
  api/
    openapi.yaml
  commands/
    *.yaml
  persistence/
    *.sql
    persistence-rules.md
  examples/
    *.json
  tests/
    contract-tests.md
    api-tests.md
    e2e-tests.md
  codegen/
    target-files.md
  open-gaps.md
```

Use only the folders needed by that contract. Backend-saved and API-crossing contracts should normally include all relevant folders.

## Lane A — Orchestrator / integration

- [x] Create this rollout plan.
  - [x] Persisted plan at [[ApplicationShell/plans/contract-pack-standard-rollout]].
- [x] Run Wave 1.
  - [x] Spawned Lane B, C, D, E, F, and G workers with disjoint write scopes.
- [x] Integrate Wave 1 outputs.
  - [x] Review diffs, fix cross-links, update this plan, and run validation.
- [x] Decide commit boundary.
  - [x] Wave 1 committed in this changeset; `.obsidian/community-plugins.json` stayed out.

## Lane B — Contract-pack standard and validation

- [x] Extend the spec system.
  - [x] Add contract-pack standard, cold-ready checklist, folder rules, and artifact metadata rules to [[ApplicationShell/spec-system]].
- [x] Extend validation tooling.
  - [x] Update [[ApplicationShell/tools/validate-resource-standard.py]] or add a sibling validator for contract packs.
- [x] Update quality specs.
  - [x] Add contract-pack checks to SemanticShell and LeumitDB `08-quality` specs.
- [x] Define repeatable commands.
  - [x] Document exact validation commands for all contract packs.

## Lane C — SemanticShell core runtime contracts

- [x] Deepen command/runtime contracts.
  - [x] Contract-pack [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]].
- [x] Deepen state/event contracts.
  - [x] Contract-pack [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]], [[ApplicationShell/SemanticShell/04-contracts/state-management-contract]], and [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract]].
- [x] Deepen operation overlay contract.
  - [x] Contract-pack [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]].
- [x] Add examples and tests.
  - [x] Include valid/invalid examples and contract-test notes for each pack.

## Lane D — SemanticShell surface/contribution contracts

- [x] Deepen editor surface contracts.
  - [x] Contract-pack [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] and [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]].
- [x] Deepen UI binding and selection contracts.
  - [x] Contract-pack [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] and [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]].
- [x] Deepen contribution/handoff contracts.
  - [x] Contract-pack [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]] and [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract]].
- [x] Add examples and tests.
  - [x] Include generated-surface, custom-renderer, graph-surface, and contribution examples.
- [x] Deepen theme contract.
  - [x] Contract-pack [[ApplicationShell/SemanticShell/04-contracts/theme-contract]].

## Lane E — LeumitDB users, connections, Avatica, frontend API

- [x] Deepen user contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/users]].
- [x] Deepen IBM i connection profile contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] with schemas, API, commands, persistence, examples, tests, and codegen targets.
- [x] Deepen Avatica connection contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] and [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]].
- [x] Deepen frontend API boundary.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/frontend-api]].

## Lane F — LeumitDB commands, validation, state, operations

- [x] Deepen command contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/commands]] and [[ApplicationShell/LeumitDB/04-contracts/command-contracts]].
- [x] Deepen validation contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/validation-issues]].
- [x] Deepen saved state and event contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/saved-states]] and [[ApplicationShell/LeumitDB/04-contracts/state-and-events]].
- [x] Deepen operation overlay contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]].

## Lane G — LeumitDB UI contribution/provider contracts

- [x] Deepen node class contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/node-classes]].
- [x] Deepen surface and UI binding contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] and [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]].
- [x] Deepen provider and handoff contracts.
  - [x] Contract-pack [[ApplicationShell/LeumitDB/04-contracts/provider-input-output]] and [[ApplicationShell/LeumitDB/04-contracts/handoffs]].
- [x] Add examples and tests.
  - [x] Include activity/tree/surface/provider examples and invalid-contract checks.

## Lane H — Global verification

- [x] Validate resource standard.
  - [x] Run `python3 ApplicationShell/tools/validate-resource-standard.py`.
- [x] Validate contract packs.
  - [x] Run the contract-pack validator from Lane B.
- [x] Check JSON/YAML syntax.
  - [x] Parse all `04-contracts/**/*.json`, `04-contracts/**/*.yaml`, and `04-contracts/**/*.yml`.
- [x] Check links and banned wording.
  - [x] Ensure new notes pass wikilink and wording checks.
- [x] Check git hygiene.
  - [x] Confirm `.obsidian/community-plugins.json` remains uncommitted.

## Execution log

- 2026-05-18 Wave 1 started.
  - Lane B worker: contract-pack standard and validation.
  - Lane C worker: SemanticShell core runtime contracts.
  - Lane D worker: SemanticShell surface/contribution contracts.
  - Lane E worker: LeumitDB users, connections, Avatica, frontend API.
  - Lane F worker: LeumitDB commands, validation, state, operations.
  - Lane G worker: LeumitDB UI contribution/provider contracts.

- 2026-05-18 Wave 1 integrated.
  - Created 28 contract packs across SemanticShell and LeumitDB.
  - Added [[ApplicationShell/tools/validate-contract-packs.py]] and validator tests.
  - Validation passed: contract packs, resource standard, JSON syntax, and diff check.

- 2026-05-18 Wave 1 committed.
  - Commit message: `docs(appshell): add contract packs`.

## Known open items

- [x] Exact backend library leaves from previous plan carried forward to [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
  - [x] JT400, Avatica, Spring, Jena, and no-mock fixtures remain Wave 2 backend enrichment work.
- [x] Codegen tool choice carried forward to [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
  - [x] Contract packs list target files now; generator/tooling remains Wave 2 contract semantic-check work.

## Completion note

- 2026-05-18 Plan completed as a rollout. Remaining decisions and enrichment work moved to [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
