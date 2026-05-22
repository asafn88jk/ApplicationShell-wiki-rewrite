---
id: applicationshell-resource-standard-rollout-plan
status: completed
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/spec-system.md
testingDeps: []
---

# ApplicationShell Resource Standard Rollout Plan

Goal: apply the curated resource standard across `ApplicationShell/*` without dumping donor docs or code.

Baseline commit: `e7ce6f8` (`docs(appshell): organize spec resources`).

## Operating rules

- [x] Keep this plan updated after every work session.
  - [x] Main thread owns final checkbox updates after integrating subagent output.
- [x] Use subagents by lane, not by random file batch.
  - [x] Each subagent owns only the lane paths listed below.
- [x] Preserve one-source leaf resources and local-only compilation resources.
  - [x] Leaf resource notes use exactly one `sourcePath`; compilation notes use `sourceResources` only.
- [x] Avoid duplication.
  - [x] Shared resources live in the nearest useful shared `resources/` folder and spec-local notes link them.
- [x] Keep specs readable.
  - [x] Heavy detail moves to curated resources, guides, fixtures, or implementation packets.

## Lane A — Orchestrator / integration

- [x] Commit baseline state.
  - [x] Committed current ApplicationShell work as `e7ce6f8`; `.obsidian/community-plugins.json` stayed out.
- [x] Create this rollout plan.
  - [x] Persisted tickable plan at [[ApplicationShell/plans/resource-standard-rollout]].
- [x] Run each execution wave.
  - [x] Wave 1 spawned Lane B, C, D, E, F workers and Lane G explorer with disjoint scopes.
- [x] Integrate lane outputs.
  - [x] Review diffs, fix cross-links, update checkboxes, and run validation.
- [x] Decide commit boundaries.
  - [x] Wave 1 committed in this changeset; `.obsidian/community-plugins.json` stayed out.

## Lane B — Spec system and quality gates

- [x] Normalize global resource metadata rules.
  - [x] Verify [[ApplicationShell/spec-system]] matches current backend model and works for non-backend sections.
- [x] Update quality specs.
  - [x] Ensure SemanticShell and LeumitDB `08-quality` checks cover resource metadata, links, and no-dump rules.
- [x] Define repeatable validation commands.
  - [x] Add or document checks for frontmatter, resource metadata, raw upstream refs, and broken wikilinks.
- [x] Keep examples current.
  - [x] Replace stale example paths after any directory migration.

## Lane C — SemanticShell 01-04 resources

- [x] Audit `ApplicationShell/SemanticShell/01-product` through `04-contracts`.
  - [x] List specs that need shared vs spec-local resources.
- [x] Normalize existing resources.
  - [x] Confirm all leaf resources have `resourceLevel`, `resourceType`, `curationMode`, and `resourceScope`.
- [x] Add missing compilation guides only where useful.
  - [x] Prefer one guide per implementation-heavy spec, not one per note.
- [x] Repair links and indexes.
  - [x] Update section `resources/README.md` files and consuming spec resource tables.

## Lane D — SemanticShell 05-09 resources

- [x] Audit `ApplicationShell/SemanticShell/05-frontend` through `09-decisions`.
  - [x] Identify component specs needing local resources or implementation guides.
- [x] Normalize frontend resource taxonomy.
  - [x] Classify CodeMirror, Graphtool, React Flow, shadcn, and operation dialog notes correctly.
- [x] Add spec-local resources where agent navigation needs them.
  - [x] Create `resources/README.md` and compilation notes only for heavy specs.
- [x] Verify diagram/resource links.
  - [x] Confirm Excalidraw, Mermaid, and JSON Canvas references resolve or are tracked as missing assets.

## Lane E — LeumitDB 01-04 resources

- [x] Audit `ApplicationShell/LeumitDB/01-product` through `04-contracts`.
  - [x] Identify product, flow, architecture, and contract specs that rely on backend/frontend resources.
- [x] Normalize metadata and resource links.
  - [x] Ensure resource notes use the widened taxonomy and no raw upstream paths in specs.
