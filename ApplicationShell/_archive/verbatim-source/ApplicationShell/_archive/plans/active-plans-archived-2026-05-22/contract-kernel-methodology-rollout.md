---
id: applicationshell-contract-kernel-methodology-rollout-plan
status: completed
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/spec-readiness-audit-2026-05-18.md
  - ApplicationShell/spec-system.md
  - ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec.md
  - ApplicationShell/SemanticShell/04-contracts/contract-kernel/resources/model-contract-dialect.md
  - ApplicationShell/SemanticShell/04-contracts/contract-kernel/tests.md
  - ApplicationShell/SemanticShell/06-backend/command-runtime/spec.md
testingDeps: []
---

# ApplicationShell Contract Methodology Rollout Plan

Goal: import the useful `ApplicationShell/docs/specs` contract method into `ApplicationShell/*` without copying stale product assumptions.

The imported method is:

- bundle discipline: spec, requirements, examples, tests, open gaps;
- contract families: read model, draft model, command, result, event, surface, persistence, validation issue;
- authored artifact discipline: human-authored artifacts produce checked runtime/build artifacts;
- traceability: `REQ-*`, `AC-*`, and `TEST-*` ids connect intent to checks;
- semantic checks: examples must match schemas and commands must match declared handlers/result shapes;
- stale-checkable generated bindings.

The stale content not imported is:

- old virtual-db package boundaries that conflict with current LeumitDB direction;
- old connection-profile DTO exclusions that conflict with per-user IBM i username/password profiles;
- old sidecar lifecycle assumptions.

## Operating rules

- [x] Keep the plan updated after each execution wave.
  - [x] Main thread owns this plan file.
- [x] Use subagents by lane with disjoint write scopes.
  - [x] Workers must not edit files outside their lane.
- [x] Borrow method, not stale content.
  - [x] Any content imported from `ApplicationShell/docs/specs` must be curated and adapted to current ApplicationShell direction.
- [x] Do not hide gaps.
  - [x] Keep `open-gaps.md` until each gap is closed by a concrete artifact or check.
- [x] Preserve current product direction.
  - [x] SemanticShell stays product-neutral.
  - [x] LeumitDB owns the first concrete backend.
  - [x] IBM i credentials stay on per-user connection profiles.

## Target contract-pack shape after this rollout

Each contract pack should converge on:

```text
ApplicationShell/<Bundle>/04-contracts/<contract-name>/
  spec.md
  requirements.md
  schemas/
  api/
  commands/
  persistence/
  examples/
  tests/
  codegen/
  open-gaps.md
```

`requirements.md` should contain:

```text
## Requirements
- REQ-...

## Acceptance Criteria
- AC-...
```

Tests should contain:

```text
- TEST-...
```

## Lane A — Orchestrator / integration

- [x] Create this rollout plan.
  - [x] Persisted plan at [[ApplicationShell/plans/contract-kernel-methodology-rollout]].
- [x] Dispatch Wave 1 workers.
  - [x] Lane B: spec system and validation tooling.
  - [x] Lane C: SemanticShell contract packs.
  - [x] Lane D: LeumitDB access/runtime contract packs.
  - [x] Lane E: LeumitDB command/UI/provider contract packs.
- [x] Integrate Wave 1 outputs.
  - [x] Review changed paths.
  - [x] Fix cross-links and validator issues.
  - [x] Update this plan.
- [x] Run global checks.
  - [x] `python3 ApplicationShell/tools/validate-resource-standard.py --max-errors 200`
  - [x] `python3 ApplicationShell/tools/validate-contract-packs.py --max-errors 200`
  - [x] Contract methodology validator from Lane B.
  - [x] JSON parse check.
- [x] Decide commit boundary.
  - [x] Leave `.obsidian/community-plugins.json` out unless the user explicitly asks.

## Lane B — Spec system and tooling

Write scope:

```text
ApplicationShell/spec-system.md
ApplicationShell/implementation-detail-map.md
ApplicationShell/plans/spec-readiness-audit-2026-05-18.md
ApplicationShell/tools/validate-contract-methodology.py
ApplicationShell/SemanticShell/08-quality/required-checks.md
ApplicationShell/LeumitDB/08-quality/required-checks.md
```

Tasks:

- [x] Add contract methodology standard to [[ApplicationShell/spec-system]].
  - [x] Define imported method from `ApplicationShell/docs/specs`.
  - [x] Define `requirements.md` rules.
  - [x] Define `REQ-*`, `AC-*`, `TEST-*` naming rules.
  - [x] Define semantic validation stages beyond structural validation.
