---
id: appshell-implementation-ready-wave-plan-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/01-orchestration-model.md
testingDeps: []
---

# Wave Plan and Parallelization

## Wave overview

| Wave | Lane | Contractor | Parallel with | Must finish before | Plan file |
|---|---|---|---|---|---|
| 1 | Spec system and validator upgrade | OC-SPEC | OC-GAP | All later lanes | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/03-spec-system-validator-upgrade]] |
| 1 | Current-state/status correction | OC-GAP | OC-SPEC | Wave 3 final index | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/00-current-state-and-gap-map]] |
| 2 | Contract/codegen dossier | OC-CODEGEN | OC-UI, OC-RUNTIME, OC-BACKEND | Wave 3 integration | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/04-contract-codegen-dossier]] |
| 2 | Editor UI/state dossier | OC-UI | OC-CODEGEN, OC-RUNTIME, OC-BACKEND | Wave 3 integration | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/05-editor-surfaces-ui-state-dossier]] |
| 2 | CodeMirror/Graphtool/React Flow dossier | OC-RUNTIME | OC-CODEGEN, OC-UI, OC-BACKEND | Wave 3 integration | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/06-codemirror-graphtool-reactflow-dossier]] |
| 2 | IBM i/Calcite/Avatica dossier | OC-BACKEND | OC-CODEGEN, OC-UI, OC-RUNTIME | Wave 3 integration | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/07-ibmi-calcite-avatica-dossier]] |
| 2 | LeumitDB implementation repo review | OC-LEUMIT | OC-CODEGEN, OC-UI, OC-RUNTIME, OC-BACKEND | Wave 3 implementation binding | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/09-leumitdb-implementation-repo-review]] |
| 3 | Parallel spec/implementation execution | OC-PARALLEL | OC-PACKETS, OC-E2E, OC-GRAPHIMPORT | Final integration | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/10-parallel-spec-impl-execution]] |
| 3 | Playwright and E2E scope | OC-E2E | OC-PARALLEL, OC-PACKETS | Final verification | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/11-playwright-e2e-scope]] |
| 3 | Cold execution packet production | OC-PACKETS | OC-PARALLEL, OC-E2E, OC-GRAPHIMPORT | Final verification | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/12-cold-execution-packets-production]] |
| 3 | Graphtool import/adaptation | OC-GRAPHIMPORT | OC-PARALLEL, OC-E2E, OC-PACKETS | Graph readiness claim | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/13-graphtool-import-plan]] |
| 4 | Acceptance and verification integration | Meta-Orchestrator | none | Final | [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/08-acceptance-and-verification]] |

## Cross-lane dependency analysis

| If this changes | Also update | Reason |
|---|---|---|
| Implementation-ready gate in [[ApplicationShell/spec-system.md]] | Validator rules, packet template, execution packet projection model, acceptance checks | Gate wording and mechanical enforcement must match. |
| Packet template sections | Existing sample/ready packet references and readiness-report checks | Reports should fail old-shape ready packets. |
| Codegen target layout | Contract pack `codegen/target-files.md`, generated folder manifests, frontend import examples | Generated paths must stay synchronized with examples and consuming hosts. |
| Surface model DTO shape | UI/state dossier, CodeMirror dossier, Graph dossier, generated examples/tests | UI and runtime examples consume the same DTOs. |
| Runtime package choice for graph | Dependency impact analysis, UI controls, React Flow examples, graph verification commands | React Flow APIs shape host code and tests. |
| CodeMirror package set | Dependency impact analysis, code editor templates, test setup, theme examples | CM6 packages are modular and imports must be exact. |
| IBM i type mapping policy | Calcite templates, validation examples, diagnostics, operation progress examples | Type decisions propagate through L0 import and Calcite schema generation. |
| leumitdb implementation path | Cold packet manifests, file ownership, verification commands, status handoff | Packets must target actual code files, not imaginary paths. |
| Playwright selector contract | UI-control dossier, React components, Playwright tests | Selectors must be stable and implemented in components. |
| Graphtool import mode | Frontend dependencies, graph host, graph tests, packet claims | Graph implementation claim depends on whether code is imported, adapted, or React Flow only. |

