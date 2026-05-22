---
id: appshell-implementation-ready-current-state-gap-map-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/implementation-detail-map.md
  - ApplicationShell/spec-system.md
testingDeps: []
---

# Current State and Gap Map

## Current state classification

The repo is currently **scaffold-only** for SemanticShell editor surfaces, not implementation-ready.

| Area | Local evidence | Current label | Required label transition |
|---|---|---|---|
| Contract packs | Editor/code/graph packs exist and artifact validators pass. | `contract-only` | May support implementation-ready only after generated bindings and consumer examples exist. |
| Generated frontend contracts | `ApplicationShell/frontend/src/generated/contracts/leumitdb/.gitkeep` and `ApplicationShell/frontend/src/generated/contracts/semantic-shell/.gitkeep` only. | `blocked` | Real generated files with regeneration command and stale-output check. |
| Code surface | `CodeSurfaceHost.tsx` renders `<pre><code>` and issue buttons. | `scaffold-only` | Real CodeMirror 6 host dossier and later runtime integration packet. |
| Graph surface | `GraphSurfaceHost.tsx` renders buttons for nodes/edges. | `scaffold-only` | Real Graphtool/React Flow dossier and later runtime integration packet. |
| Table/form surfaces | Simple shell primitives, no TanStack/JSON Forms integration. | `scaffold-only` | Either explicitly remain scaffold or receive implementation-ready dossiers. |
| Package dependencies | `package.json` lacks CodeMirror, React Flow, TanStack Table, JSON Forms, Zustand/query runtime choices. | `blocked` | Dependency impact analysis with install and verification commands. |
| Frontend verification | `node_modules` absent in current workspace; tests cannot run until install. | `blocked` | Reproducible install/typecheck/test commands from repo root. |
| IBM i/Calcite/Avatica background | Many resources exist, but future packets still depend on linked resources and not a single complete offline dossier per slice. | `structured` | Complete local background dossiers with concrete examples/templates. |

## P0 blockers to implementation-ready claims

- P0-GAP-001: Readiness reports and packet rules do not yet mechanically reject missing implementation dossiers.
- P0-GAP-002: Existing implementation map uses prose status instead of standard readiness labels per slice.
- P0-GAP-003: Codegen path is a manifest checker/stub, not a real generator with checked-in output or stale-output comparison.
- P0-GAP-004: Editor surface host model types are handwritten placeholders and not generated-contract consumers.
- P0-GAP-005: CodeMirror 6, Graphtool, React Flow, table/form runtime details are not consolidated into complete offline implementation dossiers.
- P0-GAP-006: IBM i/Calcite/Avatica backend details are spread across resources; implementation packets still need a slice-local technical background dossier standard and at least one complete exemplar.
- P0-GAP-007: No final verification package proves the repo can reject scaffold-only work while allowing real implementation-ready packets.

## Gap closure acceptance criteria

- AC-GAP-01: Each P0 gap above has an owner lane in [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/02-wave-plan-and-parallelization]].
- AC-GAP-02: No lane is allowed to close by adding links only; it must create local content, validators, or packet templates.
- AC-GAP-03: Any lane that cannot fully close its P0 gap must mark the impacted slice `blocked` with owner, impact, and unblock condition.

## Verification

```bash
python3 ApplicationShell/tools/readiness-report.py --format json --limit 100
rg -n "implementation-ready|scaffold-only|contract-only|runtime-spike|blocked" ApplicationShell/implementation-detail-map.md ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20
```

Expected result: P0 gaps are either closed by changed artifacts or explicitly listed as blockers; no editor-surface slice is described as implementation-ready without satisfying the gate.

# Lane OC-GAP — Current-State and Status Correction

## Contractor and subagents

- Orchestrator-Contractor: OC-GAP.
- Inventory subagent: inspect readiness/status claims in implementation maps, active plans, editor-surface specs, and generated-output folders.
- Status author subagent: update status tables and blockers with standard labels.
- Traceability subagent: map P0 gaps to closing lanes and final acceptance criteria.
- Quality subagent: verify no optimistic readiness claim remains without local evidence.

## Owned files

- `ApplicationShell/implementation-detail-map.md`
- `ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/00-current-state-and-gap-map.md`

## Forbidden files

- `ApplicationShell/tools/**`
- `ApplicationShell/frontend/**`
- `ApplicationShell/backend/**`
- `ApplicationShell/SemanticShell/04-contracts/**`
- `ApplicationShell/LeumitDB/04-contracts/**`
- `.obsidian/**`

## Contractor checklist

