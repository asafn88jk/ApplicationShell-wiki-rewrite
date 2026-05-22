---
id: appshell-implementation-ready-spec-validator-upgrade-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/execution-packet-projection-model-2026-05-19.md
  - ApplicationShell/tools/readiness-report.py
testingDeps:
  - ApplicationShell/tools/test_readiness_report.py
---

# Lane OC-SPEC — Spec System and Validator Upgrade

## Objective

Produce mechanical enforcement for the new implementation-ready standard so a scaffold-only packet cannot be marked `ready` by prose alone.

## Contractor and subagents

- Orchestrator-Contractor: OC-SPEC.
- Inventory subagent: inspect current readiness metadata, packet parser, tests, and packet template.
- Validator subagent: update readiness-report checks and tests.
- Dossier author subagent: update spec-system prose and packet projection prose if gaps remain.
- Quality subagent: grep for contradictions between `packet-ready`, `cold-ready`, and `implementation-ready`.

## Owned files

- `ApplicationShell/spec-system.md`
- `ApplicationShell/plans/execution-packet-projection-model-2026-05-19.md`
- `ApplicationShell/tools/readiness-report.py`
- `ApplicationShell/tools/test_readiness_report.py`
- `ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/03-spec-system-validator-upgrade.md`
- New allowed file: `ApplicationShell/plans/templates/implementation-ready-packet-template.md`
- New allowed file: `ApplicationShell/plans/examples/implementation-ready-editor-surface-packet-example.md`
- New allowed file: `ApplicationShell/plans/examples/implementation-ready-packet-fixtures.md`

## Forbidden files

- `ApplicationShell/frontend/**`
- `ApplicationShell/backend/**`
- `ApplicationShell/SemanticShell/04-contracts/**` except read-only inspection
- `ApplicationShell/LeumitDB/04-contracts/**` except read-only inspection
- `.obsidian/**`

## Implementation tasks for next pass

### Task SPEC-01 — readiness-report gate for ready packets

Add checks to `ApplicationShell/tools/readiness-report.py` so any packet with normalized state `ready` fails readiness issues unless its `packet.md` includes all required headings:

- `## Implementation file manifest`
- `## Dependency impact analysis`
- `## Concrete UI specification` when frontend files are owned or frontend dependencies are listed
- `## State-management specification` when frontend files, shell state, server state, generated DTO state, CodeMirror, or React Flow are in scope
- `## Runtime/library integration templates`
- `## Technical background dossier`
- `## Acceptance checks`
- `## Commands`

Implementation detail:

- Extend `collect_packet_metadata` or add a helper that reads packet text.
- Add a `ready_packet_shape_issues(metadata_rows)` helper or extend `packet_readiness_issues`.
- For frontend-specific conditional headings, inspect packet text for `ApplicationShell/frontend/`, `CodeMirror`, `React Flow`, `@codemirror`, `@xyflow`, `semantic-shell/surfaces`, or `surface` dependency rows.
- For backend-domain conditional details, inspect packet text for `ApplicationShell/backend/`, `IBM i`, `QSYS2`, `Calcite`, `Avatica`, `JT400`.

Acceptance:

- AC-SPEC-01: A sample ready packet missing `## Implementation file manifest` produces a readiness issue.
- AC-SPEC-02: A sample ready frontend packet missing `## Concrete UI specification` produces a readiness issue.
- AC-SPEC-03: A sample planned/blocked packet may omit dossier headings without failing the ready gate.

### Task SPEC-02 — tests for ready packet enforcement

Update `ApplicationShell/tools/test_readiness_report.py` with deterministic fixtures for:

- ready packet with full headings passes;
- ready packet missing manifest fails;
- ready frontend packet missing UI/state headings fails;
- planned packet missing headings does not fail.

Acceptance:

- AC-SPEC-04: `python3 -m unittest ApplicationShell.tools.test_readiness_report` passes.

### Task SPEC-03 — prose consistency pass

Reconcile wording in [[ApplicationShell/spec-system.md]] and [[ApplicationShell/plans/execution-packet-projection-model-2026-05-19]] so:

- `packet-ready` means implementation-ready packet, not scaffold-ready;
- `cold-ready` is not used as a weaker synonym;
- status labels require evidence;
- current ready gate checklist includes file manifest, dependency impact analysis, UI/control spec, state spec, templates, and technical background dossier.

Acceptance:

