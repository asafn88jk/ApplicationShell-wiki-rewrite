# Contract Remediation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Convert [[ApplicationShell/docs/superpowers/reports/2026-05-22-material-packs-contract-validation-report.md]] into executable guardrails, generated contract artifacts, and semantic backend/frontend enforcement so future implementation cannot drift into mocks, local DTO shadows, or non-semantic persistence.

**Architecture:** Guardrails first. Every material-derived implementation concept must map to a Contract Kernel pack or explicit handwritten-adapter exception before product code may depend on it. Backend mutation flows are command-runtime + generated schemas + SHACL/Jena validation, while frontend surfaces consume generated registries and shell primitives only.

**Tech Stack:** Node 22 ESM scripts, pnpm, JSON Schema 2020-12, strict YAML/JSON fixtures, Semgrep, Maven/Java 21, ArchUnit-style backend checks, Jena/SHACL/Turtle resources, generated TypeScript/Java contract targets.

---

## Execution topology

Use nested contractors with disjoint write ownership:

- **Lane A — Contract Kernel Foundation** owns `implementations/leumitdb/contracts/**`, `implementations/leumitdb/tools/contract-kernel/**`, package scripts, generated evidence docs.
- **Lane B — Command Runtime Contracts** owns `ApplicationShell/modules/ibmi-calcite-workbench/resources/command-inventory.md` consumers, `implementations/leumitdb/contracts/commands/**`, command validators.
- **Lane C — SQL-visible L0 Contracts** owns `implementations/leumitdb/contracts/l0-import/**` and generated DTO declarations.
- **Lane D — Backend Semantic Enforcement** owns backend guard scripts, SHACL resources, backend tests, ArchUnit-equivalent checks.
- **Lane E — Avatica Runtime Contracts** owns `implementations/leumitdb/contracts/avatica-runtime/**` and no-DDL/no-internal-schema checks.
- **Lane F — Frontend Generated Shell Contracts** owns frontend generated-client/command-binding checks, graph gesture contracts, fixture validation.
- **Lane G — Style/Theme Shell Cleanup** owns density/status/primitive contract cleanup and style-boundary lint parity.

No contractor may rewrite another lane's files without reporting a blocker.

---

## Wave 1 — Make contract drift executable

> **Execution note — 2026-05-22 03:19 IDT:** Wave 1 guardrail foundation implemented. `pnpm run contracts:check` passes. `pnpm run check:semantic-shell` intentionally still fails on pre-existing H2/JPA/Flyway, relational repository, and command semantic-validation gaps that Wave 2 must remediate.

### Task 1: Add Contract Kernel pack manifest validator

**Files:**
- Create: `implementations/leumitdb/tools/contract-kernel/validate-contract-packs.mjs`
- Create: `implementations/leumitdb/tools/contract-kernel/validate-contract-packs.test.mjs`
- Modify: `implementations/leumitdb/package.json`
- Create or update: `implementations/leumitdb/docs/reports/contracts/contract-kernel-evidence.md`

- [x] **Step 1: Write failing tests for manifest validation**
  - Test invalid missing `contract-pack.json` in a temporary pack.
  - Test invalid generated target outside allowed roots.
  - Test valid minimal pack with source specs, schemas, guardrails, generated targets, and evidence path.
  - Run: `cd implementations/leumitdb && node --test tools/contract-kernel/validate-contract-packs.test.mjs`
  - Expected first result: FAIL because validator does not exist.

- [x] **Step 2: Implement validator**
  - Scan `contracts/*/contract-pack.json`.
  - Required fields: `id`, `kind`, `status`, `ownerLane`, `sourceFiles`, `generatedTargets`, `guardrails`, `evidenceFile`.
  - Allowed generated target prefixes:
    - `frontend/src/generated/`
    - `backend/src/main/generated/`
    - `backend/src/test/generated/`
    - `ApplicationShell/docs/generated/`
  - Fail if evidence file is missing.
  - Fail if source files listed in manifest do not exist.

- [x] **Step 3: Add package scripts**
  - Add `contracts:kernel` running the validator.
  - Add it to `contracts:check` before existing frontend API generation check.

- [x] **Step 4: Add initial evidence file**
  - Document current manifest status and Wave 1 gates.

- [x] **Step 5: Verify**
  - Run: `cd implementations/leumitdb && pnpm run contracts:kernel`
  - Expected: PASS after initial packs added; if intentionally failing, document exact failures in evidence.

### Task 2: Add command inventory validator and canonical command pack skeleton

**Files:**
- Create: `implementations/leumitdb/contracts/commands/contract-pack.json`
- Create: `implementations/leumitdb/contracts/commands/source/command-inventory.generated.json`
- Create: `implementations/leumitdb/contracts/commands/schemas/command-id.schema.json`
- Create: `implementations/leumitdb/contracts/commands/schemas/command-result.schema.json`
- Create: `implementations/leumitdb/tools/contract-kernel/validate-command-inventory.mjs`
- Create: `implementations/leumitdb/tools/contract-kernel/validate-command-inventory.test.mjs`
- Modify: `implementations/leumitdb/package.json`
- Create/update: `implementations/leumitdb/docs/reports/contracts/commands-evidence.md`

- [x] **Step 1: Write tests for inventory parsing**
  - Extract every markdown table row whose first cell is a backticked `commands.ibmi.*` id.
  - Assert ids include `commands.ibmi.vdb.open`, `commands.ibmi.metadata.import`, `commands.ibmi.graph.saveLayout`.
  - Assert every id has one of classes `shell|preview|apply|operation|job`.

- [x] **Step 2: Generate canonical command id schema from inventory**
  - Write `command-id.schema.json` with enum of canonical ids only.
  - Do not include old ids such as `importMetadata` unless an explicit alias manifest is added later.

- [x] **Step 3: Expand command result schema**
  - Status enum must include `previewed`, `applied`, `rejected`, `operationStarted`.
  - Include optional `operationId`, `jobId`, `snapshotId`, `changedResources`, `focus`, `panel`, `dialog`, `toast`, `issues`.

- [x] **Step 4: Validate current drift**
  - Compare canonical ids to existing [[ApplicationShell/LeumitDB/04-contracts/commands/commands/command-registry.yaml]].
  - Write drift report to `commands-evidence.md` with missing/extra counts.
  - Do not silently alias old ids.

- [x] **Step 5: Wire script**
  - Add `contracts:commands` and include in `contracts:check` if it passes as audit mode.
  - If drift remains, script may support `--audit` for non-failing evidence and `--strict` for future CI gate.

### Task 3: Add SQL-visible L0 import contract pack

