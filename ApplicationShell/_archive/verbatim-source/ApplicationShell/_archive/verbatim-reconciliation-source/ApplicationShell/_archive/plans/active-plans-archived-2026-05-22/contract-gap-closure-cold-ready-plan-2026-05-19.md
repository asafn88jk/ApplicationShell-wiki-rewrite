---
id: contract-gap-closure-cold-ready-plan-2026-05-19
status: active
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/contract-pack-hardening-executable-tests-2026-05-19.md
  - ApplicationShell/plans/verification/contract-pack-hardening-execution-verification-2026-05-19.md
  - ApplicationShell/plans/verification/contract-gap-triage-2026-05-19.md
  - ApplicationShell/execution-packets/README.md
testingDeps:
  - ApplicationShell/tools/readiness-report.py
  - ApplicationShell/tools/validate-contract-packs.py
  - ApplicationShell/tools/validate-contract-methodology.py
  - ApplicationShell/tools/validate-contract-artifacts.py
  - ApplicationShell/tools/codegen/generate-contracts.mjs
---

# Contract Gap Closure And Cold-Ready Plan — 2026-05-19

## Purpose

Finish the remaining contract-pack work after [[ApplicationShell/plans/contract-pack-hardening-executable-tests-2026-05-19]].

This is the third plan in the sequence:

1. readiness foundation;
2. contract hardening and executable check coverage;
3. close the remaining open gaps and mark packet readiness only where true.

## Starting Counts

Current readiness report baseline:

- 32 contract packs total.
- 29 contract packs with open gaps.
- 83 open gap items.
- 0 contract packs without executable checks.
- 2 non-strict artifact findings, both accepted persistence DDL scan summaries.
- 0 strict artifact errors.
- 0 broken wikilinks.
- 0 broken dependency paths.
- 0 stale codegen target findings.

## End State

- [x] 0 contract packs with open gaps, or every remaining gap is explicitly marked deferred and tied to a non-current packet.
- [x] 0 open P0/P1 items blocking the first cold execution packet sequence.
- [x] First executable backend packet sequence in [[ApplicationShell/execution-packets/README]] has accurate statuses.
- [x] Contract gap triage is updated with final disposition per pack.
- [x] Readiness report shows no missing executable checks, no stale codegen target findings, no strict artifact errors, no broken links/deps.
- [x] Any still-deferred work is listed as future scope with exact owner and packet.

## Intervention Needed

Plan creation does not need intervention. Plan execution likely needs decision input at these gates.

### Gate D1 — State And Command Runtime

Need user/owner decision before closing these gaps:

- [x] Where command kind lives: request payload, command declaration, or dispatcher call metadata.
- [x] Patch semantics: shallow replacement, field merge, or JSON Patch.
- [x] Operation-event transport: polling, SSE, or WebSocket.
- [x] Operation cancellation: unsupported for now, or supported with explicit cancel command.

Recommended defaults for low-bloat execution if no objection:

- [x] command kind lives on command declaration and dispatcher call metadata, not user-authored payload;
- [x] patch semantics use shallow replacement per named top-level state slice;
- [x] operation events use SSE for long-running backend operations;
- [x] cancellation unsupported unless a command explicitly declares `cancelable: true` later.

### Gate D2 — Saved State And Persistence

Need decision before closing saved-state gaps:

- [x] Saved-state storage engine and table names.
- [x] Saved-state included entity field lists.
- [x] Retention and restore conflict behavior.

Recommended defaults:

- [x] store saved states in backend relational tables under LeumitDB application schema;
- [x] JSON snapshot payload plus searchable metadata columns;
- [x] manual user/admin deletion only, no automatic retention;
- [x] restore creates a preview conflict report, then apply overwrites only selected authoring entities.

### Gate D3 — IBM i Runtime Details

Need decision or source confirmation:

- [x] JT400 timeout and JDBC property defaults.
- [x] TLS truststore fixture/deployment policy.
- [x] IBM i/Db2 type compatibility table for L0 relationship validation.

Recommended defaults:

- [x] local config properties for timeouts;
- [x] TLS truststore path/password from backend config when TLS is enabled;
- [x] type compatibility table derived from the curated IBM i type-mapping resources before closing the relationship pack.

### Gate D4 — UI Naming And Interaction Details

Need decision before final UI contracts are cold-ready:

- [x] final icon identifiers;
- [x] keyboard shortcuts;
- [x] stable `data-testid` naming pattern;
- [x] delete confirmation text;
- [x] activity tree sort and drag/drop policy.

Recommended defaults:

- [x] icon ids are semantic strings, not library component names;
- [x] no shortcuts except common save/refresh until implementation proves need;
- [x] `data-testid="<activity>.<surface>.<control>"`;
- [x] delete confirmation text stays minimal and object-specific;
- [x] sort alphabetically by label inside node class groups, no drag/drop unless persistence exists.

### Gate D5 — Provider/Handoff Scope

Need decision before provider/handoff packs are cold-ready:

- [x] whether provider handoff scope remains platform plumbing only;
- [x] artifact size/retention limits;
- [x] diff path grammar.

Recommended defaults:

- [x] keep only platform plumbing in SemanticShell; product-specific handoffs stay in contributions;
- [x] no external artifact ingestion in the first LeumitDB packet;
- [x] JSON Pointer path grammar for proposal diffs.

---

## Execution Rules

- Use subagents only for disjoint pack groups.
- Do not edit `.obsidian/**`.
- Do not edit `materials/**` unless explicitly curating a resource into ApplicationShell.
- Do not edit `ApplicationShell/**`.
- Do not close a gap by deletion only; close it by adding schema/API/command/persistence/test/spec text.
- Do not mark a packet ready unless all consumed contracts for that packet are gap-free or gaps are explicitly future-only.
- Keep examples small and executable.
- Keep wording minimal.

---

## Wave 0 — Decision Capture And Gap Ledger

Owner: main thread.

Files owned:

- `ApplicationShell/plans/contract-gap-closure-cold-ready-plan-2026-05-19.md`
- `ApplicationShell/plans/verification/contract-gap-triage-2026-05-19.md`
- `ApplicationShell/execution-packets/README.md`

Tasks:

- [x] W0.1 Record accepted decisions from Intervention Needed gates.
- [x] W0.2 If user does not answer a gate, apply the recommended default and mark it as such.
- [x] W0.3 Generate a pack-by-pack gap ledger with current 83 items.
- [x] W0.4 Classify every gap as:
  - [x] closes in this plan;
  - [x] future-only, non-current packet;
  - [x] blocked by user decision;
  - [x] blocked by external fixture/source.
- [x] W0.5 Identify first packet sequence blockers in [[ApplicationShell/execution-packets/README]].

Verification:

- [x] Run `python3 ApplicationShell/tools/readiness-report.py --format json --limit 100`.

---

## Lane A — SemanticShell Runtime Foundation Contracts

Owner: SemanticShell runtime worker.

Files owned:

- `ApplicationShell/SemanticShell/04-contracts/command-validation-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/state-management-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/event-bus-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/saved-state-contract/**`

Tasks:

- [x] A1 Close command-kind placement gap with schema/rules/tests.
- [x] A2 Close patch semantics gap with schema/rules/tests.
- [x] A3 Close event timestamp/ordering gap with runtime rule and tests.
- [x] A4 Close product event extension registration gap with registration schema/rules/tests.
- [x] A5 Close operation disabled-command conflict rule gap.
- [x] A6 Close base `RefreshHint`, `SurfaceTarget`, and `PanelResultModel` routing-schema ownership gap by linking to owning contracts or adding minimal schemas.
- [x] A7 Close saved-state contents gap for platform-level saved-state envelope.
- [x] A8 Close restore/delete conditional `savedStateId` gap by schema variants or command-validation rule.
- [x] A9 Remove closed items from open-gaps only after artifacts and tests exist.

Verification:

- [x] Run SemanticShell contract validators.

---

## Lane B — SemanticShell Surface And Codegen Contracts

Owner: SemanticShell surface/tooling worker.

Files owned:

- `ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/node-selection-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/**`
- `ApplicationShell/SemanticShell/04-contracts/theme-contract/**`
- `ApplicationShell/codegen/README.md`
- `ApplicationShell/tools/codegen/README.md`

Tasks:

- [x] B1 Close JSON Schema runner and TypeScript generated layout gaps using the current codegen stub path or a named future generator packet.
- [x] B2 Close cross-pack startup validation order gaps with a single startup validation sequence reused by editor, graph, node selection, UI binding, workbench contribution, and handoff packs.
- [x] B3 Close theme generated-code command gap by linking to current codegen command names.
- [x] B4 Close handoff codegen/startup gaps using the shared startup validation rule.
- [x] B5 Remove closed items from open-gaps only after artifacts and tests exist.