- [ ] Read [[ApplicationShell/spec-system#Readiness labels for status reporting]].
- [ ] Read [[ApplicationShell/implementation-detail-map.md]].
- [ ] Confirm owned and forbidden files before editing.
- [ ] Inventory all status/readiness claims touched by this package.
- [ ] Downgrade any optimistic label not backed by local evidence.
- [ ] Add owner, impact, and unblock condition for every `blocked` item.
- [ ] Map every P0 gap to a lane and final acceptance item.
- [ ] Run lane verification commands.
- [ ] Write lane handoff with changed files, evidence, and blockers.

## Implementation tasks for next pass

### Task GAP-01 — status vocabulary inventory

Checklist:

- [ ] Search `ApplicationShell/implementation-detail-map.md` for readiness/status claims.
- [ ] Search active plan/spec files for `ready`, `implementation-ready`, `verified`, `scaffold`, `blocked`, `contract-only`, and `runtime-spike`.
- [ ] Produce a table of every questionable readiness claim.
- [ ] Classify each claim as `accurate`, `too-strong`, `ambiguous`, or `missing evidence`.
- [ ] Record local evidence path for each accurate claim.
- [ ] Record downgrade path for each too-strong or ambiguous claim.

Acceptance:

- [ ] Every editor-surface readiness claim is accounted for.
- [ ] Every generated-contract readiness claim is accounted for.
- [ ] Every backend/runtime readiness claim touched by this package is accounted for.

### Task GAP-02 — implementation-detail-map correction

Checklist:

- [ ] Replace optimistic prose statuses with standard labels.
- [ ] Mark CodeSurfaceHost as `scaffold-only` unless real CodeMirror 6 integration and tests exist.
- [ ] Mark GraphSurfaceHost as `scaffold-only` unless real React Flow/Graphtool integration and tests exist.
- [ ] Mark generated frontend contracts as `blocked` unless real generated files exist and stale-output checks pass.
- [ ] Mark contract packs as `contract-only` unless generated consumers exist.
- [ ] Mark package dependency gaps as `blocked` unless manifests/lockfiles and verification commands prove availability.
- [ ] Add blocker owner and unblock condition for each `blocked` item.
- [ ] Ensure no feature is marked implementation-ready because a dossier exists.

Acceptance:

- [ ] No editor/code/graph slice is labeled implementation-ready without local generated files, dependencies, runtime implementation, and tests.
- [ ] Every `blocked` label has owner, impact, and unblock condition.
- [ ] `ApplicationShell/implementation-detail-map.md` uses the same vocabulary as [[ApplicationShell/spec-system.md]].

### Task GAP-03 — gap-to-lane traceability

Checklist:

- [ ] Map P0-GAP-001 to OC-SPEC and AC-FINAL-01.
- [ ] Map P0-GAP-002 to OC-GAP and AC-FINAL-03.
- [ ] Map P0-GAP-003 to OC-CODEGEN and AC-FINAL-04.
- [ ] Map P0-GAP-004 to OC-CODEGEN plus OC-UI and AC-FINAL-04/05.
- [ ] Map P0-GAP-005 to OC-UI plus OC-RUNTIME and AC-FINAL-05/06/07.
- [ ] Map P0-GAP-006 to OC-BACKEND and AC-FINAL-08.
- [ ] Map P0-GAP-007 to Meta-Orchestrator and AC-FINAL-09/10.
- [ ] Mark any unclosed P0 gap as an explicit final blocker.
- [ ] Confirm no P0 gap is closed by links only.

Acceptance:

- [ ] Each P0 gap has either changed artifacts or a recorded blocker.
- [ ] Final handoff cannot claim repo-wide implementation-ready status if any P0 gap remains open.

## P0 gap traceability checklist

| Gap | Closing lane | Required files changed | Verification | Closure status |
|---|---|---|---|---|
| P0-GAP-001 | OC-SPEC | `spec-system.md`, `readiness-report.py`, tests | Unit tests + readiness report | [ ] closed / [ ] blocked |
| P0-GAP-002 | OC-GAP | `implementation-detail-map.md` | status grep + evidence table | [ ] closed / [ ] blocked |
| P0-GAP-003 | OC-CODEGEN | codegen ApplicationShell/docs/tools/generated outputs | codegen check/test or blocker | [ ] closed / [ ] blocked |
| P0-GAP-004 | OC-CODEGEN + OC-UI | generated types + UI/state dossier | import examples + status labels | [ ] closed / [ ] blocked |
| P0-GAP-005 | OC-UI + OC-RUNTIME | UI/state, CM6, graph dossiers | resource validator + grep guards | [ ] closed / [ ] blocked |
| P0-GAP-006 | OC-BACKEND | IBM i/Calcite/Avatica dossiers | resource validator + grep guards | [ ] closed / [ ] blocked |
| P0-GAP-007 | Meta-Orchestrator | final verification/handoff | final checklist | [ ] closed / [ ] blocked |

## Lane Definition of Done

- [ ] All owned files edited intentionally.
- [ ] No forbidden files touched.
- [ ] All task acceptance criteria checked off or blockers recorded.
- [ ] Every changed status label has local evidence.
- [ ] Every blocker has owner, impact, and unblock condition.
- [ ] P0 gap traceability table is complete.
- [ ] Verification commands run or blocker recorded.
- [ ] Lane handoff completed with changed files, commands, blockers, and follow-up slices.