**Files:**
- Create: `implementations/leumitdb/contracts/l0-import/contract-pack.json`
- Create: `implementations/leumitdb/contracts/l0-import/schemas/import-scope.schema.json`
- Create: `implementations/leumitdb/contracts/l0-import/schemas/l0-import-result.schema.json`
- Create: `implementations/leumitdb/contracts/l0-import/schemas/l0-relation.schema.json`
- Create: `implementations/leumitdb/contracts/l0-import/schemas/l0-column.schema.json`
- Create: `implementations/leumitdb/contracts/l0-import/schemas/l0-access-path.schema.json`
- Create: `implementations/leumitdb/contracts/l0-import/schemas/l0-relation-dependency.schema.json`
- Create: `implementations/leumitdb/contracts/l0-import/schemas/l0-constraint.schema.json`
- Create: `implementations/leumitdb/contracts/l0-import/schemas/l0-diagnostic.schema.json`
- Create: `implementations/leumitdb/contracts/l0-import/examples/valid/minimal-import-result.json`
- Create: `implementations/leumitdb/contracts/l0-import/examples/invalid/native-public-field.json`
- Create: `implementations/leumitdb/contracts/l0-import/examples/invalid/unbounded-import-scope.json`
- Create/update: `implementations/leumitdb/docs/reports/contracts/l0-import-evidence.md`

- [x] **Step 1: Implement strict schemas**
  - Every schema uses JSON Schema draft 2020-12.
  - Every object uses `additionalProperties: false`.
  - Public L0 fields must be SQL-visible only.
  - Explicitly disallow native/DDS/sample fields via invalid fixtures.

- [x] **Step 2: Model bounded import scope**
  - Required: `connectionProfileId`.
  - Require at least one explicit include selector: `includeLibraries` or `includeRelations`.
  - Include optional `includeRelatedDerivedRelations`, `maxObjects`, `requestedByCommandId`.

- [x] **Step 3: Model import result**
  - Include `importId`, `scope`, `relations`, `accessPaths`, `constraints`, `dependencies`, `diagnostics`, `sourceSummary`.
  - `sourceSummary` may mention QSYS2/JT400 provenance but must not expose raw samples or native public DTO shape.

- [x] **Step 4: Add fixtures**
  - Valid minimal import result passes.
  - Native public field fixture fails.
  - Unbounded import scope fixture fails.

- [x] **Step 5: Verify with contract pack validator**
  - Run: `cd implementations/leumitdb && pnpm run contracts:kernel`.

### Task 4: Add semantic-shell guard extensions for forbidden backend regression modes

**Files:**
- Modify: `implementations/leumitdb/tools/semantic-shell-guard/run.mjs`
- Create/update: `implementations/leumitdb/docs/reports/contracts/backend-semantic-guard-evidence.md`

- [x] **Step 1: Add public L0 forbidden-field scan**
  - Fail if files under `backend/src/main/java` define public DTO fields named `ddsType`, `nativeType`, `recordFormat`, `rawSample`, `decodedSample`, `bidiStringType`, `libraryList`, `jdbcNamingMode` outside explicitly named diagnostics/probe packages.

- [x] **Step 2: Add Avatica no-authoring scan**
  - Fail if Avatica endpoint/controller/service files call repository mutators, DDL authoring methods, or command apply handlers.

- [x] **Step 3: Add profile schema guard**
  - Fail if contract schemas expose forbidden user profile fields: `port`, `libraryList`, `jdbcNamingMode`, `ccsid`, `bidi`, `pool`, `timeout`.

- [x] **Step 4: Verify**
  - Run: `cd implementations/leumitdb && pnpm run check:semantic-shell`.

### Task 5: Add Avatica runtime contract skeleton

**Files:**
- Create: `implementations/leumitdb/contracts/avatica-runtime/contract-pack.json`
- Create: `implementations/leumitdb/contracts/avatica-runtime/schemas/avatica-url-parts.schema.json`
- Create: `implementations/leumitdb/contracts/avatica-runtime/examples/valid/profile-routed-url.json`
- Create: `implementations/leumitdb/contracts/avatica-runtime/examples/invalid/ibmi-credentials-in-url.json`
- Create/update: `implementations/leumitdb/docs/reports/contracts/avatica-runtime-evidence.md`

- [x] **Step 1: Contract URL path**
  - Path must carry `virtualDatabaseId` and `connectionProfileName`.
  - Properties include `serialization=protobuf` and `authentication=BASIC`.

- [x] **Step 2: Contract credential rule**
  - LeumitDB credentials may be passed via BASIC/JDBC client properties.
  - IBM i credentials must not appear in Avatica URL or client props.

- [x] **Step 3: Contract runtime-only rule**
  - Document no DDL authoring and active snapshot visibility only in evidence.

### Task 6: Add frontend/style contract audit skeleton

**Files:**
- Create: `implementations/leumitdb/contracts/frontend-shell/contract-pack.json`
- Create: `implementations/leumitdb/contracts/frontend-shell/rules/frontend-shell-guardrails.md`
- Create: `implementations/leumitdb/contracts/theme-shell/contract-pack.json`
- Create: `implementations/leumitdb/contracts/theme-shell/rules/theme-shell-decisions.md`
- Create/update: `implementations/leumitdb/docs/reports/contracts/frontend-style-evidence.md`

- [x] **Step 1: Record canonical decisions**
  - Density naming decision must be explicit.
  - `status` region removal/deprecation must be explicit.
  - Primitive vocabulary must be centralized.

- [x] **Step 2: List future strict checks**
  - No local command/API DTO shadows.
  - No direct fetch outside generated adapters.
  - No undeclared command buttons.
  - No raw primitive imports outside shell wrappers.
  - No raw React Flow outside graph runtime adapter boundary.

- [x] **Step 3: Keep as audit skeleton until concrete frontend migration begins**
  - Do not rewrite frontend implementation in Wave 1.

---

## Wave 2 — Make gates strict and migrate implementation

## Wave 2 split — 2026-05-22 readiness pass

Wave 2 is split into executable mini-plans in [[ApplicationShell/docs/superpowers/plans/2026-05-22-wave2-execution-readiness-index.md]]. Backend persistence must pass [[ApplicationShell/docs/superpowers/plans/2026-05-22-backend-persistence-decision-checkpoint.md]] before relational removal begins.

- [x] Migrate existing command registry to canonical `commands.ibmi.*` or explicit alias manifest. *(Wave 2A complete: direct canonical migration, no alias manifest.)*
- [ ] Replace handwritten frontend command DTOs with generated command contracts.
- [ ] Replace handwritten API wrappers with generated frontend API client or approved adapters.
- [ ] Add backend generated Java DTOs or documented handwritten adapter exceptions. *(Deferred; backend currently compiles main sources on semantic store but tests are broken on old relational fixtures.)*
- [x] Add SHACL Turtle shapes and semantic validation plan execution before apply mutations. *(Dispatcher executes declared SHACL/Jena validation before registered semantic handler mutation; candidate-delta staging remains follow-up.)*
- [ ] Add ArchUnit-equivalent backend tests for command/apply/preview/Avatica boundaries.
- [ ] Add Semgrep rules for frontend shell violations from the report.
- [ ] Fix style/theme density/status/primitive mismatches.

> **Wave 2A execution note — 2026-05-22:** canonical command registry migration is implemented and verified. Remaining `check:semantic-shell`/Semgrep failures are the expected Wave 2B relational persistence and mutating REST command-runtime blockers.