- [x] Rewrite P0.2 in [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
  - [x] State that contract packs now have the method gate but still lack artifact semantic checks.
  - [x] Name `ApplicationShell/SemanticShell/04-contracts/contract-kernel` as the methodological donor.
  - [x] State clearly that stale DTO assumptions are not imported.
- [x] Add initial methodology validator.
  - [x] Check every contract pack has `requirements.md`.
  - [x] Check every `requirements.md` has `REQ-` and `AC-` lines.
  - [x] Check every contract pack has at least one `TEST-` line under `tests/`.
  - [x] Check `spec.md` links or names `requirements.md`.
- [x] Update quality specs with the new command.
  - [x] SemanticShell quality spec names the methodology validator.
  - [x] LeumitDB quality spec names the methodology validator.

## Lane C — SemanticShell contract packs

Write scope:

```text
ApplicationShell/SemanticShell/04-contracts/**
```

Tasks:

- [x] Add `requirements.md` to each SemanticShell contract pack.
  - [x] Each file contains concrete `REQ-*` and `AC-*` ids.
  - [x] Requirements reflect current schemas/examples/open gaps, not invented behavior.
- [x] Add or update test traceability under each pack `tests/` folder.
  - [x] Each pack has `TEST-*` lines tied to its requirements and examples.
- [x] Update each pack `spec.md` artifact map.
  - [x] Link `requirements.md`.
  - [x] Do not duplicate full requirements in `spec.md`.
- [x] Keep open gaps intact.
  - [x] If a gap remains, requirements or tests may reference it as a blocker but must not pretend it is solved.

## Lane D — LeumitDB access/runtime contract packs

Write scope:

```text
ApplicationShell/LeumitDB/04-contracts/users/**
ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/**
ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/**
ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/**
ApplicationShell/LeumitDB/04-contracts/frontend-api/**
```

Tasks:

- [x] Add `requirements.md` to each pack.
  - [x] Preserve current LeumitDB direction for per-user profiles and credentials.
  - [x] Do not import stale virtual-db DTO exclusions.
- [x] Add or update test traceability under each pack `tests/` folder.
  - [x] Each pack has `TEST-*` lines tied to current examples and schemas.
- [x] Update each pack `spec.md` artifact map.
  - [x] Link `requirements.md`.
- [x] Keep open gaps intact and explicit.
  - [x] Do not close crypto/session/JT400/Avatica gaps without concrete artifacts.

## Lane E — LeumitDB command/UI/provider contract packs

Write scope:

```text
ApplicationShell/LeumitDB/04-contracts/commands/**
ApplicationShell/LeumitDB/04-contracts/command-contracts/**
ApplicationShell/LeumitDB/04-contracts/validation-issues/**
ApplicationShell/LeumitDB/04-contracts/saved-states/**
ApplicationShell/LeumitDB/04-contracts/state-and-events/**
ApplicationShell/LeumitDB/04-contracts/operation-overlays/**
ApplicationShell/LeumitDB/04-contracts/node-classes/**
ApplicationShell/LeumitDB/04-contracts/surface-bindings/**
ApplicationShell/LeumitDB/04-contracts/ui-bindings/**
ApplicationShell/LeumitDB/04-contracts/provider-input-output/**
ApplicationShell/LeumitDB/04-contracts/handoffs/**
```

Tasks:

- [x] Add `requirements.md` to each pack.
  - [x] Use current LeumitDB activity/surface model.
  - [x] Keep connections, catalog, virtual database authoring, and management boundaries intact.
- [x] Add or update test traceability under each pack `tests/` folder.
  - [x] Each pack has `TEST-*` lines tied to current examples and schemas.
- [x] Update each pack `spec.md` artifact map.
  - [x] Link `requirements.md`.
- [x] Keep open gaps intact and explicit.
  - [x] Do not close payload/handler/event/transport gaps without concrete artifacts.

## Lane F — Final integration review

- [x] Check that all 28 packs have methodology artifacts.
  - [x] `requirements.md` exists.
  - [x] `REQ-*`, `AC-*`, and `TEST-*` ids exist.
  - [x] `spec.md` links requirements.
- [x] Check stale imports.
  - [x] No old connection-profile exclusions are reintroduced.
  - [x] No sidecar lifecycle wording is reintroduced as current direction.
- [x] Update plan status.
  - [x] Mark completed lanes.
  - [x] Record remaining gaps as Wave 2 semantic validation work.

## Execution log

- 2026-05-18 Plan created.
- 2026-05-18 Wave 1 workers dispatched for lanes B, C, D, and E.

- 2026-05-18 Wave 1 integrated. All 28 contract packs now have requirements and traceable tests. Structural, resource, methodology, and JSON checks pass. Remaining work is artifact semantic validation and generated binding checks.
