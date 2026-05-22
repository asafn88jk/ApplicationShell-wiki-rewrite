---

## Supersession note — SemanticShell User Management correction — 2026-05-21

This verification/readiness artifact is historical. Any user-management ownership, endpoint, or implementation-readiness statement that conflicts with [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]], [[ApplicationShell/SemanticShell/03-architecture/user-management-model]], or [[ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec]] is superseded. Base User Management is first-class SemanticShell TopBar/OverlayHost UI with shell-owned backend machinery.
id: appshell-readiness-cold-exec-graduation-2026-05-19
status: active
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/spec-readiness-audit-2026-05-18.md
  - ApplicationShell/implementation-detail-map.md
testingDeps:
  - ApplicationShell validators runnable from vault root
  - ApplicationShell/frontend package installed
---

# ApplicationShell Readiness And Cold Execution Graduation Plan — 2026-05-19

## Purpose

Address council findings before broad spec graduation or cold execution packet derivation.

This plan is read/write execution tracking for multi-agent work. Keep checkboxes updated as work completes.

## Current assessment

ApplicationShell is structured and partially executable, but not ready to graduate as a whole.

Current usable base:

- [[ApplicationShell/spec-system]] defines structure, metadata, resource rules, contract-pack rules, and validators.
- [[ApplicationShell/SemanticShell/README]] and [[ApplicationShell/LeumitDB/README]] split platform and product scope.
- [[ApplicationShell/frontend/README]] is a real frontend package root.
- [[ApplicationShell/plans/semantic-shell-frontend-current-execution-plan-2026-05-19]] completed the current SemanticShell frontend fixture slice except API seam Lane D.
- ApplicationShell validators pass, with non-strict artifact findings still present.

Main blockers:

- no readiness ladder or readiness report;
- backend is not executable yet;
- codegen is planned but not implemented;
- most contract packs still have open gaps;
- contract tests are mostly notes, not executable checks;
- no-mock E2E is not feasible yet;
- some old `schema` / `sqlObject` wording remains in LeumitDB VDB specs;
- implementation maps and codegen target paths are partly stale.

## Execution rules

- Use subagents only for disjoint lanes.
- Each worker owns only the files listed in its lane.
- Workers are not alone in the codebase; do not revert edits from other lanes.
- Do not edit `ApplicationShell/**`.
- Do not touch `.obsidian/**`.
- Avoid bloated language. Do not introduce unrequested auth methods, routers, graph activities, or sidecar language.
- Preserve current LeumitDB decisions:
  - per-user connection profiles;
  - username/password only for LeumitDB and IBM i profile credentials;
  - metadata import/refresh uses active runtime connection;
  - L1/L2/L3 VDB model;
  - SemanticShell owns shell frame, primitives, theme, editor surface hosts, event bus, state, command runtime.

---

## Lane A — Spec-system readiness model

Owner: spec-system worker.

Files owned:

- `ApplicationShell/spec-system.md`
- `ApplicationShell/README.md`
- `ApplicationShell/SemanticShell/README.md`
- `ApplicationShell/LeumitDB/README.md`
- `ApplicationShell/08-*` only if created by this lane for global quality notes

Tasks:

- [x] A1. Add a readiness ladder: `draft`, `structured`, `contracted`, `packet-ready`, `cold-ready`, `implemented`.
- [x] A2. Define exact entry/exit criteria for each readiness level.
- [x] A3. Define which levels are allowed for notes, contract packs, implementation roots, and execution packets.
- [x] A4. Define how `status:` relates to readiness without forcing every current note to be renamed in one pass.
- [x] A5. Add a cold execution packet template with:
  - [x] slice goal;
  - [x] owned files;
  - [x] forbidden files;
  - [x] consumed specs/contracts/resources;
  - [x] generated files;
  - [x] manual files;
  - [x] fixtures;
  - [x] commands;
  - [x] acceptance checks;
  - [x] merge/handoff notes.