> **Wave 2B execution note — 2026-05-22:** H2/JPA/Flyway and main-source relational canonical-state imports are removed. Semantic guard passes. Backend test compilation now correctly breaks on old JdbcTemplate/H2/JPA fixtures; this must be repaired by semantic fixture migration, not by reintroducing relational dependencies. Semgrep now blocks only mutating REST endpoints outside command runtime.

> **Jena caveat resolution note — 2026-05-22:** `payloadJson` persistence is removed and guarded against. The remaining semantic work is domain SHACL validation, not opaque storage replacement.

> **Wave 2C execution note — 2026-05-22:** command-runtime semantic validation is wired for `SemanticApplyCommandHandler`s and initial domain shapes exist. Remaining work is routing mutating REST endpoints through commands and adding true candidate-delta staging/tests after relational-era test fixtures are migrated.

> **No-exceptions enforcement note — 2026-05-22:** mutating REST outside command runtime is now enforced by the core Semantic Shell guard as well as Semgrep. The build is expected to break until every mutation path is command-runtime based.

## Wave 3 — Product behavior on top of enforced contracts

- [ ] Implement real IBM i metadata import through direct JT400/QSYS2 into SQL-visible L0 contracts.
- [ ] Implement Calcite/VDB compile snapshots without H2/relational canonical state.
- [ ] Implement Avatica runtime over active snapshots only.
- [ ] Implement shell UI bindings from generated contracts only.
- [ ] Verify restart persistence and no data purge.

## Final verification commands

```bash
cd implementations/leumitdb
pnpm run contracts:check
pnpm run check:semantic-shell
pnpm run lint
pnpm run check
```

Expected end state: contract checks fail only when a real contract invariant is violated; product implementation cannot compile/pass checks while bypassing semantic shell contracts.

---

## Meta-orchestrator update — Wave 2D command ingress migration (2026-05-22 04:49 IDT)

**Scope executed in `implementations/leumitdb`:** all backend mutating HTTP annotations outside `CommandController` were removed or routed through `/api/leumitdb/commands`. This is intentionally breaking for stale REST tests/clients: breakage is evidence that forbidden ingress no longer survives.

### Completed static-enforcement steps

- [x] Added auth-capable command ingress context for servlet request/response.
- [x] Allowed anonymous command ingress only for `login` and `logout` through command runtime.
- [x] Added backend command handlers for session commands: `login`, `logout`.
- [x] Added backend command handlers for admin user mutations: `createUser`, `updateUser`, `deleteUser`.
- [x] Added backend command handlers for connection profile mutations: `createConnectionProfile`, `updateConnectionProfile`, `deleteConnectionProfile`.
- [x] Added backend command handlers for runtime connection operations: `commands.ibmi.connection.test`, `connectConnectionProfile`, `disconnectConnectionProfile`.
- [x] Added backend command handlers for metadata catalog mutations/jobs: `createMetadataSet`, `updateMetadataSet`, `commands.ibmi.metadata.import`.
- [x] Added backend command handlers for VDB mutations/operations: `commands.ibmi.vdb.create`, `saveState`, `commands.ibmi.vdb.validateWorkingState`, `commands.ibmi.vdb.compileSnapshot`.
- [x] Converted access/profile/runtime/catalog/VDB/operation controllers to read-only surfaces.
- [x] Added frontend command transport adapter at `frontend/src/clients/leumitdb/api/commands.ts`.
- [x] Rewired frontend mutation API adapters to command runtime.
- [x] Extended backend command kind enum to accept `operation` and `shell` envelopes.
- [x] Hardened command result panel copying against null values.

### Verification evidence

- [x] `cd implementations/leumitdb && pnpm run lint` passes.
- [x] `cd implementations/leumitdb && pnpm run typecheck` passes.
- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml compile -DskipTests` passes.
- [x] `cd implementations/leumitdb && pnpm run check:semantic-shell` passes.
- [x] `cd implementations/leumitdb && pnpm run check:semgrep` passes.
- [x] `cd implementations/leumitdb && pnpm run contracts:check` passes.

### Known remaining breakage / next dynamic contractor lanes

- [ ] **Backend test migration lane:** old tests still import `JdbcTemplate`, embedded H2, and JPA annotations. They fail at test compile by design after no-relational enforcement. Migrate tests to semantic/Jena repositories and command ingress helpers; do not restore relational dependencies.
- [ ] **Frontend test migration lane:** `apiAdapters.test.ts`, `App.test.tsx`, and `ProductShell.test.tsx` still mock/assert old mutating REST paths. Update mocks to `/api/leumitdb/commands` envelopes and assert command ids/payloads.
- [ ] **E2E helper migration lane:** update `frontend/e2e/product-readiness-helpers.ts` login/logout and mutating setup routes to command runtime.
- [ ] **Candidate graph semantic validation lane:** current handlers declare SHACL plans and dispatcher pre-validates the live graph. This is stricter than old REST ingress but not yet true candidate-graph promotion. Implement candidate graph staging before commit for graph-backed commands.
- [ ] **Session command semantic-gate lane:** login/logout currently implement `SemanticApplyCommandHandler` to satisfy the strict handler rule. Decide whether session commands need a dedicated command interface/rule or a session graph; avoid locking users out on unrelated semantic graph failures.
- [ ] **Operation lifecycle lane:** public operation mutation REST was removed. If external operation lifecycle APIs are still required, add command handlers for operation start/progress/log/succeed/fail; otherwise keep `OperationService` internal and delete stale tests.


---

## Meta-orchestrator update — Wave 2E graph / relationship / SQL surface command backendization (2026-05-22 05:02 IDT)

**Scope executed in `implementations/leumitdb`:** graph editing, relationship editing, and CodeMirror/SQL-view surface actions that were previously only UI/local concepts are now represented as backend command-runtime commands. This does not claim the full rich graph editor or full Jet CodeMirror platform is finished; it closes the command-ingress hole first so future UI work cannot legally bypass backend semantic validation.

### Completed command-runtime implementation

- [x] Added graph command payload/result support.
- [x] Added backend handlers for `commands.ibmi.graph.open`, `commands.ibmi.graph.focusObject`, `commands.ibmi.graph.validate`, `commands.ibmi.graph.autoArrange`, `commands.ibmi.graph.autoArrangeSchema`.
- [x] Added backend handlers for `commands.ibmi.graph.saveLayout` and `commands.ibmi.graph.resetLayout`; layout preferences persist through `SemanticRecordStore` instead of UI-only state.
- [x] Added relationship command payload support.
- [x] Added `L0RelationshipRepository` update/delete/find-by-id operations needed by command handlers.
- [x] Added `L0RelationshipService` validate/update/delete/get operations.
- [x] Added backend handlers for `commands.ibmi.relationship.create`, `commands.ibmi.relationship.update`, `commands.ibmi.relationship.validate`, `commands.ibmi.relationship.delete`, `commands.ibmi.relationship.open`.
- [x] Added SQL-view command payload support.
- [x] Added backend handlers for `commands.ibmi.sqlView.create`, `commands.ibmi.sqlView.save`, `commands.ibmi.sqlView.rename`, `commands.ibmi.sqlView.moveToSchema`, `commands.ibmi.sqlView.delete`.
- [x] Added backend handlers for `commands.ibmi.sqlView.validate`, `commands.ibmi.sqlView.explain`, `commands.ibmi.sqlView.previewQuery`, `commands.ibmi.sqlView.openDefinition`.
- [x] Added frontend command registry entries for graph/relationship/sqlView canonical command ids.
- [x] Replaced VDB editor-surface action ids from legacy local ids (`openL2Graph`, `openL2Sql`, `createL2JoinEdge`, `saveL2Object`, `saveL3SavedQuery`) to canonical `commands.ibmi.*` ids.
- [x] Wired executable frontend surface commands for graph-open, SQL-open-definition, and SQL-save through `/api/leumitdb/commands`.
- [x] Disabled relationship-create when the surface has no selected source/target payload instead of dispatching a knowingly invalid fake command.

### Verification evidence

- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml compile -DskipTests` passes.
- [x] `cd implementations/leumitdb && pnpm run typecheck` passes.
- [x] `cd implementations/leumitdb && pnpm run lint` passes, including shell policy, dependency-cruiser, Semgrep, and semantic-shell guard.

