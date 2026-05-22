---
id: appshell-zero-trust-standard-multi-agent-plan-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
created: 2026-05-20 15:03 IDT
readiness: product-blocked
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/implementation-detail-map.md
  - ApplicationShell/LeumitDB/implementation-packets/packet-index.md
  - ApplicationShell/LeumitDB/implementation-packets/readiness-dashboard.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/18-zero-trust-execution-system.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/19-zero-trust-council-report.md
  - ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20.md
  - ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix.md
  - ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/packet-index.md
testingDeps:
  - ApplicationShell/tools/readiness-report.py
  - ApplicationShell/tools/validate-zero-trust-packets.py
  - ApplicationShell/tools/validate-manifest-diff.py
  - ApplicationShell/tools/validate-product-readiness.py
  - ApplicationShell/tools/validate-contract-artifacts.py
  - ApplicationShell/tools/validate-contract-packs.py
  - ApplicationShell/tools/validate-resource-standard.py
---

# ApplicationShell Zero-Trust Standard Multi-Agent Plan

This is the controlling plan to bring `ApplicationShell` up to the standard demanded after the failed LeumitDB implementation pass: no scaffold masquerading as readiness, no toy mocks counted as product, no contract-only claims, no link-only background, and no unreviewed implementation packet.

The plan is deliberately checklist-driven. A checkbox is not complete until the responsible agent has persisted evidence in the named file and the verifier has rerun the named checks.


## Binding standard update — 2026-05-20 17:14 IDT