- [x] A6. Add dependency classification rules for `implementationDeps` and `testingDeps`:
  - [x] spec dependency;
  - [x] contract dependency;
  - [x] resource dependency;
  - [x] fixture dependency;
  - [x] package/runtime dependency;
  - [x] external environment dependency.
- [x] A7. Add graduation rule: no `cold-ready` when P0 open gaps remain.
- [x] A8. Add rule for non-strict validator findings: each must be resolved or explicitly listed as accepted non-blocking before graduation.
- [x] A9. Update top-level reading path to include readiness/gap status.

Verification:

- [x] Run `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB`.
- [x] Run `git diff --check`.

---

## Lane B — Readiness report and dependency checks

Owner: tooling worker.

Files owned:

- `ApplicationShell/tools/**`
- `ApplicationShell/plans/verification/**`
- optional `ApplicationShell/tools/README.md`

Tasks:

- [x] B1. Add read-only readiness report command under `ApplicationShell/tools/`.
- [x] B2. Report note counts by owner/kind/status/readiness.
- [x] B3. Report missing required metadata.
- [x] B4. Report empty `implementationDeps` and `testingDeps` by note kind.
- [x] B5. Report free-text `testingDeps` separately from resolvable vault paths.
- [x] B6. Report broken wikilinks and dependency paths.
- [x] B7. Report contract packs by readiness:
  - [x] has schemas/examples/tests;
  - [x] has requirements/AC/TEST;
  - [x] has executable checks;
  - [x] has open gaps;
  - [x] has codegen targets.
- [x] B8. Report non-strict artifact findings in a stable file under `ApplicationShell/plans/verification/`.
- [x] B9. Add stale target detection for codegen manifests pointing to missing or conflicting target roots.
- [x] B10. Add optional dependency graph output as Mermaid or JSON for later plan projection.

Verification:

- [x] Run new readiness report command.
- [x] Run all existing ApplicationShell validators.
- [x] Run frontend checks if tooling touches package scripts.

---

## Lane C — Contract pack hardening and gap triage

Owner: contract worker.

Files owned:

- `ApplicationShell/SemanticShell/04-contracts/**`
- `ApplicationShell/LeumitDB/04-contracts/**`
- `ApplicationShell/plans/verification/contract-gap-triage-*.md`

Tasks:

- [x] C1. Create a gap triage matrix listing every `open-gaps.md` item by pack and severity:
  - [x] P0 blocks cold execution;
  - [x] P1 blocks full E2E;
  - [x] P2 naming/tooling cleanup;
  - [x] accepted non-blocking.
- [ ] C2. Normalize `contractKind` usage to match [[ApplicationShell/spec-system]].
- [ ] C3. For each contract pack `spec.md`, ensure it includes:
  - [ ] purpose and boundary;
  - [ ] owner;
  - [ ] inputs;
  - [ ] outputs;
  - [ ] validation rules;
  - [ ] error/failure mapping;
  - [ ] version rule when applicable;
  - [ ] artifact map;
  - [ ] cold-ready checklist status.
- [ ] C4. Prioritize P0 packs:
  - [ ] users;
  - [ ] IBM i connection profiles;
  - [ ] frontend API;
  - [ ] commands and command contracts;
  - [ ] operation overlays;
  - [ ] saved states;
  - [ ] validation issues;
  - [ ] l0 relationships.
- [ ] C5. Convert vague gaps into concrete unblock conditions.
- [ ] C6. Remove only gaps that are actually resolved in schema/API/persistence/tests/spec text.
- [x] C7. Resolve or record all current non-strict artifact findings.
- [ ] C8. Add executable-contract-test requirements where current `TEST-` lines are only prose.

Verification:

- [x] Run `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB`.
- [x] Run `python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB`.

---

## Lane D — Codegen layout and stale-check path

Owner: codegen worker.

Files owned:

- `ApplicationShell/codegen/README.md`
- `ApplicationShell/tools/codegen/**`
- `ApplicationShell/frontend/package.json`
- `ApplicationShell/frontend/src/generated/**`
- contract pack `codegen/**` files only when updating target paths

