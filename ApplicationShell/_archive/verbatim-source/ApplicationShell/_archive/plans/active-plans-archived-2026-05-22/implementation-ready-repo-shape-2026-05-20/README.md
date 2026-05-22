---
id: appshell-implementation-ready-repo-shape-plan-2026-05-20
status: invalidated
kind: plan
owner: ApplicationShell
readiness: product-blocked
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/execution-packet-projection-model-2026-05-19.md
  - ApplicationShell/implementation-detail-map.md
testingDeps:
  - ApplicationShell/tools/readiness-report.py
  - ApplicationShell/tools/validate-resource-standard.py
  - ApplicationShell/tools/validate-contract-artifacts.py
---

# Implementation-Ready Repo Shape Plan Package

## INVALIDATED — Product readiness failure discovered 2026-05-20 14:10 IDT

This package may not be used to claim repo/product implementation readiness. It produced verified slice packets while the implementation repo still booted as a hardcoded single-activity fixture without login, authenticated shell, user-management integration, activity registry, product E2E, or visual sanity evidence.

Read:

- [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/16-failed-implementation-audit]]
- [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/17-product-readiness-recovery-gates]]
- [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/18-zero-trust-execution-system]]
- [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/19-zero-trust-council-report]]

The only allowed claim from the previous work is slice-level evidence. Product readiness is blocked until the wave-04 product recovery packets pass and `validate-product-readiness.py` returns zero issues.

This package defines the next implementation pass. When the user writes **"implement"**, the executor should use this package as the controlling plan to bring ApplicationShell from scaffold/contract-only status to the new implementation-ready standard in [[ApplicationShell/spec-system#Implementation-ready gate]].

This package now controls a two-repo implementation-readiness pass: this vault/spec repo plus the actual implementation repo at `/Users/anahum/git/leumitdb`. It upgrades the spec system and requires cold execution packets that are complete enough for offline implementation, while also requiring leumitdb to be reviewed and used as the executable proof target.

## Added execution-control doctrine

- `14-meta-orchestrator-execution-charter.md` defines unattended execution, dynamic agent replacement, git policy, preempt recovery, skill routing, and reference paths.
- `15-progress-telemetry-verification-system.md` defines packet progress logs, telemetry incident records, wave dashboards, and readiness rollups.

## Scope

In scope:

- upgrade the spec system and validators so `implementation-ready` cannot be claimed by scaffold-only work;
- create offline implementation dossiers for editor surfaces, CodeMirror 6, Graphtool/React Flow, frontend state management, generated contracts/codegen, and IBM i/Calcite/Avatica background;
- convert current editor-surface status from prose optimism to evidence-based readiness labels;
- create executable packet templates and example packets using the new standard;
- enable parallel execution by a Meta-Orchestrator and Orchestrator-Contractor agents with subagents;
- review `/Users/anahum/git/leumitdb` as the live implementation repo and bind packet manifests to real implementation paths;
- run spec-repo and implementation-repo work in parallel with synchronization gates;
- bring Playwright/browser E2E into scope for leumitdb implementation verification;
- produce complete cold execution packet families mirrored into the implementation repo;
- import or adapt Graphtool code into leumitdb if Graphtool behavior is required by the graph surface claim.

Out of scope for this plan package:

- real IBM i credentials or live host access;
- broad donor repo dumps without curation;
- readiness claims that are not backed by completed leumitdb implementation evidence and verification output.

## Package files

| File | Purpose |
|---|---|
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/00-current-state-and-gap-map]] | Current state and blockers that prove the repo is not implementation-ready. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/01-orchestration-model]] | Meta-Orchestrator, Orchestrator-Contractor, and subagent operating model. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/02-wave-plan-and-parallelization]] | Parallel waves, dependencies, file ownership, and sequencing. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/03-spec-system-validator-upgrade]] | Spec-system/tooling work to enforce the new readiness standard. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/04-contract-codegen-dossier]] | Contract/codegen work to replace `.gitkeep` with real generated artifacts and docs. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/05-editor-surfaces-ui-state-dossier]] | UI-control and state-management dossier work for editor surfaces. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/06-codemirror-graphtool-reactflow-dossier]] | CodeMirror 6, Graphtool, and React Flow offline implementation dossiers. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/07-ibmi-calcite-avatica-dossier]] | IBM i, Calcite, Avatica domain/runtime background dossier work. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/08-acceptance-and-verification]] | Final acceptance criteria and verification commands for the plan package. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/09-leumitdb-implementation-repo-review]] | Review of `/Users/anahum/git/leumitdb` as actual implementation target, including current gaps and safety gates. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/10-parallel-spec-impl-execution]] | Two-repo parallel execution model and synchronization contract. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/11-playwright-e2e-scope]] | Playwright/browser E2E scope now required for leumitdb implementation verification. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/12-cold-execution-packets-production]] | Production requirements for complete offline cold execution packets and mirror locations. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/13-graphtool-import-plan]] | Graphtool donor import/adaptation decision and implementation-repo target plan. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/14-meta-orchestrator-execution-charter]] | Unattended execution, preempt/recovery, skill routing, git policy, and reference paths. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/15-progress-telemetry-verification-system]] | Progress, telemetry, wave rollups, and packet dashboard rules. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/16-failed-implementation-audit]] | Failure audit proving the prior product-readiness claim invalid. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/17-product-readiness-recovery-gates]] | Recovery gates and wave-04 packet order required before product readiness can be restored. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/18-zero-trust-execution-system]] | Zero-trust packet/review/manifest/diff gates required before second implementation launch. |
| [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/19-zero-trust-council-report]] | Persisted council report for the zero-trust conversion and failure-response consensus. |