Verification:

- [x] Run SemanticShell contract validators.
- [x] Run codegen tests/check.

---

## Lane C — LeumitDB Users, Connection Profiles, Avatica

Owner: LeumitDB access/runtime worker.

Files owned:

- `ApplicationShell/LeumitDB/04-contracts/users/**`
- `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/**`
- `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/**`
- `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/**`
- related backend specs under `ApplicationShell/LeumitDB/06-backend/**` only when linking exact decisions

Tasks:

- [x] C1 Close user error-code strings with an error schema/example/test.
- [x] C2 Close frontend session transport gap using accepted Spring Security session/cookie model.
- [x] C3 Close current-active connection endpoint/read-model gap.
- [x] C4 Close JT400 JDBC property and timeout default gap.
- [x] C5 Close TLS truststore fixture/deployment gap.
- [x] C6 Close Avatica credential precedence gap.
- [x] C7 Close Avatica URL encoding/name character-set gap.
- [x] C8 Close Avatica rejected-connection error-code gap.
- [x] C9 Close Avatica dependency version and packaged helper module path gap.
- [x] C10 Close management-screen JDBC sample copy layout gap only if already described; otherwise mark future UI packet.

Verification:

- [x] Run LeumitDB contract validators.
- [x] Run backend Maven smoke test if backend ApplicationShell/docs/pom are changed.

---

## Lane D — LeumitDB Command Matrix And Operation Events

Owner: LeumitDB command/runtime worker.

Files owned:

- `ApplicationShell/LeumitDB/04-contracts/command-contracts/**`
- `ApplicationShell/LeumitDB/04-contracts/commands/**`
- `ApplicationShell/LeumitDB/04-contracts/frontend-api/**`
- `ApplicationShell/LeumitDB/04-contracts/operation-overlays/**`
- `ApplicationShell/LeumitDB/04-contracts/state-and-events/**`

Tasks:

- [x] D1 Build exact command matrix for every current command id.
- [x] D2 For each command, add payload schema or explicit no-payload marker.
- [x] D3 For each command, declare preview/apply support.
- [x] D4 For each command, declare result targets and changed frontend resources.
- [x] D5 Reconcile changed frontend resources with query keys.
- [x] D6 Close frontend API schema delegation gaps by linking every endpoint to owning pack schemas.
- [x] D7 Close operation event transport/routing gap using Gate D1 decision.
- [x] D8 Close operation phase-label gaps for connect/test/import/refresh/compile/publish.
- [x] D9 Close backend exception-to-user-message mapping gap with minimal error code/message table.
- [x] D10 Close cancellation behavior gap.

Verification:

- [x] Run LeumitDB contract validators.
- [x] Run frontend tests if UI-facing command files change.

---

## Lane E — LeumitDB Metadata, L0 Relationships, Validation

Owner: LeumitDB metadata worker.

Files owned:

- `ApplicationShell/LeumitDB/04-contracts/l0-relationships/**`
- `ApplicationShell/LeumitDB/04-contracts/validation-issues/**`
- `ApplicationShell/LeumitDB/04-contracts/node-classes/**`
- metadata-related backend resources/specs only when linking exact DDL/type rules

Tasks:

- [x] E1 Close L0 relationship UUID generation policy gap.
- [x] E2 Close global L0 relationship SQL DDL gap.
- [x] E3 Close IBM i/Db2 type compatibility table gap using curated type-mapping resources.
- [x] E4 Close validation rule id and SHACL file-name gap.
- [x] E5 Close SHACL path to frontend target mapping table gap.
- [x] E6 Close validation proposal payload shape gap by linking to proposal/handoff schemas.
- [x] E7 Close node persisted id format gap for imported objects and saved states.
- [x] E8 Close relationship-related node wording so no displayed relationship-set tree node is implied.

Verification:

- [x] Run LeumitDB contract validators.
- [x] Run resource validator if backend resources are touched.

---

## Lane F — LeumitDB UI Binding, Surface Models, Activity Tree

Owner: LeumitDB UI contract worker.

Files owned:

- `ApplicationShell/LeumitDB/04-contracts/surface-bindings/**`
- `ApplicationShell/LeumitDB/04-contracts/ui-bindings/**`
- `ApplicationShell/LeumitDB/04-contracts/node-classes/**` only for sort/icon/drag items not owned by Lane E
- `ApplicationShell/LeumitDB/05-frontend/**` only for referenced UI descriptions

Tasks:

- [x] F1 Close React host component names gap by linking to SemanticShell host component names or naming future implementation packet.
- [x] F2 Close surface model field-level schema gap for current editor variants.
- [x] F3 Close graph layout persistence key gap by linking saved-state contract.
- [x] F4 Close icon identifier gap.
- [x] F5 Close activity tree sort order and drag/drop policy gap.
- [x] F6 Close visual labels, shortcuts, and `data-testid` pattern gap.
- [x] F7 Close management status refresh command gap.
- [x] F8 Close delete confirmation copy gap.

Verification:

- [x] Run LeumitDB contract validators.
- [x] Run frontend tests if activity layout files change.

---

## Lane G — Saved States, Provider, Handoffs, Function Packs, Permissions

Owner: LeumitDB persistence/authoring worker.

Files owned:

- `ApplicationShell/LeumitDB/04-contracts/saved-states/**`
- `ApplicationShell/LeumitDB/04-contracts/provider-input-output/**`
- `ApplicationShell/LeumitDB/04-contracts/handoffs/**`
- `ApplicationShell/LeumitDB/04-contracts/function-packs/**`
- `ApplicationShell/LeumitDB/04-contracts/object-permissions/**`

Tasks:

- [x] G1 Close saved-state storage engine/table/export format gap.
- [x] G2 Close saved-state included entity field-list gap.
- [x] G3 Close saved-state retention, naming collision, and restore conflict gap.
- [x] G4 Close provider capability-name gap.
- [x] G5 Close context snapshot size and artifact retention gap.
- [x] G6 Close proposal diff path grammar gap.
- [x] G7 Close handoff artifact ingestion shape gap.
- [x] G8 Close handoff review diff rendering gap.
- [x] G9 Close handoff operation retention/cancel cleanup gap.
- [x] G10 Verify function-packs and object-permissions remain gap-free after related decisions.

Verification:

- [x] Run LeumitDB contract validators.

---

## Lane H — Tooling And Readiness Projection

Owner: tooling worker.

Files owned:

- `ApplicationShell/tools/readiness-report.py`
- `ApplicationShell/tools/validate-contract-*.py`
- `ApplicationShell/tools/codegen/**`
- `ApplicationShell/plans/verification/**`
- `ApplicationShell/execution-packets/README.md`

Tasks:

- [x] H1 Add machine-readable gap severity/status extraction if needed.
- [x] H2 Add readiness report output for current-packet blockers.
- [x] H3 Add a check that reports open gaps without explicit owner/impact/unblock text.
- [x] H4 Add tests for new tooling behavior.
- [x] H5 Update execution packet statuses only after contract validators and gap ledger agree.

Verification:

- [x] Run Python tool tests.
- [x] Run codegen tests/check.

---

## Integration Lane — Main Thread Only

Owner: main thread.

Tasks:

- [x] M1 Merge lane outputs and resolve conflicts.
- [x] M2 Confirm every removed open-gap item has artifact/test/spec support.
- [x] M3 Update [[ApplicationShell/plans/verification/contract-gap-triage-2026-05-19]] with final disposition.
- [x] M4 Update or create final readiness verification note.
- [x] M5 Update [[ApplicationShell/execution-packets/README]] packet statuses.
- [x] M6 Update this plan checkboxes and progress log.
- [x] M7 Report remaining user decisions, if any.
- [ ] M8 Commit only if user asks.

Final verification:

- [x] Run `python3 ApplicationShell/tools/readiness-report.py --limit 20 --write-non-strict-findings`.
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
- [x] Run `pnpm --dir ApplicationShell/frontend build`.
- [x] Run `mvn -f ApplicationShell/backend/pom.xml test`.
- [x] Run `git diff --check -- ApplicationShell .gitignore`.

---

## Progress Log

- 2026-05-19: Plan created. Intervention gates identified; execution not started.
- 2026-05-19: Defaults accepted by user and applied. Contract open gaps reduced from 83 to 0. Execution packet rows 2-9 moved from blocked to planned. Final verification passed; see [[ApplicationShell/plans/verification/contract-gap-closure-cold-ready-verification-2026-05-19]].