## Parallel safety

- OC-SPEC and OC-GAP may run together only if OC-GAP does not edit [[ApplicationShell/spec-system.md]] or validator scripts.
- OC-CODEGEN owns generated/codegen docs and tools; other lanes may reference generated paths but must not create generated outputs.
- OC-UI owns UI/state dossier files; OC-RUNTIME owns runtime library dossier files.
- OC-BACKEND owns backend/domain dossier files and must not edit frontend runtime examples except through cross-links approved by the Meta-Orchestrator.
- Wave 3 packet/e2e/import lanes may run in parallel after leumitdb baseline is recorded; final Wave 4 integration is serialized.

## Global forbidden work

- No Playwright/browser E2E in the vault as a substitute for leumitdb verification. Playwright is required in `/Users/anahum/git/leumitdb` for browser-visible implementation claims.
- No claim that a feature implementation exists merely because a dossier/template exists.
- No broad donor repo dumps.
- No raw external URL as a substitute for local implementation detail.
- No edits to `.obsidian/**` as part of this plan.

## Wave entry and exit gates

### Wave 1 entry

- [ ] Meta-Orchestrator has read all package files.
- [ ] Current branch/worktree status is recorded.
- [ ] No lane starts editing before ownership is confirmed.
- [ ] `.obsidian/**` changes are identified as workspace noise and not part of this plan.

### Wave 1 exit

- [ ] `OC-SPEC` tests pass or blockers are recorded.
- [ ] `OC-GAP` status corrections are complete or blockers are recorded.
- [ ] Readiness vocabulary is consistent across `spec-system.md`, projection model, and implementation map.
- [ ] Wave 2 lanes have updated labels to use as source of truth.
- [ ] Wave 2 may not start until all Wave 1 exit items are checked or explicitly blocked with impact.

### Wave 2 exit

- [ ] Each dossier lane has produced its new dossier file or a blocker with owner/impact/unblock condition.
- [ ] Each dossier lane has run its grep guard or recorded why it cannot.
- [ ] Each dossier lane has run applicable validators or recorded why it cannot.
- [ ] `OC-CODEGEN` has chosen Mode A or Mode B.
- [ ] If Mode B, affected implementation claims are blocked until leumitdb generated outputs or explicit non-codegen replacement exists.
- [ ] No lane has edited outside ownership without Meta-Orchestrator reassignment.

### Wave 3 exit

- [ ] Meta-Orchestrator has reconciled all lane handoffs.
- [ ] Parallel spec/implementation truth table is complete.
- [ ] Cold packet families exist and include leumitdb manifests.
- [ ] Playwright scope is implemented or blocking affected browser-visible readiness claims.
- [ ] Graphtool import/adaptation outcome is implemented or blocking graph readiness claims.

### Wave 4 exit

- [ ] Final verification commands have actual recorded output.
- [ ] Skipped commands have reasons and impact.
- [ ] Final handoff distinguishes completed readiness infrastructure from remaining product/runtime blockers.
- [ ] Final handoff lists allowed and forbidden final claims.

## Dependency-ordering checklist

- [ ] OC-SPEC ready-packet validator behavior lands before any lane claims packet readiness.
- [ ] OC-GAP status correction lands before final status claims.
- [ ] OC-CODEGEN Mode A/Mode B decision lands before UI/runtime claims.
- [ ] OC-UI and OC-RUNTIME reconcile generated type assumptions before handoff.
- [ ] OC-BACKEND records unavailable IBM i behavior before any backend readiness claim.
- [ ] OC-LEUMIT records current worktree and implementation gaps before leumitdb edits.
- [ ] OC-PARALLEL synchronizes spec changes with leumitdb implementation paths.
- [ ] OC-E2E adds Playwright where browser-visible implementation is claimed.
- [ ] OC-GRAPHIMPORT imports/adapts Graphtool code when Graphtool behavior is claimed.
- [ ] OC-PACKETS produces complete offline cold packets before final ready claim.
- [ ] Final verification runs after all lane handoffs are present.
