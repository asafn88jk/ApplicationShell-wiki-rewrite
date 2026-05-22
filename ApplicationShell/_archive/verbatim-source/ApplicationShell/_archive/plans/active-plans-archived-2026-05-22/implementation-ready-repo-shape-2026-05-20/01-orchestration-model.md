---
id: appshell-implementation-ready-orchestration-model-2026-05-20
status: draft
kind: plan
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/README.md
testingDeps: []
---

# Orchestration Model

## Roles

### Meta-Orchestrator

The main implementation lead for the next pass. Responsibilities:

- read the entire plan package before assigning work;
- maintain the global wave board;
- enforce file ownership and no-overwrite safety;
- ensure Playwright/browser E2E work is introduced only in `/Users/anahum/git/leumitdb` under the required deterministic test scope;
- assign lanes to Orchestrator-Contractor agents;
- integrate contractor outputs;
- run final verification from [[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/08-acceptance-and-verification]].

The Meta-Orchestrator may edit integration/index files only after checking contractor handoffs.

### Orchestrator-Contractor

A lane lead responsible for one plan file. Responsibilities:

- read its assigned lane file and all declared dependencies;
- spawn or simulate subagents for research, authoring, and verification;
- produce actual Markdown/tooling changes, not recommendations only;
- keep all content local and offline-consumable;
- write a lane handoff section or file with changed paths, checks run, and blockers.

### Subagent types per contractor

| Subagent | Purpose | Output |
|---|---|---|
| Inventory subagent | Inspect existing files/resources/contracts/tools for the lane. | Exact current-state notes and file list. |
| Dossier author subagent | Write complete local prose, tables, examples, and templates. | Markdown resources/spec sections. |
| Validator subagent | Add or update scripts/checks where lane requires enforcement. | Tool changes and test cases. |
| Quality subagent | Review for links, stubs, TODO/TBD, placeholders, missing acceptance criteria. | Findings and fixes before handoff. |
| Implementation repo subagent | Inspect or edit `/Users/anahum/git/leumitdb` for the lane's exact runtime target. | Changed implementation files, tests, and command evidence. |
| Playwright subagent | Add or verify browser smoke tests for browser-visible slices. | Playwright config/tests/selectors/evidence. |

Subagents may be real spawned agents when available. If the next pass does not use subagents, the Orchestrator-Contractor must still produce the four outputs itself.

## Communication contract

Every Orchestrator-Contractor handoff must include:

```md
## Lane handoff

- Lane:
- Changed files:
- Files intentionally not touched:
- Acceptance criteria satisfied:
- Commands run:
- Remaining blockers:
- Follow-up slices:
```

## File ownership rules

- A contractor owns only files listed in its lane file.
- If a contractor discovers it must edit an unowned file, it stops and asks the Meta-Orchestrator to reassign ownership or create an integration task.
- Integration files such as [[ApplicationShell/implementation-detail-map.md]] are Meta-Orchestrator-owned unless a lane explicitly owns a narrow section.
- Generated files are edited only by the codegen lane or by running the named generator.

## Required orchestration acceptance criteria

- AC-ORCH-01: Every lane has one named Orchestrator-Contractor owner and at least three subagent workstreams: inventory, authoring, verification/quality.
- AC-ORCH-02: Every lane declares exact owned files and forbidden files.
- AC-ORCH-03: Every lane declares acceptance criteria and verification commands.
- AC-ORCH-04: The Meta-Orchestrator can execute waves without parallel write conflicts.

## Agent execution-risk checklist

Before a contractor edits files:

- [ ] Contractor states lane name.
- [ ] Contractor states owned files.
- [ ] Contractor states forbidden files.
- [ ] Contractor states planned edits.
- [ ] Contractor checks whether another lane may write the same file.
- [ ] Contractor records dependencies read.
- [ ] Contractor records commands expected to run.
- [ ] Contractor confirms whether Playwright/browser E2E is required for this lane and, if required, the exact leumitdb target files.

Before handoff:

- [ ] Contractor lists changed files.
- [ ] Contractor lists files intentionally not touched.
- [ ] Contractor lists acceptance criteria satisfied.
- [ ] Contractor lists commands run with pass/fail result.
- [ ] Contractor lists skipped commands with reason and impact.
- [ ] Contractor lists remaining blockers.
- [ ] Contractor lists follow-up slices.
- [ ] Contractor confirms required Playwright/browser E2E was added or verified for browser-visible implementation work.
- [ ] Contractor confirms no raw link-only implementation instruction remains.
- [ ] Contractor confirms no generated files were hand-edited outside codegen rules.
- [ ] Contractor confirms no forbidden files were touched.

## Meta-Orchestrator integration checklist

- [ ] Read every lane handoff before integration edits.
- [ ] Verify every lane stayed within file ownership or received explicit reassignment.
- [ ] Reconcile codegen Mode A/Mode B before final claim wording.
- [ ] Reconcile status labels after OC-GAP and before final verification.
- [ ] Ensure every skipped command has a reason and impact.
- [ ] Ensure no final claim exceeds evidence.
- [ ] Reconcile `/Users/anahum/git/appshell` and `/Users/anahum/git/leumitdb` status in one final truth table.
- [ ] Verify Graphtool import/adaptation outcome before graph readiness claim.
- [ ] Verify Playwright evidence before browser-visible surface readiness claim.