Tasks:

- [x] D1. Freeze generated output layout for frontend TypeScript.
- [x] D2. Freeze generated output layout for backend Java.
- [x] D3. Separate generated DTO/API outputs from handwritten runtime files.
- [x] D4. Repair stale or conflicting codegen manifests.
- [x] D5. Add `generate-contracts` script or explicitly scoped first generator stub.
- [x] D6. Add `codegen:check` script that fails on stale generated output once generation exists.
- [x] D7. Add README instructions for generator inputs, outputs, and no-manual-edit regions.
- [x] D8. Add tests for at least target-manifest parsing and stale target detection.

Verification:

- [x] Run `pnpm --dir ApplicationShell/frontend typecheck`.
- [x] Run `pnpm --dir ApplicationShell/frontend test`.
- [x] Run codegen check command if implemented.
- [x] Run contract validators.

---

## Lane E — Backend scaffold and package map normalization

Owner: backend scaffold worker.

Files owned:

- `ApplicationShell/backend/**`
- `ApplicationShell/LeumitDB/06-backend/backend-root.md`
- `ApplicationShell/LeumitDB/06-backend/exact-backend-architecture/spec.md`
- `ApplicationShell/LeumitDB/06-backend/spring-packaging/spec.md`
- `ApplicationShell/LeumitDB/06-backend/runtime-overview/spec.md`

Tasks:

- [x] E1. Reconcile one package map across backend root, exact architecture, Spring packaging, and runtime overview.
- [x] E2. Decide first backend vertical slice: recommended `users/session + connection profiles`.
- [x] E3. Create minimal Maven scaffold only after package map is normalized.
- [x] E4. Add one Spring Boot smoke test.
- [x] E5. Add package placeholders only where the first slice needs them.
- [x] E6. Add backend README commands:
  - [x] `mvn test`;
  - [x] app run command;
  - [x] expected config variables;
  - [x] test fixture command if any.
- [x] E7. Keep reusable backend platform ideas inside LeumitDB until repetition proves extraction is needed.

Verification:

- [x] Run `mvn test` from `ApplicationShell/backend` once scaffold exists.
- [x] Run resource and contract validators.
- [x] Run `git diff --check`.

---

## Lane F — Credential, user, and connection readiness

Owner: credential/backend-contract worker.

Files owned:

- `ApplicationShell/LeumitDB/01-product/users-and-access.md`
- `ApplicationShell/LeumitDB/03-architecture/user-and-profile-model.md`
- `ApplicationShell/LeumitDB/04-contracts/users/**`
- `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/**`
- `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/**`
- `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/**`
- `ApplicationShell/LeumitDB/06-backend/user-management/**`
- `ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/**`
- `ApplicationShell/LeumitDB/06-backend/avatica-server/**`

Tasks:

- [x] F1. Specify LeumitDB password hashing choice, work factor, and upgrade behavior.
- [x] F2. Specify bootstrap admin behavior.
- [x] F3. Specify frontend session mechanism and disabled-user behavior.
- [x] F4. Specify IBM i password encryption envelope, key config, startup failure, and rotation v1 policy.
- [x] F5. Ensure per-user connection profile name uniqueness is explicit everywhere.
- [x] F6. Ensure Avatica connection uses LeumitDB credentials plus profile name; IBM i credentials are loaded from the owned profile.
- [x] F7. Replace examples that encourage real passwords in copied URLs with field/property examples.
- [x] F8. Add no-secret logging/leak test requirements:
  - [x] API responses;
  - [x] operation events;
  - [x] app logs;
  - [x] Avatica errors;
  - [x] saved-state exports.
- [x] F9. Ensure fixtures use fake/demo values only and say they must not seed deployed environments.

Verification:

- [x] Run contract validators for LeumitDB.
- [x] Run resource validator for LeumitDB.
- [x] Confirm `grep -R "password=.*secret\|avatica_password=secret" ApplicationShell/LeumitDB` returns only deliberate invalid/fixture examples with clear labels.

---