### Explicit remaining gaps, now narrowed to implementation depth rather than command-ingress absence

- [ ] **Jet CodeMirror host lane:** current shell code surface still uses `@uiw/react-codemirror` wrapper and `EditorView.theme`; replace with the spec-level CodeMirror host/provider model.
- [ ] **CodeMirror edit-state lane:** VDB SQL save currently serializes the current VDB model snapshot; the editor `onChange` path must update dirty SQL document state before save can persist live typing.
- [ ] **SQL explain/preview execution lane:** SQL-view `explain` and `previewQuery` are command-runtime handlers now, but still return preview metadata rather than executing through Calcite/Avatica. Implement real explain/preview services.
- [ ] **Graph edit-state lane:** graph open/focus/validate/layout commands exist, but graph edge/node editing must emit selected source/target payloads for relationship create/update/delete.
- [ ] **Candidate graph lane:** graph/relationship/SQL handlers declare SHACL semantic plans; candidate-delta staging before mutation is still required for exact “validate proposed graph before commit” semantics.
- [ ] **Canonical handler coverage guard lane:** add a static guard that every `commands.ibmi.*` command inventory id has either a backend handler or an explicit non-backend rationale. This will intentionally break on still-unimplemented column/schema/source-field/sql-object commands until implemented.

---

## Meta-orchestrator update — Wave 2F CodeMirror and graph host implementation pass (2026-05-22 05:18 IDT)

**Scope executed in `implementations/leumitdb`:** two implementation contractors handled disjoint shell host work while four read-only verification contractors reviewed spec coverage, frontend integration, backend semantic depth, and guardrails. The orchestrator then integrated the app-binding layer so host events are not emitted into the void.

### Completed frontend implementation

- [x] Replaced `@uiw/react-codemirror` wrapper usage in `CodeSurfaceHost` with shell-owned CodeMirror 6 `EditorView` / `EditorState` lifecycle.
- [x] Added CodeMirror compartment-based reconfiguration for language/profile/read-only/placeholder/theme extension changes.
- [x] Enforced read-only through both `EditorState.readOnly` and `EditorView.editable.of(false)`.
- [x] Preserved `code.documentChanged` surface event contract and suppressed echo events during external document synchronization.
- [x] Removed `@uiw/react-codemirror` from frontend dependencies and lockfile.
- [x] Added Semgrep guard `leumitdb.no-uiw-react-codemirror-wrapper` so the wrapper cannot re-enter source.
- [x] Converted `GraphSurfaceHost` default canvas into a controlled React Flow shell host with explicit shell `onChange` events.
- [x] Added graph surface events for `graph.layoutChanged`, `graph.edgeDraftCreated`, `graph.selectionChanged`, and `graph.commandStateChanged`.
- [x] Kept graph semantic persistence out of the host: host emits candidates/events; app/backend commands decide durable changes.
- [x] Preserved graph accessibility list and secondary selection behavior.
- [x] Taught graph projection adapter to respect existing node positions.
- [x] Wired VDB `EditorSurfaceHost` to pass `onChange` and `onSecondarySelect` instead of only `onCommand`.
- [x] Added VDB draft SQL state update for `l2Object.sql` and `l3SavedQuery.sql`, so CodeMirror edits update the command payload model before save dispatch.

### Verification evidence

- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck` passes.
- [x] `cd implementations/leumitdb/frontend && pnpm exec vitest run src/shell/editor-surfaces/editor-surfaces.test.tsx` passes: 11 tests.
- [x] `cd implementations/leumitdb && pnpm run lint` passes, including shell policy, dependency-cruiser, Semgrep, and semantic-shell guard.
- [x] `cd implementations/leumitdb && pnpm run contracts:check` passes.
- [x] `grep -R "@uiw/react-codemirror" frontend/src frontend/package.json pnpm-lock.yaml` returns no matches.

### Verification contractor findings folded into backlog

- [ ] **CodeMirror diagnostics/completion bridge:** direct host exists, but diagnostics/completions are still provider primitives only; add normalized lint/completion bridge and shell panel/result routing.
- [ ] **Unsaved edit protection:** dirty draft state updates now exist for SQL documents, but switching/closing dirty editor documents does not yet warn or offer save-as-draft.
- [ ] **Graph relationship state machine:** graph host emits edge drafts/selections, but VDB app binding still lacks a two-endpoint relationship creation state machine and payload builder.
- [ ] **Graph semantic policy:** schema nodes/dependency edges must explicitly enforce read-only semantic behavior, cross-schema drag revert, and disabled reasons at the command/action layer.
- [ ] **Backend graph/sqlView depth:** graph/sqlView handlers are registered backend commands, but many remain shallow payload echoes or full-model replacement wrappers; implement `GraphService`, action-specific `SqlViewService`, real Calcite explain, and real preview execution.
- [ ] **Candidate graph validation:** current semantic validation remains live-graph prevalidation; build candidate graph/delta, run SHACL against proposed post-command state, then atomically promote or reject.
- [ ] **Graph/sqlView validation graph URI:** graph/sqlView command plans must validate the actual `SemanticGraphs.VDB_WORKING_STATE` or its candidate graph, not stale `urn:leumitdb:graph:vdb`.
- [ ] **Relationship validate semantics:** `commands.ibmi.relationship.validate` must return preview semantics, not applied semantics on an empty issue list.
- [ ] **Canonical handler coverage guard:** add static guard comparing canonical command inventory, Java backend handlers, backend registry, and frontend registry; current tools allow canonical ids to exist with no backend handler.
- [ ] **Enabled command executable guard:** add a typed or scripted guard that every enabled visible command has `run`, and every intentionally unavailable visible command has a non-empty disabled reason before render.

---

## Meta-orchestrator update — Wave 2G backend semantic blocker closure pass (2026-05-22 05:34 IDT)

**Scope executed in `implementations/leumitdb`:** closed the backend blockers left by the CodeMirror/graph host pass using local source references from `materials/repos/codemirror6` and `materials/repos/calcite`. The main hardening move is that canonical commands now have backend ownership and graph-backed semantic mutations are validated inside the Jena write transaction before commit.

### Completed backend implementation / enforcement

- [x] Added transaction-local Jena dataset reuse in `DatasetTransactionTemplate`, allowing command handlers and validation to share one WRITE transaction.
- [x] Changed semantic command validation from pre-validating the old live graph to validating the post-handler candidate state before transaction commit.
- [x] Added rollback semantics for SHACL rejection: if candidate validation fails, the Jena transaction aborts and the command returns rejected issues.
- [x] Added dataset-aware `SemanticCommandValidationService.validate(Dataset, plan)` for candidate-state validation.
- [x] Corrected graph/sqlView/VDB compile semantic validation graph URI to `SemanticGraphs.VDB_WORKING_STATE` instead of stale `urn:leumitdb:graph:vdb`.
- [x] Changed `commands.ibmi.relationship.validate` to preview semantics, not applied semantics, on successful validation.
- [x] Added backend `commands.ibmi.vdb.delete` handler and repository/service delete support.
- [x] Added action-specific `SqlViewService` for create/save/rename/move/delete/open/explain/preview instead of full-model echo wrappers.
- [x] Used Calcite parser/safety path for SQL-view explain and preview validation; unsafe/non-SELECT SQL now becomes a backend rejected command response.
- [x] Left SQL preview execution intentionally non-fake: it returns `validated-not-executed` until Calcite/Avatica runtime execution is implemented.
- [x] Added explicit backend ownership for all 45 canonical `commands.ibmi.*` inventory commands.
- [x] For canonical commands without a semantic mutation service yet, added explicit rejecting backend handlers rather than silent UI mocks or missing handlers.
- [x] Hardened `contracts:check` with `contracts:handler-coverage`, now requiring every canonical inventory command and every frontend-exposed canonical command to have a backend handler.

### Verification evidence

- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml compile -DskipTests` passes.
- [x] `cd implementations/leumitdb && pnpm run contracts:check` passes.
- [x] `cd implementations/leumitdb && pnpm run lint` passes, including shell policy, dependency-cruiser, Semgrep, and semantic-shell guard.
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck` passes.
- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml test` intentionally still fails at test compilation because stale tests import removed relational/JDBC/JPA test dependencies (`JdbcTemplate`, embedded H2, `EnableJpaRepositories`). Do not restore those dependencies; migrate tests to semantic/Jena command-runtime fixtures.

### Remaining explicit blockers after this pass

- [ ] **True isolated candidate graph promotion:** current implementation validates the mutated Jena dataset inside the same WRITE transaction before commit. It rolls back on failure, but it is not yet a separate named candidate graph plus promotion pipeline.
- [ ] **External side-effect rollback:** commands that mutate non-Jena process state inside `SemanticApplyCommandHandler` are not transactionally rolled back by Jena abort. Split those into command types or make their state graph-backed.
- [ ] **Real Calcite/Avatica preview execution:** SQL preview is safety-validated and honest (`validated-not-executed`), but not yet executed through the Calcite/Avatica runtime.
- [ ] **Canonical explicit rejectors:** schema/column/source-field/sql-object/VDB snapshot commands now have backend handlers, but several intentionally reject until their semantic domain services exist. This is acceptable enforcement, not feature completion.
- [ ] **Backend test migration:** migrate or delete stale relational tests. Test compile failure is now the loudest remaining red bar.

---

## Meta-orchestrator update — Wave 2H blocker reduction pass (2026-05-22 06:02 IDT)

**Scope executed in `implementations/leumitdb`:** reduced the remaining backend blockers without restoring relational dependencies or adding fake query behavior.

### Completed now

- [x] Added `SqlViewRuntimeQueryService` that compiles the current working VDB model, resolves the current user's active IBM i runtime connection, opens a Calcite runtime connection, and executes SQL preview through Calcite/JT400.
- [x] Changed `commands.ibmi.sqlView.previewQuery` from `validated-not-executed` to real runtime execution when a valid active runtime connection and compilable VDB working state exist.
- [x] Changed `commands.ibmi.sqlView.explain` to use the Calcite runtime connection with `EXPLAIN PLAN FOR ...` for the working VDB instead of parser-only output.
- [x] Preserved safety gating before execution: `QuerySafetyPolicy` still rejects non-read-only SQL, multiple statements, and unsafe command forms.
- [x] Added `SemanticValidationPlan.notRequired()` for non-graph/session/process side-effect commands.
- [x] Marked login/logout, runtime connection test/connect/disconnect, Avatica server start/stop, and explicit canonical shell stubs as not requiring SHACL, preventing unrelated Jena graph failures from occurring after non-Jena side effects.

### Verification evidence

- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml compile -DskipTests` passes.
- [x] `cd implementations/leumitdb && pnpm run contracts:check` passes.
- [x] `cd implementations/leumitdb && pnpm run lint` passes, including shell policy, dependency-cruiser, Semgrep, and semantic-shell guard.
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck` passes.
- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml test` still fails at test compilation because stale tests import removed relational/JDBC/JPA APIs. This is not fixed by design in this pass; it requires test migration, not dependency restoration.

### Still not honestly finishable as a quick patch

- [ ] **Isolated named candidate graph promotion:** current command validation is still transaction-local post-mutation validation with rollback. It is safe against commit, but not a separate candidate graph/promotion architecture.
- [ ] **Stale test suite migration:** 31 test sources still assume JDBC/H2/JPA scaffolding. They must be migrated to semantic/Jena fixtures and command-runtime ingress. Restoring Spring JDBC/H2 to make them compile would violate the Semantic Shell direction.
- [ ] **Canonical explicit rejector replacement:** some canonical commands still reject explicitly until their semantic domain services exist, especially schema color, column mapping suggestions, source field open, SQL object open, and snapshot activation paths.

---

## Contractor F plan sync — remaining blockers and execution order (2026-05-22 06:18 IDT)

Detailed report: [[ApplicationShell/docs/superpowers/reports/2026-05-22-contract-remediation-plan-sync-report.md]]

**Reviewed against latest commits:** outer vault `6b5e099 docs: record blocker reduction pass`; implementation subrepo `ad04dd0 feat: execute SQL view previews via Calcite`.

### Current gate status

- [x] `cd implementations/leumitdb && pnpm run contracts:check` passes.
- [x] `cd implementations/leumitdb && pnpm run lint` passes, including ESLint, shell policy, dependency-cruiser, Semgrep, and semantic-shell guard.
- [ ] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend test` fails: 6 failures across `apiAdapters.test.ts`, `App.test.tsx`, and `ProductShell.test.tsx` from stale REST/mocking assumptions.
- [ ] `cd implementations/leumitdb && mvn -f backend/pom.xml test -DskipTests=false` fails during test compilation: 52 errors from stale `JdbcTemplate`, embedded H2, and JPA test fixtures.