## Global acceptance criteria

- AC-PLAN-01: Every future status report can distinguish `scaffold-only`, `contract-only`, `runtime-spike`, `implementation-ready`, `implemented`, and `verified` using local evidence.
- AC-PLAN-02: No execution packet can be marked `packetState: ready` unless it includes the implementation file manifest, dependency impact analysis, UI/control spec, state spec, code templates, technical background dossier, fixtures, commands, and acceptance checks required by [[ApplicationShell/spec-system#Implementation-ready gate]].
- AC-PLAN-03: Editor-surface readiness status is corrected to `scaffold-only` or `blocked` until generated contracts, real dependencies, runtime hosts, and tests exist.
- AC-PLAN-04: Required local dossiers exist for CodeMirror 6, Graphtool/React Flow, frontend state management, contract/codegen, and IBM i/Calcite/Avatica background; they contain concrete local prose, examples, and templates rather than link-only references.
- AC-PLAN-05: Verification includes Python validators, contract artifact checks, resource checks, leumitdb package/typecheck/test/build commands, backend Maven tests, Playwright E2E checks, and grep-based scaffold/link/stub guards.
- AC-PLAN-06: `/Users/anahum/git/leumitdb` is reviewed, packetized, and used as the parallel implementation/test target.
- AC-PLAN-07: Cold execution packets are produced with exact implementation file manifests, dependency order, dependency impact analysis, UI controls, technical background, local templates, and verification commands.
- AC-PLAN-08: If Graphtool behavior is required, Graphtool code is imported or adapted into `/Users/anahum/git/leumitdb` with provenance and tests.
- AC-PLAN-09: Active implementation packets pass the zero-trust preflight gate with explicit FM-* manifests, AC-* acceptance criteria, `manifest.lock`, and persisted `code-review.md` reports.
- AC-PLAN-10: Any readiness claim can be traced to packet AC, file manifest, implementation diff, code-review report, verification artifact, and telemetry incident disposition.

## Implementation instruction for the next pass

When the user writes **"implement"**:

1. Read this README and [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/01-orchestration-model]].
2. Start the Meta-Orchestrator locally in the main thread.
3. Assign each wave from [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/02-wave-plan-and-parallelization]] to Orchestrator-Contractor agents or local work if subagents are unavailable.
4. Require every contractor to edit only its owned files and produce a handoff note with changed files, acceptance evidence, and remaining blockers.
5. Run Playwright/browser E2E in `/Users/anahum/git/leumitdb` when the relevant implementation and deterministic fixtures are present.

## Council review verdict — 2026-05-20

The council verdict on the original package is **DENY AS-IS**.

Reason: the original package was directionally correct but too thin to guarantee that an implementation pass would bring the repo to the specified shape. It lacked task-level checkboxes, a full OC-GAP lane, packet-template/example ownership, security gates, non-approval conditions, and a hard distinction between readiness governance/dossiers and actual product/runtime implementation readiness.

This package is now extended with council-required checklists. It still must be implemented and verified before any final readiness claim is made. The 2026-05-20 extension adds `/Users/anahum/git/leumitdb`, Playwright, Graphtool import/adaptation, and cold packet production as required scope.

## Claim scope

This package aims to make the spec repo and leumitdb implementation repo ready for offline cold implementation and verification. It requires actual leumitdb implementation evidence for any product-slice readiness claim.

Allowed final claims depend on evidence:

- [ ] “Readiness governance implemented” only if validators/spec vocabulary are complete and verified.
- [ ] “Offline dossiers implemented” only if all required dossier files exist and pass grep/resource checks.
- [ ] “Codegen implementation-ready” only if real generated outputs and stale-output checks exist.
- [ ] “Frontend editor surfaces implementation-ready” only if generated contracts, dependencies, runtime hosts, state behavior, and tests exist.
- [ ] “Backend runtime implementation-ready” only if IBM i/Calcite/Avatica dossiers plus concrete leumitdb implementation manifests, code, and tests exist.
- [ ] “Graph surface implementation-ready” only if React Flow/Graphtool decision is implemented in leumitdb and unit + Playwright evidence exists.
- [ ] “Cold execution packets complete” only if packet families exist in the vault and are mirrored or regenerated in `/Users/anahum/git/leumitdb/ai-docs/implementation-strategy/**`.

## Package Definition of Done Checklist