## Lane G — LeumitDB model coherence cleanup

Owner: product model worker.

Files owned:

- `ApplicationShell/LeumitDB/02-flows/virtual-databases/**`
- `ApplicationShell/LeumitDB/03-architecture/**`
- `ApplicationShell/LeumitDB/05-frontend/activity-layouts/**`
- `ApplicationShell/LeumitDB/05-frontend/frontend-root.md`
- `ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md`
- `ApplicationShell/LeumitDB/diagrams/**` only for docs links, not binary redraw unless requested

Tasks:

- [x] G1. Remove stale `sqlObject` node-class language where current model is L1/L2/L3.
- [x] G2. Remove stale generic `schema` wording where it conflicts with `vdbSchemaNamespace`.
- [x] G3. Recheck Virtual Databases activity tree:
  - [x] L1 mappings;
  - [x] L2 objects under schema namespaces;
  - [x] L3 saved queries under schema namespaces;
  - [x] L1 usable in UI but not exposed through Avatica.
- [x] G4. Recheck Metadata Catalog activity tree:
  - [x] inputs are set properties, not tree nodes;
  - [x] global metadata set exists;
  - [x] named sets organize references, not copies;
  - [x] relationships are global and shown contextually.
- [x] G5. Recheck exact editor surfaces and variants:
  - [x] form;
  - [x] table;
  - [x] code;
  - [x] graph;
  - [x] preview results in Panel capped at 200;
  - [x] field range discovery Panel for non-text fields.
- [x] G6. Reconcile [[ApplicationShell/implementation-detail-map]] with current frontend package reality.
- [x] G7. Add a reader-facing current-model index for LeumitDB activities.

Verification:

- [x] Search for stale terms and document any remaining intentional uses.
- [x] Run resource validator for LeumitDB.
- [x] Run frontend tests if fixture contribution files are changed.

---

## Lane H — No-mock fixture and E2E readiness

Owner: quality/e2e worker.

Files owned:

- `ApplicationShell/SemanticShell/08-quality/**`
- `ApplicationShell/LeumitDB/08-quality/**`
- `ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md`
- `ApplicationShell/LeumitDB/06-backend/**/resources/fixtures/**`
- `ApplicationShell/plans/verification/**`

Tasks:

- [x] H1. Define no-mock fixture packs needed for first backend/E2E slices:
  - [x] users/session;
  - [x] connection profiles;
  - [x] active runtime connection;
  - [x] IBM i metadata rows/test library;
  - [x] VDB compile/publish;
  - [x] Avatica query;
  - [x] operation progress/log events;
  - [x] validation issues.
- [x] H2. Distinguish contract examples from no-mock runtime fixtures.
- [x] H3. Add Playwright smoke suite plan using stable `data-testid` selectors.
- [x] H4. Define which tests are allowed to skip when external IBM i fixture is unavailable, and how skips are reported.
- [x] H5. Add fixture readiness matrix by activity.
- [x] H6. Add initial E2E path order:
  - [x] login;
  - [x] create/test/connect profile;
  - [x] import metadata;
  - [x] create VDB L1/L2/L3;
  - [x] preview 200;
  - [x] compile/publish;
  - [x] Avatica query.

Verification:

- [x] Run quality validators.
- [x] Run frontend tests.
- [x] Confirm E2E plan links exact specs/contracts/resources.

---

## Lane I — Execution packet projection model

Owner: planning/projection worker.

Files owned:

- `ApplicationShell/plans/**`
- `ApplicationShell/spec-system.md` only for links back to Lane A output after Lane A lands
- optional `ApplicationShell/execution-packets/**` if created

Tasks:

- [x] I1. Define execution packet folder/file shape in [[ApplicationShell/plans/execution-packet-projection-model-2026-05-19]].
- [x] I2. Define packet states:
  - [x] planned;
  - [x] ready;
  - [x] in-progress;
  - [x] implemented;
  - [x] verified;
  - [x] blocked.