### Completed blockers now confirmed

- [x] Static command inventory drift is closed: strict inventory reports `0 missing canonical ids, 0 extra registry ids`.
- [x] Canonical backend handler coverage is guarded by `contracts:handler-coverage` and reports `45 canonical ids, 26 frontend-exposed, 60 backend handlers`.
- [x] Mutating REST bypass is closed by Semgrep and `tools/semantic-shell-guard/run.mjs`.
- [x] Main-source relational canonical-state persistence is removed and guarded.
- [x] CodeMirror wrapper bypass is closed: `@uiw/react-codemirror` is absent and guarded by `leumitdb.no-uiw-react-codemirror-wrapper`.
- [x] SQL preview/explain is no longer fake parser-only output; it routes through Calcite runtime execution when a valid active runtime connection and compilable working VDB exist.

### Remaining blockers, ordered

1. [ ] **Backend test migration:** migrate 31 backend test sources and `backend/src/test/resources/application.yml` off JDBC/H2/JPA assumptions. No-fake criteria: do not restore relational dependencies; tests must use semantic/Jena fixtures and command-runtime ingress; close only when `mvn -f backend/pom.xml test` passes with semantic guards still green.
2. [ ] **Frontend unit test/mocks migration:** update `apiAdapters.test.ts`, `App.test.tsx`, and `ProductShell.test.tsx` to mock `/api/leumitdb/commands` envelopes and read-only APIs. No-fake criteria: do not re-add old mutating REST routes; assertions must inspect `commandId`, `kind`, `source`, and payload/result envelopes.
3. [ ] **E2E helper migration:** update `frontend/e2e/product-readiness-helpers.ts` and walking-skeleton route mocks away from old `/api/leumitdb/login` / mutating REST assumptions. No-fake criteria: browser setup must use the same command ingress as production UI.
4. [ ] **Replace explicit canonical rejectors with real services:** schema/column/source-field/sql-object/snapshot commands have honest backend ownership but not full domain behavior. No-fake criteria: no no-op `applied` responses; until implemented, return explicit rejected envelopes.
5. [ ] **Named candidate graph promotion:** current transaction-local post-mutation SHACL rollback is safe but is not a separate candidate named graph/promotion pipeline. No-fake criteria: do not call this complete until proposed state is written to a candidate graph, validated, then atomically promoted.
6. [ ] **Generated frontend/API contract migration:** local adapter DTOs remain in `frontend/src/clients/leumitdb/api/**`. No-fake criteria: remove DTO shadows or add a strict adapter-exception manifest validated by `contracts:check`.
7. [ ] **Style/theme cleanup:** keep after red dynamic gates unless shell policy fails. No-fake criteria: no guard relaxation to make tests pass.

### Recommended next execution

Run one contractor lane at a time in this order: backend test migration → frontend unit test/mocks migration → E2E helper migration → full `pnpm run check` verification → domain-service replacement for explicit rejectors → named candidate graph promotion → generated frontend contract cleanup → style/theme cleanup.

---

## Meta-orchestrator update — CodeMirror/graph command blocker closeout (2026-05-22 07:18 IDT)

**Scope executed in `implementations/leumitdb`:** one-verifier-per-blocker plus continuation verification for backend, frontend, and guardrail lanes. This pass focused on the previously flagged CodeMirror command gap, graph editing command gap, stale VDB semantic graph URI, and canonical `saveState` drift.

### Completed now

- [x] CodeMirror command wiring is implemented and test-protected.
  - [x] `@codemirror/commands` is installed.
  - [x] `CodeSurfaceHost` wires `history()`, `defaultKeymap`, `historyKeymap`, and `indentWithTab` through shell-owned CodeMirror extensions.
  - [x] Added a regression test proving CodeMirror undo/redo are editor-local behavior, not backend shell commands.
- [x] Graph layout command payload uses live graph command state instead of stale model nodes.
  - [x] Graph command-state events now carry serialized live nodes, edges, layout positions, and selection.
  - [x] `commands.ibmi.graph.saveLayout`/`resetLayout`/`validate` payloads now include the live position payload.
  - [x] Added a regression test for moved-node payload serialization.
- [x] `commands.ibmi.relationship.create` no longer becomes falsely executable from mock-style L2 graph nodes.
  - [x] Relationship creation now requires draft edge metadata that can be converted into backend `RelationshipCommandPayload` identity (`sourceObjectId`, `targetObjectId`, `columnPairs`, `kind`, `cardinality`, `status`).
  - [x] Existing L2 graph nodes lack relation/column UUID payloads, so the command remains disabled with an explicit reason rather than dispatching `{}`.
  - [x] Backend relationship payload has Bean Validation on required create fields.
- [x] VDB commands use `SemanticGraphs.VDB_WORKING_STATE` instead of stale `urn:leumitdb:graph:vdb` literals.
  - [x] `CreateVirtualDatabaseCommandHandler` fixed.
  - [x] `SaveVirtualDatabaseModelCommandHandler` fixed.
  - [x] `ValidateVirtualDatabaseCommandHandler` fixed.
- [x] Legacy `saveState` command id was canonicalized to `commands.ibmi.vdb.saveState`.
  - [x] Backend handler command id updated.
  - [x] `CommandContractRegistry` updated.
  - [x] Frontend command registry/action/descriptor path updated.
  - [x] Backend tests updated to dispatch the canonical id.
- [x] Frontend lint regression fixed (`App.test.tsx` unused `init` argument renamed).

### Verification evidence

- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck` passes.
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend exec vitest run --reporter=dot` passes: 17 files / 87 tests.
- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml -Dtest=GraphLayoutCommandHandlerTest,CommandRuntimeApiTest,VirtualDatabaseApiTest test -q` passes.
- [x] `cd implementations/leumitdb && pnpm run contracts:check` passes: 46 canonical ids, 27 frontend-exposed, 60 backend handlers, 2 explicit canonical rejectors.
- [x] `cd implementations/leumitdb && pnpm run check:semantic-shell` passes.
- [x] `cd implementations/leumitdb && pnpm run test:contract-guards` passes: 19/19.
- [x] `cd implementations/leumitdb && pnpm run lint` passes, including ESLint, shell policy, dependency-cruiser, Semgrep, and semantic-shell guard.
- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml test -q` passes; latest surefire reports show zero failures/errors.

### Remaining blockers after this pass

1. [ ] **Frontend invocation-source reachability guard:** handler coverage now proves backend ownership, but still does not prove every inventory `graphToolbar`/`editorToolbar`/`commandMenu` command is reachable or explicitly rejected in the frontend. Add this to `tools/contract-kernel/validate-command-handler-coverage.mjs` and tests.
2. [ ] **Generated frontend/API contract migration:** manual adapter DTO shadows still exist in `frontend/src/clients/leumitdb/api/**`; remove them or add a strict exception manifest validated by `contracts:check`.
3. [ ] **Panel primitives:** panel tabs remain insufficiently interactive/resizable/hideable against shell specs; implement as a separate shell-primitive lane.
4. [ ] **Domain completion for explicit canonical rejectors:** remaining rejectors are honest backend ownership, not feature completion. Replace one cluster at a time with semantic services and SHACL-backed tests.
5. [ ] **True named candidate graph promotion:** current graph validation/rollback is safe, but keep this open until write-to-candidate, validate, and promote semantics are explicit and tested.
6. [ ] **Relationship graph authoring model:** `relationship.create` is now safely disabled when node metadata is insufficient. Full completion requires graph nodes/edges that carry concrete relation and column UUIDs or an explicit relationship editor dialog to collect them.