- AC-SPEC-05: `rg -n "scaffold.*ready|toy mock.*ready|contract.*implementation-ready|cold-ready.*scaffold" ApplicationShell/spec-system.md ApplicationShell/plans/execution-packet-projection-model-2026-05-19` returns no misleading wording.

## Verification commands

```bash
python3 -m unittest ApplicationShell.tools.test_readiness_report
python3 ApplicationShell/tools/readiness-report.py --format json --limit 100
rg -n "Implementation-ready gate|Implementation file manifest|Dependency impact analysis|Concrete UI specification|Technical background dossier" ApplicationShell/spec-system.md ApplicationShell/plans/execution-packet-projection-model-2026-05-19
```

## Lane acceptance criteria

- AC-SPEC-LANE-01: Ready packet shape is mechanically checked.
- AC-SPEC-LANE-02: Spec prose and projection model agree.
- AC-SPEC-LANE-03: Tests prove missing implementation-ready dossier sections are rejected.

## Contractor checklist

- [ ] Inventory current packet states, readiness labels, and validator behavior.
- [ ] Add ready-packet required-heading validation.
- [ ] Add non-empty section validation for ready packets.
- [ ] Add frontend-specific UI/state heading validation.
- [ ] Add backend/domain-specific background/security heading validation.
- [ ] Add unit tests for passing and failing packet shapes.
- [ ] Update spec-system wording if implementation reveals inconsistencies.
- [ ] Update execution packet projection wording if implementation reveals inconsistencies.
- [ ] Create or update the canonical implementation-ready packet template.
- [ ] Create passing and failing ready-packet fixtures.
- [ ] Run verification commands.
- [ ] Write lane handoff.

## Validator completeness checklist

- [ ] Required sections must be present.
- [ ] Required sections must be non-empty.
- [ ] Implementation file manifest must contain at least one owned path or explicitly state `no code files`.
- [ ] Dependency impact analysis must include package/config/test/doc impacts.
- [ ] Commands section must include executable commands or explicit unavailable-environment reason.
- [ ] Frontend packets must include UI and state sections.
- [ ] Runtime packets must include lifecycle, cleanup, failure behavior, and package imports.
- [ ] Backend packets must include unavailable-environment behavior and no secrets.
- [ ] Ready packet with only headings and placeholder text must fail.
- [ ] Planned/blocked packet may omit implementation-ready headings without failing the ready gate.

### Task SPEC-04 — implementation-ready packet template

Checklist:

- [ ] Create or update the canonical execution packet template.
- [ ] Include `## Implementation file manifest`.
- [ ] Include `## Dependency impact analysis`.
- [ ] Include `## Concrete UI specification`.
- [ ] Include `## State-management specification`.
- [ ] Include `## Runtime/library integration templates`.
- [ ] Include `## Technical background dossier`.
- [ ] Include `## Fixtures` or explicit `none`.
- [ ] Include `## Acceptance checks`.
- [ ] Include `## Commands`.
- [ ] Include conditional frontend/backend/codegen guidance.
- [ ] Include checklist examples for frontend, backend, codegen, and dossier-only packets.

Acceptance:

- [ ] Template contains every section required by [[ApplicationShell/spec-system#Implementation-ready gate]].
- [ ] Template does not imply dossier-only work is feature implementation.

### Task SPEC-05 — example packet fixtures

Checklist:

- [ ] Add one passing example ready packet fixture.
- [ ] Add one failing scaffold-only ready packet fixture.
- [ ] Add one blocked/planned packet fixture that may omit implementation-ready headings.
- [ ] Add tests asserting the passing fixture passes.
- [ ] Add tests asserting the scaffold-only ready fixture fails.
- [ ] Add tests asserting blocked/planned fixture does not fail the ready gate for missing ready-only sections.

Acceptance:

- [ ] `python3 -m unittest ApplicationShell.tools.test_readiness_report` covers all three fixture shapes.
- [ ] Thin ready packets cannot pass by headings alone.

## Lane Definition of Done

- [ ] All owned files edited intentionally.
- [ ] No forbidden files touched.
- [ ] All task acceptance criteria checked off or blockers recorded.
- [ ] Ready packet shape validation is mechanically enforced.
- [ ] Passing and failing fixture tests exist.
- [ ] Spec prose and projection model agree.
- [ ] No TODO/TBD/link-only/future-work placeholder remains in new template/examples.
- [ ] Verification commands run or blocker recorded.
- [ ] Lane handoff completed with changed files, commands, blockers, and follow-up slices.