- [x] I3. Define lane ownership format for multi-agent execution.
- [x] I4. Define conflict rules for overlapping files.
- [x] I5. Define packet dependency rules using readiness levels.
- [x] I6. Create first draft packet index only in [[ApplicationShell/execution-packets/README]]; do not start backend implementation from it until blockers close.
- [x] I7. Create recommended first packet sequence:
  - [x] backend scaffold;
  - [x] users/session;
  - [x] connection profiles/active runtime connection;
  - [x] command dispatcher;
  - [x] metadata import fixtures;
  - [x] metadata import/refresh;
  - [x] VDB model/compile;
  - [x] Avatica endpoint;
  - [x] Playwright E2E.

Verification:

- [x] Check every packet points to specs/resources/contracts and owned files.
- [x] Check no packet claims `ready` while P0 gaps remain.
- [x] Run resource validator if new docs are under ApplicationShell.

---

## Integration lane — Main agent only

Owner: main thread.

Tasks:

- [x] M1. Review all lane outputs for conflicts.
- [x] M2. Run full verification suite:

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend build
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB
git diff --check
```

- [x] M3. If backend scaffold exists, also run:

```bash
mvn -f ApplicationShell/backend/pom.xml test
```

- [x] M4. Update this plan with completed checkboxes.
- [x] M5. Create or update verification note in `ApplicationShell/plans/verification/`.
- [ ] M6. Commit in coherent chunks:
  - [ ] spec-system/tooling;
  - [ ] contracts/codegen;
  - [x] backend scaffold;
  - [ ] quality/E2E;
  - [ ] cleanup/readability.

---

## Progress log

- 2026-05-19: Lane A completed by Worker A: readiness ladder, packet template, dependency classes, graduation rules, and README reading path updates.
- 2026-05-19: Lane B completed by Worker B: `ApplicationShell/tools/readiness-report.py` plus non-strict artifact findings report.
- 2026-05-19: Lane C started by Worker C: gap triage matrix created; gap closure remains pending.
- 2026-05-19: Lane G completed by Worker G: stale VDB `schema` / `sqlObject` wording cleaned in owned files and coherence note added.
- 2026-05-19: Main integration fixed metadata on new verification notes and older plan notes so readiness report has no missing metadata findings.
- 2026-05-19: Main integration verification passed; see [[ApplicationShell/plans/verification/appshell-readiness-wave1-verification-2026-05-19]].
- 2026-05-19: Lane E completed by main thread: minimal Maven/Spring Boot backend scaffold and smoke test added.
- 2026-05-19: Lane I completed: execution packet model/index added; backend scaffold packet later implemented and verified.
- 2026-05-19: Lane H completed: no-mock fixture readiness matrix and E2E smoke path added.
- 2026-05-19: Lane F completed for credential/user/connection spec cleanup; remaining P0 blockers moved to other slices.
- 2026-05-19: Lane D completed: generated output layout fixed, manifest checker/stub added, and codegen scripts pass.
- 2026-05-19: Lane I completed by Worker I: execution packet projection model and first draft packet index created; all first sequence rows remain planned/blocked because P0 gaps remain; see [[ApplicationShell/plans/verification/execution-packet-projection-model-verification-2026-05-19]].

---

- 2026-05-19: Main integration completed Lane G follow-up: implementation detail map reconciled and LeumitDB current activity model index added.
- 2026-05-19: Main integration final verification passed; see [[ApplicationShell/plans/verification/appshell-readiness-wave2-verification-2026-05-19]].

## Completion criteria

This plan is done when:

- [x] readiness ladder exists and is used by specs or readiness report;
- [x] readiness report runs locally;
- [x] P0 open gaps are closed or explicitly blocking named slices;
- [x] codegen layout is fixed and stale-check path exists;
- [x] backend Maven scaffold has at least one passing smoke test;
- [x] first backend slice has a cold execution packet;
- [x] no-mock fixture matrix exists;
- [x] stale LeumitDB VDB terminology is reconciled;
- [x] validators pass;
- [x] frontend checks pass;
- [x] final plan checkboxes reflect reality.