---

## Meta-orchestrator update — Review repair wave + continuation map (2026-05-22 07:40 IDT)

**Execution model:** 2-3 repair contractors fixed the review findings while 3 continuation contractors reviewed backend semantics, shell/settings/user-management, and generated contract/API lanes. The repair lanes had disjoint ownership: guardrails, backend semantics, and frontend command surfaces.

### Repair wave completed

- [x] **Guardrail contractor:** fixed semantic-shell `@Component` splitting, added adjacent-handler regression tests, hardened command handler coverage against frontend-only canonical drift, duplicate backend handlers, and canonical/local registry confusion.
- [x] **Backend semantic contractor:** fixed compile/activate snapshot graph validation, rejected VDB save envelopes, and graph layout persistence so layout commands no longer persist topology.
- [x] **Frontend command-surface contractor:** fixed preview dispatch, local CodeMirror format handling, and graph relationship draft payload construction from typed endpoint metadata.
- [x] **Orchestrator canonicalization:** promoted `commands.ibmi.vdb.saveState` into the canonical inventory/registry and regenerated command contract artifacts.

### Verification gates passed

- [x] `cd implementations/leumitdb && pnpm run contracts:check`
- [x] `cd implementations/leumitdb && pnpm run test:contract-guards` — 23/23 tests
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck`
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend exec vitest run --reporter=dot` — 17 files / 90 tests
- [x] `cd implementations/leumitdb && pnpm run lint`
- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml test -q`
- [x] `cd implementations/leumitdb && grep -R "Failures: [^0]\|Errors: [^0]" -n backend/target/surefire-reports/*.txt || true` — no matches

### Continuation lanes to execute next

#### Lane D-next — backend semantic depth

- [ ] Align metadata command semantic graph declarations with actual repository writes to `SemanticGraphs.METADATA_IMPORTS`.
- [ ] Extend `SemanticValidationPlan` for multi-graph plans where one command writes/validates multiple semantic graphs.
- [ ] Extend dispatcher/transaction template for multi-target candidate validation.
- [ ] Add SHACL shapes and tests for L0 relation/column/relationship payloads.
- [ ] Add SHACL shapes and tests for metadata input/member records.
- [ ] Add SHACL shapes and tests for published VDB artifact pointers and nested VDB model structure.
- [ ] Add restart/persistence tests proving TDB2-backed semantic state survives server restart.

#### Lane E-next — shell primitives and settings contribution model

- [ ] Implement panel active tab state and click handling.
- [ ] Implement bottom panel hide/show behavior.
- [ ] Implement panel resize handle and persisted height.
- [ ] Add `tabpanel` semantics and keyboard/a11y tests.
- [ ] Replace hardcoded settings content with a settings contribution registry.
- [ ] Keep user management out of product activities; expose it only through the settings contribution model.
- [ ] Add guardrail/tests proving settings tabs are contributions, not activities.

#### Lane F-next — generated contracts/API cleanup

- [ ] Update generated-contract docs and boundary tests.
- [ ] Replace auth/users handwritten DTO shadows with generated types.
- [ ] Replace metadata catalog DTO shadows with generated types.
- [ ] Replace safe connection-profile DTO shadows while preserving documented operation DTO exceptions if needed.
- [ ] Replace VDB snapshot DTO shadows inside API adapters.
- [ ] Add or generate a strict adapter-exception manifest for any remaining local DTOs.
- [ ] Wire exception manifest validation into `contracts:check`.

#### Lane G-next — frontend command reachability hardening

- [ ] Add inventory invocation-source reachability checks for `graphToolbar`, `editorToolbar`, `commandMenu`, and context-menu commands.
- [ ] Fail if an enabled visible command lacks a registered frontend descriptor or backend/shell execution path.
- [ ] Require non-empty disabled reasons for intentionally unavailable visible commands.
- [ ] Add fixtures for enabled executable command, disabled command with reason, and invalid enabled orphan command.

---

## Meta-orchestrator update — Continuation slice completed (2026-05-22 11:30 IDT)

**Execution model:** three additional contractors executed disjoint safe slices after the review-repair wave.

### Completed continuation slices

- [x] **Backend metadata semantic graph alignment**
  - [x] `CreateMetadataSetCommandHandler` validates `SemanticGraphs.METADATA_IMPORTS`.
  - [x] `UpdateMetadataSetCommandHandler` validates `SemanticGraphs.METADATA_IMPORTS`.
  - [x] `ImportMetadataSetCommandHandler` validates `SemanticGraphs.METADATA_IMPORTS`.
  - [x] `MetadataCatalogApiTest` now proves create/update/import reject SHACL-invalid metadata import graph state and roll back candidate transactions.
- [x] **Panel active-tab primitive**
  - [x] `Panel` now owns/selects active tab state.
  - [x] Tab clicks switch content and `aria-selected`.
  - [x] Disabled tabs remain non-interactive.
  - [x] Regression tests cover tab switching and disabled tabs.
- [x] **Frontend API DTO-shadow exception guard**
  - [x] Added `contracts/frontend-api/adapter-exception-manifest.json` documenting remaining DTO shadows.
  - [x] Added `validate-frontend-api-adapter-exceptions.mjs` and tests.
  - [x] `contracts:check` now fails on undocumented frontend API DTO shadows, stale manifest entries, or unknown source contract symbols.

### Verification gates passed after integration

- [x] `cd implementations/leumitdb && pnpm run contracts:check`
- [x] `cd implementations/leumitdb && pnpm run test:contract-guards` — 27/27 tests
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck`
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend exec vitest run --reporter=dot` — 18 files / 92 tests
- [x] `cd implementations/leumitdb && pnpm run lint`
- [x] `cd implementations/leumitdb && mvn -f backend/pom.xml test -q`
- [x] `cd implementations/leumitdb && grep -R "Failures: [^0]\|Errors: [^0]" -n backend/target/surefire-reports/*.txt || true` — no matches

### Remaining next slices

- [ ] Implement panel hide/show, resize handle, persisted height, and full `tabpanel` keyboard/a11y semantics.
- [ ] Migrate documented frontend API DTO shadows to generated contracts, shrinking the exception manifest to zero.
- [ ] Add multi-graph semantic validation plans for commands that truly read/write/validate more than one semantic graph.
- [ ] Deepen SHACL coverage for L0 relation/column/relationship, metadata members/inputs, published VDB artifact pointers, and nested VDB models.
- [ ] Add frontend invocation-source reachability guard for `graphToolbar`, `editorToolbar`, `commandMenu`, and context menus.

---

## Meta-orchestrator update — Panel primitive + generated DTO migration slice (2026-05-22 12:18 IDT)

**Execution model:** local continuation slice, no new contractors. Scope was restricted to shell panel primitive completion and frontend API generated DTO migration.

### Completed now

- [x] **Panel hide/show and resize slice**
  - [x] Added panel collapse/restore toggle.
  - [x] Added panel resize separator with `role="separator"`, keyboard resize support, and ARIA min/max/current values.
  - [x] Added `tabpanel` semantics linking selected tab to active panel body.
  - [x] Removed the empty panel row when no panel tabs/content are contributed by applying `shell-root--withoutPanel`.
  - [x] Added regression tests for tabpanel linkage, collapse/restore, keyboard resize, and no-panel root layout.
- [x] **Generated frontend/API contract migration**
  - [x] Auth adapter now imports generated `CurrentUserView` and `LoginRequest`.
  - [x] User-management adapter now imports generated `UserView`.
  - [x] Metadata catalog adapter now imports generated `MetadataSetView`, `CreateMetadataSetRequest`, and `MetadataSetInputRequest`.
  - [x] Connection profile adapter now imports generated `ConnectionProfileView`, `CreateConnectionProfileRequest`, and `ActiveRuntimeConnectionView`.
  - [x] Virtual database adapter now imports generated `VirtualDatabaseSnapshot` and `CreateVirtualDatabaseRequest`.
  - [x] Adapter exception manifest shrank from 15 documented shadows to 1 documented shadow: `ConnectionTestResult`, retained because operation-progress payloads are richer than the current generated minimal connection-test contract.

### Verification evidence for this slice

- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend exec vitest run src/shell/components/Panel.test.tsx src/shell/workbench/SemanticWorkbench.test.tsx` — 17/17 tests
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend exec vitest run src/clients/leumitdb/api/apiAdapters.test.ts src/clients/leumitdb/contributions/virtual-databases/virtualDatabases.test.ts` — 9/9 tests
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck`
- [x] `cd implementations/leumitdb && pnpm run contracts:frontend-api-adapter-exceptions` — 1 documented shadow
- [x] `cd implementations/leumitdb && pnpm run contracts:check`

### Remaining next slices

- [ ] Either expand generated `ConnectionTestResult` to the real operation-progress result contract or keep the single adapter exception until the backend/frontend operation contract is generated.
- [ ] Add multi-graph semantic validation plans for commands that truly read/write/validate more than one semantic graph.
- [ ] Deepen SHACL coverage for L0 relation/column/relationship, metadata members/inputs, published VDB artifact pointers, and nested VDB models.
- [ ] Add frontend invocation-source reachability guard for `graphToolbar`, `editorToolbar`, `commandMenu`, and context menus.

---

## Meta-orchestrator update — Generated operation-result DTO exception closure (2026-05-22 12:53 IDT)

**Execution model:** local continuation slice to remove the final frontend API DTO-shadow exception.

### Completed now

- [x] **Generated connection operation result contract expanded**
  - [x] Added generated `ConnectionCheckStatus`, `ConnectionCheckAction`, `ConnectionCheckStep`, `ConnectionCheckLogEntry`, `ConnectionCheckResult`, and `ConnectionTestResult` to `contracts/frontend-api/source/frontend-api.contract.ts`.
  - [x] Regenerated `frontend/src/generated/contracts/leumitdb/index.ts`.
- [x] **Adapter DTO shadow removed**
  - [x] `frontend/src/clients/leumitdb/api/connectionProfiles.ts` now imports/re-exports generated connection operation result types.
  - [x] `contracts/frontend-api/adapter-exception-manifest.json` now contains zero exceptions.
  - [x] Frontend API adapter exception validation reports 0 documented shadows.

### Verification evidence for this slice

- [x] `cd implementations/leumitdb && pnpm run contracts:frontend-api-adapter-exceptions` — 0 documented shadows.
- [x] `cd implementations/leumitdb && pnpm --filter @leumitdb/frontend typecheck`.

### Remaining next slices

- [ ] Replace the 19 frontend reachability exceptions one surface at a time by contributing real shell/editor/graph/command-menu commands with executable bindings or specific disabled-state builders.
- [ ] Add multi-graph semantic validation plans for commands that truly read/write/validate more than one semantic graph.
- [ ] Deepen SHACL coverage for L0 relation/column/relationship, metadata members/inputs, published VDB artifact pointers, and nested VDB models.

---

## Meta-orchestrator update — Frontend invocation-source reachability guard slice (2026-05-22 12:45 IDT)

**Execution model:** local continuation slice focused on Lane G-next static enforcement. This converts another expensive-to-detect frontend shell failure mode into a contract-kernel gate.

### Completed now

- [x] **Guarded visible invocation-source enforcement**
  - [x] `tools/contract-kernel/validate-command-handler-coverage.mjs` now parses inventory command rows, including invocation sources.
  - [x] Guarded sources are `graphToolbar`, `editorToolbar`, `commandMenu`, `treeContextMenu`, `graphContextMenu`, and `editorContextMenu`.
  - [x] Any `commands.ibmi.*` inventory row on a guarded visible source must now be frontend-registered or explicitly disabled in `contracts/commands/frontend-reachability-exceptions.json`.
  - [x] Exceptions must be non-stale, source-matched to the inventory row, and include both a technical reason and user-facing `disabledReason`.
  - [x] Handler coverage output now reports frontend reachability exception count.
- [x] **Explicit-disabled manifest added**
  - [x] Added `contracts/commands/frontend-reachability-exceptions.json` with the current 19 known not-yet-contributed visible frontend commands.
  - [x] Added `contracts/commands/schemas/frontend-reachability-exceptions.schema.json` and included both files in the command contract pack.
  - [x] Regenerated command contract artifacts/evidence so strict command checks stay reproducible.
- [x] **Regression tests added**
  - [x] Missing guarded frontend reachability now fails contract-guard tests.
  - [x] Complete explicit-disabled reachability exceptions pass contract-guard tests.

### Verification evidence for this slice

- [x] `cd implementations/leumitdb && pnpm run test:contract-guards` — 29/29 tests.
- [x] `cd implementations/leumitdb && pnpm run contracts:check` — handler coverage reports 46 canonical ids, 27 frontend-exposed ids, 60 backend handlers, 2 explicit canonical rejectors, and 19 frontend reachability exceptions.

### Remaining next slices

- [ ] Replace the 19 frontend reachability exceptions one surface at a time by contributing real shell/editor/graph/command-menu commands with executable bindings or specific disabled-state builders.
- [ ] Either expand generated `ConnectionTestResult` to the real operation-progress result contract or keep the single adapter exception until the backend/frontend operation contract is generated.
- [ ] Add multi-graph semantic validation plans for commands that truly read/write/validate more than one semantic graph.
- [ ] Deepen SHACL coverage for L0 relation/column/relationship, metadata members/inputs, published VDB artifact pointers, and nested VDB models.
