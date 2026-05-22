---
id: contract-pack-hardening-executable-tests-2026-05-19
status: active
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/appshell-readiness-cold-exec-graduation-2026-05-19.md
  - ApplicationShell/plans/verification/contract-gap-triage-2026-05-19.md
  - ApplicationShell/plans/verification/readiness-non-strict-artifact-findings.md
testingDeps:
  - ApplicationShell/tools/readiness-report.py
  - ApplicationShell/tools/validate-contract-packs.py
  - ApplicationShell/tools/validate-contract-methodology.py
  - ApplicationShell/tools/validate-contract-artifacts.py
  - ApplicationShell/tools/codegen/generate-contracts.mjs
---

# Contract Pack Hardening And Executable Tests Plan — 2026-05-19

## Purpose

Finish the open contract-pack work left by [[ApplicationShell/plans/appshell-readiness-cold-exec-graduation-2026-05-19]] C2-C6/C8.

The goal is not to make all of ApplicationShell implemented. The goal is to make each contract pack precise enough that a later cold execution packet can consume it without guessing.

## Starting Counts

Current readiness report baseline:

- 29 contract packs with open gaps.
- 83 open gap items.
- 21 contract packs without executable checks.
- 15 non-strict artifact findings.
- 0 strict artifact errors.
- 0 broken wikilinks.
- 0 broken dependency paths.
- 0 stale codegen target findings.

## Target End State