The mandatory implementation-ready spec checklist is now binding in [[ApplicationShell/spec-system#Mandatory implementation-ready spec checklist]]. No spec, packet, contract pack, status report, dashboard, or handoff may declare a slice `implementation-ready` unless it satisfies IR-SPEC-01 through IR-SPEC-15 or explicitly marks an item `N/A` with a reason.

This plan now starts with an all-spec reconciliation pass. The first persisted reconciliation artifact is [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20]], produced with subagent scans across SemanticShell, LeumitDB product/frontend/architecture, LeumitDB backend/contracts/quality, and implementation packets/plans.

## Non-negotiable completion standard

ApplicationShell can be called up to standard only when all of the following are checked:

- [ ] Every ApplicationShell readiness claim is mechanically mapped to one of: `scaffold-only`, `contract-only`, `runtime-spike`, `implementation-ready`, `implemented`, `verified`, or `product-blocked`.
- [ ] Every active or historical implementation packet is either upgraded to zero-trust structure or explicitly quarantined outside executable packet paths.
- [ ] Every executable packet has an exact file manifest, dependency impact analysis, concrete UI or explicit non-UI section, state/API section, offline technical background, preset acceptance criteria, verification commands, telemetry log, manifest lock, and code-review report.
- [ ] Every implementation-ready claim has a manifest-diff review tying changed files to packet FM-* rows and AC-* criteria.
- [ ] ApplicationShell validators fail when a packet or claim is thin, link-only, placeholder-only, missing code review, missing manifest lock, missing acceptance criteria, or claiming readiness without implementation evidence.
- [ ] LeumitDB product blockers are represented as active recovery packets and cannot be hidden by green slice tests.
- [ ] The final report includes commands run, command outputs or artifact paths, remaining blockers, and an explicit statement of what is not ready.

## Current baseline to treat as failed until disproven

Captured on 2026-05-20 from local validators:

- [ ] `validate-product-readiness.py --implementation-root /Users/anahum/git/leumitdb` reports 8 product blockers.
- [ ] `validate-resource-standard.py` reports hundreds of issues because packet files are being judged by resource-note rules and because historical notes contain raw external paths and forbidden terms.
- [ ] `validate-zero-trust-packets.py --phase preflight` passes only for active recovery packets, not for every historical packet.
- [ ] `readiness-report.py` reports a broken wikilink in `ApplicationShell/LeumitDB/implementation-packets/templates/packet-template.md`.
- [ ] The old implementation-ready package is explicitly invalidated and must not be used as proof.

## Agent roster and responsibilities

| Agent | Responsibility | Owned files | Must not do | Skills/context |
|---|---|---|---|---|
| Meta-Orchestrator | Drives the full plan to completion, assigns agents, replaces blocked agents, keeps dashboard current, rejects fake progress. | This plan, final handoff, wave status files. | Must not approve its own work without verifier evidence. | `fbk-implement`, `deep-agents-orchestration`, `fbk-code-review`. |
| Standard Guardian | Hardens readiness vocabulary and validators. | `ApplicationShell/spec-system.md`, `ApplicationShell/tools/readiness-report.py`, associated tests. | Must not weaken readiness labels to make reports green. | `fbk-spec`, `requirements-analysis`. |
| Packet Gatekeeper | Upgrades/quarantines packets and templates. | `ApplicationShell/LeumitDB/implementation-packets/**`. | Must not leave executable packets missing manifest/review files. | `fbk-breakdown`, `fbk-code-review`. |
| Manifest Auditor | Enforces exact FM-* manifests and manifest-diff validation. | `ApplicationShell/tools/validate-manifest-diff.py`, packet `manifest.lock` files. | Must not accept broad glob-only manifests for executable packets. | `fbk-code-review`, `test-driven-development`. |
| Product Readiness Sentinel | Keeps LeumitDB product blockers visible and packetized. | `ApplicationShell/tools/validate-product-readiness.py`, recovery packet verification docs. | Must not mark product-ready while `/Users/anahum/git/leumitdb` still boots a blocked or fake root. | `fbk-code-review`, `frontend-design`, `playwright-visual-testing`. |
| Dossier Curator | Converts external/library/domain background into offline local implementation material. | SemanticShell and LeumitDB dossier/resource notes, implementation detail map. | Must not add link lists as a substitute for local prose/examples/templates. | `db2-sql-expert`, `ibmi-admin-expert`, `architecture-patterns`, `react:components`. |
| Contract/Codegen Contractor | Makes codegen claims exact and verifiable. | `ApplicationShell/codegen/**`, contract packs, generated-artifact docs. | Must not count `.gitkeep` or placeholders as generated outputs. | `test-driven-development`, `vitest`. |
| Verification Captain | Runs all gates, records output, opens incidents for failures. | verification notes, telemetry files, final handoff. | Must not mark skipped commands as passed. | `fbk-code-review`, `fbk-improve`. |

## Git and execution policy

- [ ] Meta-Orchestrator records pre-run `git status --short` for ApplicationShell and LeumitDB.
- [ ] Each agent works on a named temporary branch or an isolated worktree when code changes are involved.
- [ ] Each agent makes meaningful commits only after its local tests pass and its handoff file is updated.
- [ ] Meta-Orchestrator merges only after Verification Captain reruns the relevant gates.
- [ ] Failed or rejected work is not silently overwritten; it is logged as telemetry with root cause, preventability, and corrective action.
- [ ] `.obsidian/**` changes are excluded unless the user explicitly requests vault configuration edits.

## Required file manifest for this ApplicationShell upgrade

These files are in scope for the standard upgrade. The assigned agent must either modify them or explicitly mark them as reviewed/no-change in the final handoff.

| FM ID | Path | Expected action | Owner | Coupled verification |
|---|---|---|---|---|
| FM-STD-001 | `ApplicationShell/spec-system.md` | tighten readiness and packet requirements | Standard Guardian | readiness-report tests |
| FM-STD-002 | `ApplicationShell/tools/readiness-report.py` | enforce zero-trust, broken link, product readiness summary | Standard Guardian | `python3 ApplicationShell/tools/test_readiness_report.py` |
| FM-STD-003 | `ApplicationShell/tools/validate-zero-trust-packets.py` | validate all executable packets and verified phase | Packet Gatekeeper | `--strict-all --phase preflight`, `--strict-all --phase verified` |
| FM-STD-004 | `ApplicationShell/tools/validate-manifest-diff.py` | enforce FM-* to changed file mapping | Manifest Auditor | manifest-diff unit tests and live packet diff check |
| FM-STD-005 | `ApplicationShell/tools/validate-resource-standard.py` | separate resource-note validation from packet validation without weakening resource checks | Dossier Curator | `python3 ApplicationShell/tools/validate-resource-standard.py` |
| FM-STD-006 | `ApplicationShell/tools/validate-product-readiness.py` | keep LeumitDB blockers explicit and non-bypassable | Product Readiness Sentinel | product-readiness command against LeumitDB |
| FM-STD-007 | `ApplicationShell/implementation-detail-map.md` | replace optimistic labels with evidence labels | Dossier Curator | readiness report and manual review |
| FM-STD-008 | `ApplicationShell/LeumitDB/implementation-packets/templates/packet-template.md` | fix wikilink and align with zero-trust template | Packet Gatekeeper | readiness-report broken wikilinks = 0 |
| FM-STD-009 | `ApplicationShell/LeumitDB/implementation-packets/templates/zero-trust-packet-template.md` | complete offline template | Packet Gatekeeper | zero-trust validator fixture |
| FM-STD-010 | `ApplicationShell/LeumitDB/implementation-packets/templates/code-review-report-template.md` | code review template with RCA/telemetry | Verification Captain | code-review gate inspection |
| FM-STD-011 | `ApplicationShell/LeumitDB/implementation-packets/packet-index.md` | classify executable vs quarantined packets | Packet Gatekeeper | zero-trust strict-all |
| FM-STD-012 | `ApplicationShell/LeumitDB/implementation-packets/readiness-dashboard.md` | dashboard reflects product-blocked truth | Meta-Orchestrator | readiness-report and manual review |
| FM-STD-013 | `ApplicationShell/LeumitDB/implementation-packets/orchestration-runbook.md` | make unattended execution and replacement policy explicit | Meta-Orchestrator | checklist review |
| FM-STD-014 | `ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-001-worktree-baseline/*` | upgrade or quarantine | Packet Gatekeeper | zero-trust strict-all |
| FM-STD-015 | `ApplicationShell/LeumitDB/implementation-packets/wave-00-foundation/w00-002-dependency-alignment/*` | upgrade or quarantine | Packet Gatekeeper | zero-trust strict-all |
| FM-STD-016 | `ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-001-codemirror-code-surface/*` | upgrade or quarantine | Packet Gatekeeper + Dossier Curator | zero-trust strict-all, dossier review |
| FM-STD-017 | `ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-002-reactflow-graphtool-graph-surface/*` | upgrade or quarantine | Packet Gatekeeper + Dossier Curator | zero-trust strict-all, graph dossier review |
| FM-STD-018 | `ApplicationShell/LeumitDB/implementation-packets/wave-01-editor-surfaces/w01-003-ui-selector-contract/*` | upgrade or quarantine | Packet Gatekeeper | zero-trust strict-all |
| FM-STD-019 | `ApplicationShell/LeumitDB/implementation-packets/wave-02-runtime/w02-001-ibmi-calcite-avatica-runtime/*` | upgrade or quarantine | Runtime/Dossier Curator | zero-trust strict-all, runtime dossier review |
| FM-STD-020 | `ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-001-playwright-smoke/*` | replace smoke claims with product journey gates or quarantine | Product Readiness Sentinel | product readiness and e2e plan review |
| FM-STD-021 | `ApplicationShell/LeumitDB/implementation-packets/wave-03-e2e-packaging/w03-002-final-verification/*` | upgrade to final evidence gate | Verification Captain | final verification runbook |
| FM-STD-022 | `ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/**` | keep active, verify reviewed, add missing final evidence | Product Readiness Sentinel | zero-trust preflight and product readiness |
| FM-STD-023 | `ApplicationShell/plans/appshell-zero-trust-standard-multi-agent-plan-2026-05-20.md` | maintain current checklist state | Meta-Orchestrator | manual review |
| FM-STD-024 | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20.md` | maintain all-spec reconciliation inventory and remediation lanes | Meta-Orchestrator | manual review + subagent summaries |
| FM-STD-025 | `ApplicationShell/spec-system.md` | binding IR-SPEC-01..15 checklist must remain normative | Standard Guardian | readiness-report negative fixtures |


## Wave -1 — All-spec reconciliation gate

Responsible agents: Meta-Orchestrator, Standard Guardian, Dossier Curator, Packet Gatekeeper, Product Readiness Sentinel, Verification Captain.

This wave is mandatory before Wave 0. It reconciles every spec against the binding IR-SPEC checklist before more implementation packets are trusted.

- [x] Launch subagents for SemanticShell specs, LeumitDB product/frontend/architecture specs, LeumitDB backend/contracts/quality specs, and packets/plans.
- [x] Persist the binding checklist in [[ApplicationShell/spec-system#Mandatory implementation-ready spec checklist]].
- [x] Persist the first all-spec reconciliation report in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20]].
- [x] Convert the reconciliation report's 270 candidate spec rows into lane-owned remediation packets under [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/packet-index]].
- [ ] Add mechanical validator coverage for IR-SPEC-01 through IR-SPEC-15.
- [ ] For every candidate spec, mark one disposition: `upgrade`, `successor-carries-details`, `downgrade`, `quarantine/historical`, or `not-an-implementation-spec`.
- [ ] Block all implementation-ready claims until the candidate's disposition is complete and evidenced.
- [ ] Update dashboards so product-blocked and implementation-ready states cannot be confused.

Acceptance criteria:

- [ ] AC-W-1-001: Every candidate spec in the reconciliation report has an owner lane.
- [ ] AC-W-1-002: Every UI candidate has IR-SPEC-02/03/04/07 disposition.
- [ ] AC-W-1-003: Every backend candidate has IR-SPEC-04/05/06/08/09/12 disposition.
- [ ] AC-W-1-004: Every validation candidate states SHACL applies or N/A.
- [ ] AC-W-1-005: Every packet candidate is upgraded or quarantined before it can be used as evidence.
- [ ] AC-W-1-006: Validator work items exist for mechanical enforcement of the binding checklist.

## Wave 0 — Baseline, containment, and no-false-claims gate

Responsible agents: Meta-Orchestrator, Verification Captain, Product Readiness Sentinel.

- [ ] Record ApplicationShell worktree status and branch in the final handoff.
- [ ] Record LeumitDB worktree status, branch, and latest commit in the final handoff.
- [ ] Run `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root /Users/anahum/git/leumitdb` and paste the blocker list into `ApplicationShell/LeumitDB/implementation-packets/readiness-dashboard.md`.
- [ ] Run `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root /Users/anahum/git/leumitdb --format json --limit 20` and record the report path/output summary.
- [ ] Add a top-level note to the dashboard that ApplicationShell remains `product-blocked` until the product-readiness validator returns zero issues.
- [ ] Confirm no active packet claims product readiness based only on component tests, selector smoke, fixture UI, or contract existence.

Acceptance criteria:

- [ ] AC-W0-001: Product blockers are visible in dashboard and not only in terminal output.
- [ ] AC-W0-002: The plan cannot proceed to packet upgrades until old readiness claims are marked invalidated or blocked.
- [ ] AC-W0-003: Any agent starting work can identify which packets are executable, blocked, or quarantined.

## Wave 1 — Readiness vocabulary and validators

Responsible agents: Standard Guardian, Manifest Auditor, Verification Captain.

- [ ] Update `ApplicationShell/spec-system.md` so the readiness labels are normative and include failure examples.
- [ ] Add a mandatory `Implementation-ready evidence chain` section requiring packet AC, FM row, code diff, code review, verification output, and telemetry disposition.
- [ ] Extend `readiness-report.py` to report: broken wikilinks, active zero-trust issues, historical packet issues, product blockers, resource-standard failures, and contract-artifact summary in one concise status block.
- [ ] Add or update tests proving `readiness-report.py` fails on missing AC, missing FM rows, missing `code-review.md`, missing `manifest.lock`, and broken wikilinks.
- [ ] Extend `validate-zero-trust-packets.py --strict-all` so historical executable packets cannot bypass the zero-trust standard.
- [ ] Add verified-phase checks: a packet cannot be verified unless `verification.md`, `code-review.md`, `telemetry.md`, and `handoff.md` contain completed evidence.
- [ ] Extend `validate-manifest-diff.py` so broad claims cannot cover unlisted changed files.
- [ ] Calibrate `validate-resource-standard.py` so resource notes remain strict while implementation packets are validated by packet validators, not resource-note rules.

Acceptance criteria:

- [ ] AC-W1-001: `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` fails before packet remediation and passes after Wave 2.
- [ ] AC-W1-002: `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase verified --strict-all` fails until all verification evidence is complete.
- [ ] AC-W1-003: `python3 ApplicationShell/tools/validate-resource-standard.py` passes for resource-note scope without ignoring resource violations.
- [ ] AC-W1-004: `python3 ApplicationShell/tools/test_readiness_report.py` passes and includes negative fixtures.

## Wave 2 — Packet upgrade or quarantine

Responsible agents: Packet Gatekeeper, Manifest Auditor, Product Readiness Sentinel.

For every packet directory listed in FM-STD-014 through FM-STD-022:

- [ ] Decide `upgrade` or `quarantine`; record decision in `packet-index.md`.
- [ ] If upgraded, add `zeroTrust: enforced` and required frontmatter.
- [ ] If upgraded, ensure `packet.md` includes preset AC-* checkboxes before implementation begins.
- [ ] If upgraded, ensure `packet.md` includes FM-* rows with exact file paths, action, owner, coupled files/tests, verification, and code-review requirement.
- [ ] If upgraded, ensure `packet.md` includes dependency impact matrix with explicit “if this changes, this changes too” rows.
- [ ] If upgraded, include concrete UI control spec or an explicit non-UI applicability section.
- [ ] If upgraded, include state management/API contract details or an explicit non-state applicability section.
- [ ] If upgraded, include offline technical background and code templates sufficient for cold execution.
- [ ] If upgraded, create or update `manifest.lock`.
- [ ] If upgraded, create or update `code-review.md` with pre-set review criteria.
- [ ] If upgraded, create or update `progress.md`, `telemetry.md`, `verification.md`, and `handoff.md`.
- [ ] If quarantined, move or mark it so validators and humans cannot treat it as executable.

Acceptance criteria:

- [ ] AC-W2-001: No executable packet lacks AC-* criteria.
- [ ] AC-W2-002: No executable packet lacks FM-* file manifest rows.
- [ ] AC-W2-003: No executable packet lacks manifest lock or code-review file.
- [ ] AC-W2-004: Historical packets either pass zero-trust strict-all or are quarantined with reason.
- [ ] AC-W2-005: `packet-index.md` and `readiness-dashboard.md` agree on packet state.

## Wave 3 — Offline dossiers and implementation detail correction

Responsible agents: Dossier Curator, Contract/Codegen Contractor, Standard Guardian.

- [ ] Update `ApplicationShell/implementation-detail-map.md` so every listed thread has a current evidence label, not optimistic prose.
- [ ] CodeMirror 6 dossier includes imports, lifecycle, extension compartments, change propagation, diagnostics, formatting, failure states, and exact TypeScript template snippets.
- [ ] React Flow/Graphtool dossier includes graph state model, node/edge mapping, layout/selection behavior, command translation, import/adaptation decision, and exact component templates.
- [ ] Frontend state-management dossier includes query/cache ownership, session bootstrap, protected-route behavior, activity registry state, editor draft state, error state, and mutation invalidation rules.
- [ ] IBM i dossier includes metadata query templates, data type mapping caveats, naming/library-list behavior, credential handling boundary, connection failure behavior, and test fixture strategy.
- [ ] Calcite dossier includes schema factory templates, type mapping, table exposure, Avatica server lifecycle, SQL validation, diagnostics, and failure recovery behavior.
- [ ] Contract/codegen dossier lists generated artifacts, source contracts, generator command, stale-output detection, and exact consumer import paths.
- [ ] All dossiers contain local prose, examples, and templates; links may be citations only, never the implementation material.

Acceptance criteria:

- [ ] AC-W3-001: Dossiers are usable offline for cold implementation without opening external docs.
- [ ] AC-W3-002: No dossier says a slice is implementation-ready unless code dependencies, generated files, runtime host, tests, and review evidence exist.
- [ ] AC-W3-003: `implementation-detail-map.md` matches `readiness-dashboard.md` labels.

## Wave 4 — LeumitDB product recovery alignment

Responsible agents: Product Readiness Sentinel, Packet Gatekeeper, Verification Captain.

This wave does not hide implementation-repo failure inside ApplicationShell. It makes the relationship mechanical.

- [ ] Each of the 8 current product-readiness blockers has a packet AC and FM row in wave-04 or a successor packet.
- [ ] Login/session adapters are represented by exact frontend file paths and backend endpoint references.
- [ ] User administration mounting is represented by exact entrypoint/navigation/activity files and tests.
- [ ] Connection profile and metadata catalog journeys are represented by exact API adapters, state hooks, UI controls, and E2E tests.
- [ ] Generated contract absence is represented by a codegen packet with exact generated file paths or a blocked-state packet that forbids readiness claims.
- [ ] Product journey E2E is represented by non-smoke user journeys: login, user admin, connection profile, metadata catalog, virtual database, logout.
- [ ] Screenshot review artifact is required and named in the packet manifest.
- [ ] Backend auth consumption by frontend is a hard gate, not a recommendation.

Acceptance criteria:

- [ ] AC-W4-001: `validate-product-readiness.py` issues are each mapped to a packet and cannot be lost in prose.
- [ ] AC-W4-002: ApplicationShell status remains `product-blocked` until LeumitDB product validation returns zero issues.
- [ ] AC-W4-003: Product journey E2E is not optional for any final product readiness claim.

## Wave 5 — Code review, telemetry, and incident discipline

Responsible agents: Verification Captain, Meta-Orchestrator, Manifest Auditor.

- [ ] Every packet has `code-review.md` with scope, intent register, changed files, acceptance criteria, findings, decisions, and final verdict.
- [ ] Every packet has `telemetry.md` recording failed, rejected, incomplete, or rewritten implementation incidents.
- [ ] Each telemetry incident includes root cause, preventability, whether the plan was incomplete, whether circumstances justified the deviation, and corrective change.
- [ ] Every packet `progress.md` records checkbox completion with evidence paths, not just status words.
- [ ] Every code-review finding has disposition: fixed, accepted non-blocking, superseded, or blocking.
- [ ] Meta-Orchestrator dashboard includes incomplete/rejected agent work and replacement decisions.

Acceptance criteria:

- [ ] AC-W5-001: A reviewer can explain why the failed LeumitDB-style fake root cannot recur under the new gates.
- [ ] AC-W5-002: No packet can be called complete while telemetry incidents remain blocking.
- [ ] AC-W5-003: Any accepted non-blocking incident has owner, impact, revisit trigger, and final verifier signoff.

## Wave 6 — Final verification gate

Responsible agents: Verification Captain, Meta-Orchestrator.

Run from `/Users/anahum/git/appshell` unless noted.

- [ ] `python3 ApplicationShell/tools/validate-contract-artifacts.py`
- [ ] `python3 ApplicationShell/tools/validate-contract-packs.py`
- [ ] `python3 ApplicationShell/tools/validate-resource-standard.py`
- [ ] `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all`
- [ ] `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase verified --strict-all`
- [ ] `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust-all --strict-packets --implementation-root /Users/anahum/git/leumitdb --format text --limit 40`
- [ ] `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root /Users/anahum/git/leumitdb`
- [ ] From `/Users/anahum/git/leumitdb`: `pnpm check`
- [ ] From `/Users/anahum/git/leumitdb`: `pnpm check:e2e`
- [ ] Manual review of `ApplicationShell/LeumitDB/implementation-packets/readiness-dashboard.md` against packet index and validator output.

Acceptance criteria:

- [ ] AC-W6-001: Every command either passes or, if product implementation remains intentionally blocked, the final report states `ApplicationShell standard-complete but product-blocked` and identifies the exact active packets preventing product readiness.
- [ ] AC-W6-002: If any command fails unexpectedly, no readiness upgrade is allowed.
- [ ] AC-W6-003: Final handoff names every file changed and every verification command run.

## Meta-Orchestrator launch checklist

When executing this plan:

- [ ] Read this file first.
- [ ] Read [[ApplicationShell/spec-system#Mandatory implementation-ready spec checklist]].
- [ ] Read [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20]].
- [ ] Read [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/18-zero-trust-execution-system]].
- [ ] Read [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/19-zero-trust-council-report]].
- [ ] Read [[ApplicationShell/LeumitDB/implementation-packets/readiness-dashboard]].
- [ ] Assign agents by file ownership before edits start.
- [ ] Prevent two agents from writing the same file unless one is the integrator after handoff.
- [ ] Keep working even if a subordinate agent fails: replace, narrow, or take over the task; log the incident.
- [ ] Do not request human clarification for any recoverable issue; make a best-effort decision, log it, and continue.
- [ ] Stop only for destructive actions outside the repositories or external credentials/secrets.

## Final handoff template

The final handoff must contain:

- [ ] Summary of whether ApplicationShell is standard-complete, product-blocked, or failed.
- [ ] Table of changed files grouped by FM ID.
- [ ] Packet upgrade/quarantine table.
- [ ] Dossier completion table.
- [ ] Validator command output summary.
- [ ] LeumitDB product-readiness status.
- [ ] Code-review findings and dispositions.
- [ ] Telemetry incidents with root cause and preventability.
- [ ] Remaining blockers, if any, with exact packet paths.
- [ ] Commit hashes for ApplicationShell and LeumitDB if commits were made.