The package may be called implemented only when every applicable item below is checked.

### Governance/readiness gate

- [x] `ApplicationShell/tools/validate-zero-trust-packets.py` exists and validates active packet structure.
- [x] `ApplicationShell/tools/validate-manifest-diff.py` exists and compares implementation diffs to packet manifests.
- [x] Active wave-04 packets have exact FM-* file manifests, pre-set AC-* acceptance criteria, `manifest.lock`, and `code-review.md`.
- [x] `ApplicationShell/tools/readiness-report.py --strict-zero-trust` fails on active zero-trust packet issues.

- [ ] `ApplicationShell/spec-system.md` defines `implementation-ready`, `scaffold-only`, `contract-only`, `runtime-spike`, `implemented`, and `verified`.
- [ ] `ApplicationShell/tools/readiness-report.py` mechanically rejects ready packets missing required implementation-ready sections.
- [ ] Unit tests prove ready packets fail when required sections are missing.
- [ ] [[ApplicationShell/plans/execution-packet-projection-model-2026-05-19]] uses the same readiness vocabulary as [[ApplicationShell/spec-system.md]].
- [ ] No prose claims `packet-ready`, `cold-ready`, or `ready` means scaffold-ready.

### Current status correction

- [ ] Editor-surface slices are not labeled implementation-ready unless generated contracts, runtime dependencies, host implementation, and tests exist.
- [ ] Code surface is explicitly labeled `scaffold-only` or `blocked`.
- [ ] Graph surface is explicitly labeled `scaffold-only` or `blocked`.
- [ ] Generated frontend contracts are explicitly labeled `blocked` until real generated files and stale-output checks exist.
- [ ] Backend IBM i/Calcite/Avatica areas are labeled according to local evidence, not future intent.

### Local dossiers

- [ ] Contract/codegen dossier exists and includes generated artifact inventory.
- [ ] Editor UI/state dossier exists and includes control-level checklist, state ownership, selectors, and examples.
- [ ] CodeMirror dossier exists and includes complete import/lifecycle/templates/failure behavior.
- [ ] React Flow/Graphtool dossier exists and includes complete import/lifecycle/templates/failure behavior.
- [ ] IBM i dossier exists and includes concrete metadata query templates, type caveats, authority behavior, and dependency impact.
- [ ] Calcite dossier exists and includes Java templates, type mapping, failure behavior, and dependency impact.
- [ ] Avatica dossier exists and includes lifecycle, health, diagnostics, and boundary behavior.

### Codegen outcome

Choose exactly one outcome:

- [ ] Mode A: Real generated TypeScript contract files are created under `ApplicationShell/frontend/src/generated/contracts/**`, and `codegen:check` detects missing/stale output.
- [ ] Mode B: Codegen remains blocked, and every affected slice is explicitly marked `blocked`, not implementation-ready.

### Verification

- [ ] Required Python tests pass.
- [ ] Required contract validators pass.
- [ ] Required resource validators pass.
- [ ] Grep guards find no `TBD`, `TODO`, `later`, `appropriate`, `see docs`, or `link-only` in new dossiers.
- [ ] Playwright/browser E2E files, scripts, and dependencies are present in leumitdb when relevant surfaces are implemented, and all required E2E checks pass.
- [ ] Final handoff lists changed files, commands run, skipped commands with reason, remaining blockers, and next allowed implementation packets.

## Implementation checklist

- [ ] Confirm this package is a plan package, not proof that the repo is already implementation-ready.
- [ ] Run the baseline readiness report and record current blockers.
- [ ] Record current branch/worktree status before editing.
- [ ] Complete Wave 1 before any Wave 2 lane claims implementation-ready support.
- [ ] Complete each lane checklist in its plan file.
- [ ] Update status/readiness labels only with local evidence.
- [ ] Record every changed file in a lane handoff.
- [ ] Run final verification from [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/08-acceptance-and-verification]].
- [ ] Produce the final handoff.
- [ ] Explicitly list what is still scaffold-only, contract-only, blocked, or not implementation-ready.
- [ ] Update `/Users/anahum/git/leumitdb/ai-docs/appshell-implementation-status.md` with final evidence.
- [ ] Produce or update complete cold execution packets in both required packet locations.
- [ ] Confirm Graphtool import/adaptation outcome and evidence.

## Required final confirmation standard

Implementing this plan may be reported as achieving the user's goals only when every required checkbox across this package is complete and every verification command has passing recorded output or a named non-applicable condition that is itself allowed by the relevant plan file. Under that standard, the final confirmation is:

- [ ] The repo pair is ready for parallel spec completion and implementation/testing in `/Users/anahum/git/leumitdb`.
- [ ] Cold execution packets are complete for offline implementation, excluding no required local context.
- [ ] Playwright is included for browser-visible implementation verification.
- [ ] Graphtool code has been imported/adapted into leumitdb when required by the graph implementation claim.
- [ ] No scaffold, toy mock, contract-only, or link-only artifact is counted as implementation-ready.