- [x] Every contract pack `spec.md` has valid `contractKind` metadata.
- [x] Every contract pack `spec.md` has the required sections from [[ApplicationShell/spec-system#`spec.md` requirements]].
- [x] Every open-gap item is one of:
  - [x] resolved in schema/API/command/persistence/tests text and removed from `open-gaps.md`;
  - [x] narrowed to an explicit unblock condition with owner, impact, and expected artifact;
  - [ ] moved to a named deferred item that does not block the next cold packet.
- [ ] No P0 gap remains for the next cold packet sequence in [[ApplicationShell/execution-packets/README]].
- [x] Every contract pack has at least one executable check or an explicit reason why the first executable check belongs to a downstream generated-runtime packet.
- [x] Non-strict artifact findings are either fixed or listed with an accepted reason and next concrete repair.
- [x] Readiness report is updated after work lands.

## Execution Rules

- Use subagents only on disjoint pack groups.
- Workers own only the pack folders named in their lane.
- Workers are not alone in the repo; do not revert other lanes.
- Do not edit `.obsidian/**`.
- Do not edit `materials/**` unless a separate resource-curation task is created.
- Do not edit `ApplicationShell/**`.
- Do not add new product concepts while closing gaps.
- Do not close a gap by deleting it unless the relevant artifact and test/check text now exists.
- Prefer small exact examples over prose explanations.
- Keep UI, backend, and generated target paths aligned with existing package roots.

## Parallel Shape

Wave 0 is main-thread setup. Wave 1 lanes can run in parallel after Wave 0. Wave 2 fixes non-strict findings and executable checks after the affected packs are hardened. Wave 3 is main-thread integration.

---

## Wave 0 — Main Inventory And Guardrails

Owner: main thread.

Files owned:

- `ApplicationShell/plans/contract-pack-hardening-executable-tests-2026-05-19.md`
- `ApplicationShell/plans/verification/contract-gap-triage-2026-05-19.md`
- `ApplicationShell/plans/verification/readiness-non-strict-artifact-findings.md`

Tasks:

- [x] W0.1 Run readiness report and save current counts in this plan if they changed.
- [x] W0.2 Confirm the allowed `contractKind` values from [[ApplicationShell/spec-system]].
- [x] W0.3 Create a per-pack checklist table for all 32 contract packs.
- [x] W0.4 Add columns for:
  - [x] `contractKind` present;
  - [x] required `spec.md` sections present;
  - [x] gap count;
  - [x] P0 count;
  - [x] executable check present;
  - [x] non-strict findings present.
- [x] W0.5 Assign each pack to exactly one worker lane.
- [ ] W0.6 Define the next cold packet sequence blockers from [[ApplicationShell/execution-packets/README]].

Verification:

- [x] Run `python3 ApplicationShell/tools/readiness-report.py --limit 5`.
- [x] Run `python3 ApplicationShell/tools/readiness-report.py --format json --limit 100`.

---

## Lane A — SemanticShell Generic Contracts

Owner: SemanticShell contract worker.

Files owned:

- `ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/command-validation-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/event-bus-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/node-selection-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/saved-state-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/state-management-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/theme-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/**`

Tasks:

- [x] A1 Add or correct `contractKind` in every owned `spec.md`.
- [x] A2 Normalize required `spec.md` sections in every owned pack.
- [ ] A3 Close P2 codegen-layout gaps already resolved by [[ApplicationShell/tools/codegen/README]].
- [ ] A4 For startup validation order gaps, either:
  - [ ] add a small startup validation contract note; or
  - [ ] narrow each gap to the exact future packet that owns it.
- [ ] A5 For state and saved-state P0 gaps, define minimum patch/restore semantics needed by first packets.
- [x] A6 Add executable checks for packs currently lacking them:
  - [x] code editor surface;
  - [x] theme contract.
- [x] A7 Repair the SemanticShell handoff non-strict finding or record the exact schema-name inference limitation.
- [ ] A8 Update open gaps only after artifact/test text exists.

Verification:

- [x] Run `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell`.

---

## Lane B — LeumitDB Users, Connection, And Avatica Contracts

Owner: LeumitDB access/runtime worker.

Files owned:

- `ApplicationShell/LeumitDB/04-contracts/users/**`
- `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/**`
- `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/**`
- `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/**`
- relevant links in:
  - `ApplicationShell/LeumitDB/06-backend/user-management/spec.md`
  - `ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md`
  - `ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md`

Tasks:

- [x] B1 Add or correct `contractKind` in every owned `spec.md`.
- [x] B2 Normalize required `spec.md` sections in every owned pack.
- [x] B3 Resolve or narrow remaining user error-code gap.
- [x] B4 Resolve or narrow connection timeout/JT400-property and TLS fixture gaps.
- [x] B5 Resolve Avatica URL encoding and error-code gaps, using simple names as the current minimum if accepted.
- [x] B6 Resolve Avatica dependency/module path gap by linking to backend/client build packet, or pin the version if already selected.
- [x] B7 Add executable contract checks for URL/profile/user examples.
- [x] B8 Fix or accept the non-strict findings for:
  - [x] `ibmi-connection-profiles/examples/valid/connect-profile-request.json`;
  - [x] `ibmi-connection-profiles/persistence/connection-profiles.sql`;
  - [x] `users/persistence/users.sql`.
- [x] B9 Confirm examples do not show IBM i password in Avatica URL.

Verification:

- [x] Run LeumitDB contract validators.
- [x] Run codegen check if codegen target files changed.

---

## Lane C — LeumitDB Command, API, Operation, And Event Contracts

Owner: LeumitDB runtime-command worker.

Files owned:

- `ApplicationShell/LeumitDB/04-contracts/command-contracts/**`
- `ApplicationShell/LeumitDB/04-contracts/commands/**`
- `ApplicationShell/LeumitDB/04-contracts/frontend-api/**`
- `ApplicationShell/LeumitDB/04-contracts/operation-overlays/**`
- `ApplicationShell/LeumitDB/04-contracts/state-and-events/**`

Tasks:

- [x] C1 Add or correct `contractKind` in every owned `spec.md`.
- [x] C2 Normalize required `spec.md` sections in every owned pack.
- [ ] C3 Define per-command payload DTO schema status:
  - [ ] concrete schema exists; or
  - [ ] explicit no-payload marker exists; or
  - [ ] named future packet owns it.
- [ ] C4 Define preview/apply behavior per command.
- [ ] C5 Align frontend API endpoint schemas with referenced packs instead of duplicating fields.
- [ ] C6 Decide current-active connection read model for frontend API.
- [ ] C7 Define operation-event transport/routing enough for first operation window packets.
- [x] C8 Add executable checks for command examples and operation event examples.
- [x] C9 Fix or accept non-strict findings for:
  - [x] `command-contracts/examples/invalid-command-contract-missing-result-targets.json`;
  - [x] `operation-overlays/examples/invalid-operation-overlay-event-password-log.json`;
  - [x] `operation-overlays/examples/valid-operation-overlay-event-import-started.json`;
  - [x] `operation-overlays/examples/valid-operation-overlay-event-progress.json`;
  - [x] `state-and-events/examples/invalid-product-event-password.json`.

Verification:

- [x] Run LeumitDB contract validators.
- [x] Run frontend tests if command/UI binding files are touched.

---

## Lane D — LeumitDB Metadata, Node, Surface, And UI Contracts

Owner: LeumitDB UI/model worker.

Files owned:

- `ApplicationShell/LeumitDB/04-contracts/l0-relationships/**`
- `ApplicationShell/LeumitDB/04-contracts/node-classes/**`
- `ApplicationShell/LeumitDB/04-contracts/surface-bindings/**`
- `ApplicationShell/LeumitDB/04-contracts/ui-bindings/**`
- related frontend descriptions only when needed for consistency:
  - `ApplicationShell/LeumitDB/05-frontend/current-activity-model.md`
  - `ApplicationShell/LeumitDB/05-frontend/activity-layouts/**`

Tasks:

- [x] D1 Add or correct `contractKind` in every owned `spec.md`.
- [x] D2 Normalize required `spec.md` sections in every owned pack.
- [ ] D3 Resolve or narrow L0 relationship UUID/DDL/type-compatibility gaps.
- [ ] D4 Ensure relationship examples follow current decisions:
  - [ ] UUID references;
  - [ ] no repeated table/column data copied into relationship body;
  - [ ] no displayed relationship set tree node;
  - [ ] contextual relationship editing from object surfaces.
- [ ] D5 Resolve node-class ID/sort/drag gaps or map them to frontend implementation packet.
- [ ] D6 Resolve surface model field schema gaps by adding or linking exact schemas.
- [ ] D7 Resolve UI labels/icons/shortcut/test-id gaps if already defined by frontend layout specs.
- [x] D8 Add executable checks for L0 relationship, node-class, surface-binding, and UI-binding examples.
- [x] D9 Fix or accept non-strict findings for:
  - [x] `node-classes/examples/invalid-metadata-input-tree-node.json`;
  - [x] `surface-bindings/examples/invalid-command-bar-context-menu-drift.json`;
  - [x] `surface-bindings/examples/valid-metadata-graph-secondary-selection.json`;
  - [x] `surface-bindings/examples/valid-sql-code-secondary-selection.json`;
  - [x] `ui-bindings/examples/invalid-missing-context-menu-command.json`;
  - [x] `ui-bindings/examples/invalid-secondary-binding-target.json`.

Verification:

- [x] Run LeumitDB contract validators.
- [x] Run frontend tests if activity layout or binding files are changed.

---

## Lane E — LeumitDB VDB, Saved State, Provider, Handoff, Function Pack, Permission Contracts

Owner: LeumitDB authoring/persistence worker.

Files owned:

- `ApplicationShell/LeumitDB/04-contracts/saved-states/**`
- `ApplicationShell/LeumitDB/04-contracts/provider-input-output/**`
- `ApplicationShell/LeumitDB/04-contracts/handoffs/**`
- `ApplicationShell/LeumitDB/04-contracts/function-packs/**`
- `ApplicationShell/LeumitDB/04-contracts/object-permissions/**`
- related backend/frontend links only when needed:
  - `ApplicationShell/LeumitDB/06-backend/function-packs/spec.md`
  - `ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout.md`
  - `ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout.md`

Tasks:

- [x] E1 Add or correct `contractKind` in every owned `spec.md`.
- [x] E2 Normalize required `spec.md` sections in every owned pack.
- [ ] E3 Define saved-state minimum content, storage, restore conflict behavior, and naming collision behavior.
- [ ] E4 Decide whether saved-state P0 gaps block first backend packets or only later management UI packets.
- [ ] E5 Resolve provider input/output size, diff path, and retention gaps by pointing to existing operation/handoff contracts or narrowing scope.
- [ ] E6 Resolve handoff artifact, diff rendering, and operation cleanup gaps by narrowing to current product needs.
- [x] E7 Add executable checks for function-pack and object-permission packs currently lacking checks, or mark them blocked by later implementation packet with exact reason.
- [ ] E8 Ensure CodeMirror Java/SQL reuse decision stays in SemanticShell where generic.

Verification:

- [x] Run LeumitDB contract validators.
- [x] Run codegen check if target manifests changed.

---

## Lane F — Executable Check Harness And Codegen Alignment

Owner: tooling worker.

Files owned:

- `ApplicationShell/tools/validate-contract-artifacts.py`
- `ApplicationShell/tools/validate-contract-methodology.py`
- `ApplicationShell/tools/validate-contract-packs.py`
- `ApplicationShell/tools/codegen/**`
- `ApplicationShell/frontend/package.json`
- `ApplicationShell/codegen/README.md`
- `ApplicationShell/tools/codegen/README.md`

Tasks:

- [x] F1 Define what counts as an executable check for current contract packs.
- [x] F2 Add validator support only where it removes false non-strict findings without hiding real problems.
- [ ] F3 Add a report field listing packs without executable checks by lane.
- [ ] F4 Add a report field listing P0 gap count when gap severity is machine-readable.
- [x] F5 If needed, define a minimal `tests/executable-checks.*` convention.
- [x] F6 Add Python or Node tests for any tooling change.
- [x] F7 Keep `codegen:check` read-only.
- [x] F8 Keep `codegen:contracts` safe until real generators exist.

Verification:

- [x] Run `python3 -m unittest discover -s ApplicationShell/tools -p 'test_*.py'`.
- [x] Run `pnpm --dir ApplicationShell/frontend codegen:test`.
- [x] Run `pnpm --dir ApplicationShell/frontend codegen:check`.
- [x] Run `pnpm --dir ApplicationShell/frontend codegen:contracts`.

---

## Lane G — Non-Strict Artifact Finding Closure

Owner: artifact repair worker.

Files owned:

- `ApplicationShell/plans/verification/readiness-non-strict-artifact-findings.md`
- Only the exact example/schema/persistence files listed in that note, unless the owning lane already claimed them.

Tasks:

- [x] G1 Classify each of the 15 findings:
  - [x] validator inference limitation;
  - [x] missing schema reference;
  - [x] invalid example accepted by loose schema;
  - [x] valid example rejected by wrong schema inference;
  - [x] persistence DDL scan needs accepted note.
- [x] G2 For missing schema references, add explicit schema mapping or rename examples to match existing schema names.
- [x] G3 For invalid examples accepted by loose schema, tighten schema or add executable negative test.
- [x] G4 For valid examples rejected by wrong inferred schema, add explicit reference or adjust filename shape.
- [x] G5 For persistence DDL scan findings, document accepted scan limitation or add stronger parser test if useful.
- [x] G6 Update [[ApplicationShell/plans/verification/readiness-non-strict-artifact-findings]] with final status for each item.

Verification:

- [x] Run `python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB`.
- [x] Run readiness report with `--write-non-strict-findings`.

---

## Integration Lane — Main Thread Only

Owner: main thread.

Tasks:

- [x] M1 Review all lane outputs for overlapping edits.
- [x] M2 Confirm no lane deleted unresolved gaps without artifact/test support.
- [x] M3 Confirm every pack has `contractKind` metadata.
- [x] M4 Confirm every pack `spec.md` has required sections or a tracked exception.
- [ ] M5 Confirm each next cold packet has no unresolved P0 blocker.
- [x] M6 Update [[ApplicationShell/plans/verification/contract-gap-triage-2026-05-19]] with final counts.
- [x] M7 Update [[ApplicationShell/plans/verification/readiness-non-strict-artifact-findings]] with final counts.
- [ ] M8 Update [[ApplicationShell/execution-packets/README]] packet statuses if a packet becomes ready.
- [x] M9 Create final verification note under `ApplicationShell/plans/verification/`.
- [ ] M10 Commit only after verification passes and user asks.

Final verification:

- [x] Run `python3 ApplicationShell/tools/readiness-report.py --limit 10 --write-non-strict-findings`.
- [x] Run `python3 ApplicationShell/tools/readiness-report.py --format json --limit 100`.
- [x] Run `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB`.
- [x] Run `python3 -m unittest discover -s ApplicationShell/tools -p 'test_*.py'`.
- [x] Run `pnpm --dir ApplicationShell/frontend codegen:test`.
- [x] Run `pnpm --dir ApplicationShell/frontend codegen:check`.
- [x] Run `pnpm --dir ApplicationShell/frontend typecheck`.
- [x] Run `pnpm --dir ApplicationShell/frontend lint`.
- [x] Run `pnpm --dir ApplicationShell/frontend test`.
- [x] Run `git diff --check -- ApplicationShell .gitignore`.

---

## Pack Checklist

### SemanticShell Packs

| Pack | Lane | Gaps | Missing executable check | Non-strict finding |
|---|---:|---:|---:|---:|
| [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]] | A | 0 | yes | no |
| [[ApplicationShell/SemanticShell/04-contracts/command-validation-contract]] | A | 3 | no | no |
| [[ApplicationShell/SemanticShell/04-contracts/editor-surface-contract]] | A | 3 | no | no |
| [[ApplicationShell/SemanticShell/04-contracts/event-bus-contract]] | A | 3 | no | no |
| [[ApplicationShell/SemanticShell/04-contracts/graph-surface-contract]] | A | 3 | no | no |
| [[ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract]] | A/G | 3 | no | yes |
| [[ApplicationShell/SemanticShell/04-contracts/node-selection-contract]] | A | 3 | no | no |
| [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]] | A | 3 | no | no |
| [[ApplicationShell/SemanticShell/04-contracts/saved-state-contract]] | A | 3 | no | no |
| [[ApplicationShell/SemanticShell/04-contracts/state-management-contract]] | A | 3 | no | no |
| [[ApplicationShell/SemanticShell/04-contracts/theme-contract]] | A | 1 | yes | no |
| [[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]] | A | 3 | no | no |
| [[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]] | A | 3 | no | no |