- [x] Add compilation guides for complex flows/contracts.
  - [x] Prioritize connection profile, metadata import/refresh, Avatica login, and validation flows.
- [x] Keep flow organization intact.
  - [x] Do not flatten flows; keep them organized by activity.

## Lane F — LeumitDB 05, 07-09 resources

- [x] Audit LeumitDB frontend/adapters/quality/decisions.
  - [x] Cover `05-frontend`, `07-adapters`, `08-quality`, and `09-decisions`.
- [x] Normalize UI donor resources.
  - [x] Classify Graphtool and JETv3 frontend notes as implementation snippets or material adaptations.
- [x] Add activity-local navigation aids.
  - [x] Ensure activity layout specs link relevant local/shared resources without repeating them.
- [x] Verify UI binding and diagram references.
  - [x] Confirm UI binding checks and diagram plans point to real files or tracked placeholders.

## Lane G — LeumitDB 06-backend enrichment

- [x] Apply long-term backend directory shape.
  - [x] Backend specs live under `ApplicationShell/LeumitDB/06-backend/<spec>/spec.md` with `resources/README.md`.
- [x] Redistribute current backend resources.
  - [x] Shared resources moved under `libraries`, `ibmi`, `source-packs`, and `jetv3` folders; spec-local guides added for key backend specs.
- [x] Complete backend enrichment gap report.
  - [x] Lane G explorer listed exact next JT400, Avatica, Spring, Jena, and fixture resources to add.
- [x] Add missing library reference leaves carried forward to [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
  - [x] JT400, Avatica, Spring, and Jena notes still wait for exact package/class usage.
- [x] Add test fixture resources carried forward to [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
  - [x] No-mock fixture notes for IBM i metadata, Calcite schema, Avatica URL/login, users, and validation remain Wave 2A work.
- [x] Review backend specs after resource split carried forward to [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
  - [x] Backend specs pass structural validation; implementation-readiness review is now tracked by the audit.

## Lane H — Global verification

- [x] Check frontmatter and required sections.
  - [x] Validate required metadata and behavior sections for all non-resource specs.
- [x] Check resource metadata.
  - [x] Validate leaf/compilation rules, curation fields, and one-source constraints across `ApplicationShell/**/resources`.
- [x] Check links.
  - [x] Resolve all non-archive wikilinks or list intentional placeholders in this plan.
- [x] Check raw upstream refs.
  - [x] Ensure machine-local paths and material-pack paths appear only where allowed in leaf resource metadata.
- [x] Check banned wording.
  - [x] Scan for forbidden inflated language and unrequested auth/tech terms.

## Execution log

- 2026-05-18 Wave 1 started.
  - Lane B worker: spec system and quality gates.
  - Lane C worker: SemanticShell 01-04.
  - Lane D worker: SemanticShell 05-09 except quality edits.
  - Lane E worker: LeumitDB 01-04.
  - Lane F worker: LeumitDB 05, 07, 09 and diagrams.
  - Lane G explorer: backend library/test fixture gap report.

- 2026-05-18 Wave 1 integrated.
  - Added validator at [[ApplicationShell/tools/validate-resource-standard.py]].
  - Validation passed: `python3 ApplicationShell/tools/validate-resource-standard.py` checked 251 notes.
  - Diagram links resolve for SemanticShell and LeumitDB Excalidraw assets.
  - Backend exact library/reference leaves remain Wave 2 work.

- 2026-05-18 Wave 1 committed.
  - Commit message: `docs(appshell): apply resource standard`.

## Known open items

- [x] Missing diagram assets.
  - [x] Resolve or create referenced Excalidraw assets under SemanticShell and LeumitDB diagram folders.
- [x] Backend exact library docs carried forward to [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
  - [x] Add JT400/Avatica/Spring/Jena references only after exact classes/packages are chosen.
- [x] Execution packet projection carried forward to [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
  - [x] Later plans should project from spec-local guides and target file manifests.

## Completion note

- 2026-05-18 Plan completed as a rollout. Remaining backend enrichment and execution-packet work moved to [[ApplicationShell/plans/spec-readiness-audit-2026-05-18]].
