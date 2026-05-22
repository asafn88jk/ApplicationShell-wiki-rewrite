---
id: appshell-implementation-ready-acceptance-verification-2026-05-20
status: draft
kind: quality
owner: ApplicationShell
readiness: structured
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/README.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/09-leumitdb-implementation-repo-review.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/10-parallel-spec-impl-execution.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/11-playwright-e2e-scope.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/12-cold-execution-packets-production.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/13-graphtool-import-plan.md
testingDeps:
  - ApplicationShell/tools/readiness-report.py
  - ApplicationShell/tools/validate-resource-standard.py
  - ApplicationShell/tools/validate-contract-artifacts.py
---

# Acceptance and Verification

## Objective

Define the final integration gate for the next implementation pass. Playwright/browser E2E is now in scope for `/Users/anahum/git/leumitdb`. Final approval requires both spec-repo readiness artifacts and implementation-repo executable evidence.

## Final acceptance criteria

| AC | Criterion | Evidence |
|---|---|---|
| AC-FINAL-01 | Spec-system implementation-ready gate is present and mechanically enforced for ready packets. | `readiness-report.py` tests and JSON output. |
| AC-FINAL-02 | Execution packet projection model matches the new gate. | Grep evidence and no contradictory wording. |
| AC-FINAL-03 | Current editor-surface status is corrected to scaffold/blocker labels unless leumitdb implementation evidence exists. | Updated [[ApplicationShell/implementation-detail-map.md]], package status file, and `/Users/anahum/git/leumitdb/ai-docs/appshell-implementation-status.md`. |
| AC-FINAL-04 | Contract/codegen dossier exists with generated artifact inventory, generator behavior, TS output template, import contract, and dependency impact analysis. | `ApplicationShell/codegen/implementation-ready-contract-codegen-dossier.md` plus leumitdb generated-output evidence. |
| AC-FINAL-05 | Editor surface UI/state dossier exists with concrete control catalog, state-management table, selectors, and acceptance examples. | `editor-surface-ui-state-dossier.md` and leumitdb component/test evidence. |
| AC-FINAL-06 | CodeMirror 6 dossier exists and leumitdb code surface uses CodeMirror rather than textarea-only scaffold. | Dossier plus `/Users/anahum/git/leumitdb/frontend/src/shell/editor-surfaces/**` tests. |
| AC-FINAL-07 | Graphtool/React Flow dossier exists and import/adaptation decision is implemented. | Dossier plus leumitdb graph runtime files, provenance when applicable, unit tests, and Playwright smoke. |
| AC-FINAL-08 | IBM i/Calcite/Avatica dossiers exist with concrete local SQL/Java/prose examples and dependency impact analysis. | Backend resource dossier files plus leumitdb Java tests. |
| AC-FINAL-09 | No implementation-ready packet or status claim relies on links, stubs, toy mocks, placeholders, or future donor inspection. | Grep and reviewer checklist. |
| AC-FINAL-10 | Playwright/browser E2E exists for browser-visible implementation claims in `/Users/anahum/git/leumitdb`. | Playwright config/tests/scripts and passing command output. |
| AC-FINAL-11 | Cold execution packets are complete, offline-consumable, and mirrored or regenerated into leumitdb. | Packet trees and readiness report output. |
| AC-FINAL-12 | Final handoff confirms spec repo and implementation repo in one truth table. | Handoff evidence. |

## Required final verification commands

Run from vault root:

```bash
python3 -m unittest ApplicationShell.tools.test_readiness_report
python3 ApplicationShell/tools/readiness-report.py --format json --limit 100
python3 ApplicationShell/tools/validate-resource-standard.py
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell/04-contracts/editor-surface-contract
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell/04-contracts/graph-surface-contract
rg -n "scaffold-only|contract-only|runtime-spike|implementation-ready|verified" ApplicationShell/spec-system.md ApplicationShell/implementation-detail-map.md ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20
! rg -n "TBD|TODO|see docs|appropriate|later|link-only|choose appropriate" ApplicationShell/codegen ApplicationShell/SemanticShell ApplicationShell/LeumitDB/implementation-packets ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20 2>/dev/null
```

Run for implementation repo:

```bash
git -C /Users/anahum/git/leumitdb status --short
pnpm --dir /Users/anahum/git/leumitdb check:frontend
mvn -f /Users/anahum/git/leumitdb/backend/pom.xml test -q
pnpm --dir /Users/anahum/git/leumitdb/frontend exec playwright install
pnpm --dir /Users/anahum/git/leumitdb/frontend test:e2e
```

If the implementation pass adds root `check:e2e`, also run:

```bash
pnpm --dir /Users/anahum/git/leumitdb check:e2e
```

## Reviewer checklist

Before declaring the plan implemented, the Meta-Orchestrator must answer yes to each item:

- Did every lane handoff list changed files and commands run?
- Did any lane touch files outside ownership? If yes, was ownership reassigned before edit?
- Did any dossier depend on a raw upstream link instead of local content?
- Did any dossier leave a design choice to a future implementation agent?
- Did every dependency analysis include coupled files/tests?
- Did every UI behavior-bearing control include state and test id information?
- Did CodeMirror and React Flow dossiers include lifecycle cleanup and failure behavior?
- Did IBM i/Calcite/Avatica dossiers include unavailable-environment behavior and no secrets?
- Did Playwright/browser E2E prove browser-visible implementation claims?
- Did the leumitdb worktree baseline preserve pre-existing changes?
- Did Graphtool code move into leumitdb when Graphtool behavior was claimed?
- Did cold packets include exact leumitdb file manifests and offline code templates?

## Final handoff format

```md
# Implementation-Ready Repo Shape Handoff

## Summary

## Spec repo changed files

## Implementation repo changed files

## Two-repo truth table

| Slice | Spec status | leumitdb status | Evidence | Remaining blocker |
|---|---|---|---|---|

## Acceptance criteria satisfied

## Verification commands and results

## Cold execution packets produced

## Graphtool import/adaptation decision

## Playwright evidence

## Remaining blockers

## Next allowed implementation packets

## Explicitly still not implementation-ready
```

## Acceptance traceability checklist

- [ ] Every AC-FINAL item links to changed file evidence.
- [ ] Every P0-GAP item is closed or explicitly blocked.
- [ ] Every lane handoff is present.
- [ ] Every task checklist is complete or has a named blocker.
- [ ] Every new dossier has required sections and concrete examples/templates.
- [ ] Every blocker has owner, impact, and unblock condition.
- [ ] No readiness label was upgraded without local implementation evidence where implementation is claimed.
- [ ] Codegen Mode A or Mode B is recorded and reflected in final claims.
- [ ] Cold packets pass ready-packet validation.
- [ ] Browser-visible implementation claims have Playwright evidence.

## Failure modes to test/review

- [ ] A ready packet missing manifest fails readiness report.
- [ ] A ready frontend packet missing UI/state sections fails readiness report.
- [ ] A scaffold-only implementation-ready claim is rejected or downgraded.
- [ ] Missing generated outputs fail `codegen:check` or are marked blocked.
- [ ] Dossier-only work does not imply runtime implementation exists.
- [ ] IBM i unavailable environment produces skip/diagnostic guidance, not secret-dependent failure.
- [ ] Ready packet with only headings and placeholder text fails.
- [ ] Planned/blocked packet can omit ready-only headings without false failure.
- [ ] Browser-visible packet without Playwright coverage cannot be marked ready.
- [ ] Graphtool-required graph claim fails if code remains only in donor repo.

## Status truthfulness checklist

- [ ] Final handoff distinguishes “spec readiness infrastructure improved” from “leumitdb features implemented”.
- [ ] All scaffold-only slices are still labeled scaffold-only unless implementation evidence exists.
- [ ] All blocked slices are labeled blocked with owner, impact, and unblock condition.
- [ ] No file claims implementation-ready based only on docs, links, stubs, or generated folder placeholders.
- [ ] Generated outputs are either present and checked, or explicitly blocked.
- [ ] All final claims are backed by command output or file evidence.

## Security acceptance checklist

- [ ] No real secrets, credentials, hostnames, tokens, API keys, passwords, private certificates, or IBM i connection strings are added to docs, tests, fixtures, generated files, or config.
- [ ] Playwright fixtures use deterministic local data and no real IBM i access.
- [ ] Avatica/JDBC examples avoid real credentials and use local fixture/test profile unless explicitly marked operator-supplied.