### LeumitDB Packs

| Pack | Lane | Gaps | Missing executable check | Non-strict finding |
|---|---:|---:|---:|---:|
| [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]] | B | 3 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | B | 3 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/command-contracts]] | C/G | 3 | yes | yes |
| [[ApplicationShell/LeumitDB/04-contracts/commands]] | C | 3 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/frontend-api]] | C | 3 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/function-packs]] | E | 0 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/handoffs]] | E | 3 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | B/G | 2 | yes | yes |
| [[ApplicationShell/LeumitDB/04-contracts/l0-relationships]] | D | 3 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/node-classes]] | D/G | 3 | yes | yes |
| [[ApplicationShell/LeumitDB/04-contracts/object-permissions]] | E | 0 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | C/G | 4 | yes | yes |
| [[ApplicationShell/LeumitDB/04-contracts/provider-input-output]] | E | 3 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states]] | E | 3 | yes | no |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | C/G | 3 | yes | yes |
| [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | D/G | 3 | yes | yes |
| [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | D/G | 3 | yes | yes |
| [[ApplicationShell/LeumitDB/04-contracts/users]] | B/G | 1 | yes | yes |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | D | 3 | yes | no |

## Progress Log

- 2026-05-19: Plan created from readiness report baseline after commit `fd7489b`.
- 2026-05-19: Execution pass added executable-check files to all packs, added hardening checklist sections to specs, narrowed open-gap bullets with owner/impact/unblock, fixed schema inference filenames, added surface secondary-selection schema, and reduced non-strict artifact findings from 15 to 2.
- 2026-05-19: Final verification passed; see [[ApplicationShell/plans/verification/contract-pack-hardening-execution-verification-2026-05-19]].
