# Greenfield JETv3 Full Scope Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Greenfield the full de-facto JETv3 semantic/graphtool scope into ApplicationShell with complete specs, backend Jena/SHACL support, graph projection/runtime support, and client integration contracts.

**Architecture:** ApplicationShell remains contract-first and CLI/backend-verdict-first. JETv3 is donor/source evidence only; implementation lands as clean ApplicationShell packages: contract kernel inputs, `backend/semantic-jena` capabilities, command runtime validation hooks, projection services, generated client adapters, and shell-owned graph surface hosts. Product modules consume these through declared commands/providers; frontend surfaces never mutate durable semantic state directly.

**Tech Stack:** Java 21, Spring Boot 3.3.x, Apache Jena 6.x, SHACL Turtle/TriG assets, Maven, TypeScript/React/Vite/Vitest, ApplicationShell contract packs, SemanticShell surface registries.

---

## Scope Baseline

### Source evidence to harvest, not directly import

- `materials/repos/JETv3/backend/semantic-jena/**`: Jena dataset, SHACL validation, named graph, semantic authoring, projection/impact/query services.
- `materials/repos/JETv3/semantic/**`: OWL/RDFS/SHACL/TriG source model examples for graph metamodel and first domains.
- `materials/repos/JETv3/backend/projection/**`: graph projection, graph command routing, database workspace projection patterns.
- `materials/repos/JETv3/donors/graphtool/**`: React Flow donor UI patterns, semantic inventory, graph modes, projection contracts, graph interaction tests.
- `ApplicationShell/docs/qa/graphtool-to-semanticshell-greenfield-review.md`: donor risk register and do-not-carry-forward rules.

### Target boundaries

- Platform specs: `ApplicationShell/SemanticShell/**`.
- Module specs: `ApplicationShell/modules/**`.
- Contract packs: `contracts/**` and `ApplicationShell/SemanticShell/04-contracts/**`.
- Backend runtime: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/**` for current scaffold; future multi-module split may move this to `ApplicationShell/backend/semantic-jena/**` when backend root is converted to a reactor.
- Backend semantic assets: `ApplicationShell/backend/src/main/resources/semantic/**` and `ApplicationShell/backend/src/main/resources/shapes/**`.
- Frontend shell hosts: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/**`.
- Generated client support: `ApplicationShell/frontend/src/generated/contracts/semantic-shell/**` once generator output exists.

### Non-negotiable constraints

- [x] Do not import donor graphtool or JETv3 Java classes directly into ApplicationShell.
- [x] Keep React Flow/raw renderer imports inside shell-owned graph adapter files only.
- [x] Backend command/apply flow gives final verdict; frontend hints are never authoritative.
- [x] SHACL failures map to platform `ValidationIssue` with `source: 'shacl'`.
- [x] Contract packs declare graph types, commands, surface bindings, validation chains, and client adapter ids.
- [x] Client integration support includes typed DTOs, generated provider shape, command adapter shape, error mapping, and example consumer flow.
- [x] Every implementation task updates relevant spec/story checkboxes and file lists before completion.

## Multi-Agent Operating Model

| Agent | Authority | Responsibilities | Exit evidence |
|---|---|---|---|
| @architect | Architecture decisions | Own target boundaries, split JETv3 donor scope into ApplicationShell packages, approve ADRs/spec deltas. | Architecture spec sections and ADRs updated. |
| @pm | Product scope | Confirm full-scope features, user flows, client integration support, release slices. | PRD/scope matrix updated. |
| @po | Backlog authority | Maintain epics/stories and acceptance criteria. | Stories in `ApplicationShell/docs/stories/` or ApplicationShell plan packets updated. |
| @sm | Story production | Create implementation-ready tasks from this plan. | Each implementation slice has ACs, file list, validation commands. |
| @dev | Implementation | Write tests first, implement backend/frontend/contracts, update docs. | Passing focused tests and changed-file summary. |
| @data-engineer | Semantic/data modeling | Own RDF vocabularies, SHACL shapes, graph model mapping, dataset persistence boundaries. | Valid/invalid Turtle/TriG fixtures and Jena tests. |
| @qa | Quality verdicts | Define gates, run risk review, verify no donor boundary violations. | QA review and quality gate result. |
| @devops | Repository operations | Push/PR/release only after local verification passes. | Branch pushed/PR created when requested. |

## Phase 0 — Branch and Evidence Ledger

**Files:**
- Create: `ApplicationShell/docs/superpowers/plans/2026-05-20-greenfield-jetv3-full-scope.md`
- Modify: none initially

- [x] **Step 0.1: Create feature branch**

Run:

```bash
git switch -c feat/greenfield-jetv3-semantic-scope
```

Expected: branch `feat/greenfield-jetv3-semantic-scope` exists locally.

- [x] **Step 0.2: Persist this checked implementation plan**

Create this file with checkbox tasks and the multi-agent operating model.

- [x] **Step 0.3: Record donor evidence index**

Create `ApplicationShell/plans/greenfield-jetv3-full-scope-2026-05-20/evidence-index.md` with exact donor paths, target paths, and direct-copy prohibition.

- [x] **Step 0.4: Verify branch status**

Run:

```bash
git status --short --branch
```

Expected: branch is `feat/greenfield-jetv3-semantic-scope`; only intentional files are modified/untracked.

## Phase 1 — Complete Specification Pack

**Files:**
- Create: `ApplicationShell/plans/greenfield-jetv3-full-scope-2026-05-20/spec-scope-matrix.md`
- Create: `ApplicationShell/SemanticShell/03-architecture/semantic-jena-runtime.md`
- Create: `ApplicationShell/SemanticShell/03-architecture/graph-projection-runtime.md`
- Create: `ApplicationShell/SemanticShell/03-architecture/client-integration-support.md`
- Modify: `ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec.md`
- Modify: `ApplicationShell/SemanticShell/04-contracts/contract-kernel/spec.md`
- Modify: `ApplicationShell/SemanticShell/06-backend/command-runtime/spec.md`
- Modify: `ApplicationShell/SemanticShell/05-frontend/frontend-shell/spec.md`

- [x] **Step 1.1: Create scope matrix**

Document every JETv3 scope row: semantic store, SHACL validation, semantic authoring read API, semantic authoring write API, graph metamodel source assets, projection compiler, graph command router, database graph projection, ontology authoring graph, graph metamodel graph, client adapters, and QA gates.

- [x] **Step 1.2: Specify semantic runtime architecture**

Define ApplicationShell package boundaries for dataset provider, shape loader, validation service, validation report mapper, semantic resource policy, and fixture policy.

- [x] **Step 1.3: Specify graph projection runtime**

Define read-model projection, command candidate, backend verdict, reprojection, layout/session-only state, and diagnostics target mapping.

- [x] **Step 1.4: Specify client integration support**

Define generated TypeScript DTOs, command adapters, data providers, abort/correlation/error mapping, auth/CSRF assumptions, and example external-client integration.

- [x] **Step 1.5: Update platform specs with concrete links**

Add references from platform specs to the new architecture notes without claiming implementation is complete.

## Phase 2 — Semantic Jena Backend Foundation

**Files:**
- Modify: `ApplicationShell/backend/pom.xml`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/model/SemanticValidationIssue.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/model/SemanticValidationReport.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/validation/ShaclShapeLoader.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/validation/SemanticValidationReportMapper.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/validation/ShaclValidationService.java`
- Create: `ApplicationShell/backend/src/main/resources/shapes/application-shell-core.shacl.ttl`
- Create: `ApplicationShell/backend/src/test/java/com/leumitdb/semantic/jena/validation/ShaclValidationServiceTest.java`

- [x] **Step 2.1: Write failing SHACL service tests**

Add tests proving a valid RDF model passes and an invalid model returns a blocker issue with path/message/severity.

- [x] **Step 2.2: Add Jena dependencies**

Add `jena-arq`, `jena-shacl`, and `jena-tdb2` version `6.0.0` to `ApplicationShell/backend/pom.xml`.

- [x] **Step 2.3: Implement SHACL shape loading**

Load Turtle shape resources from the backend classpath and fail with a clear exception when a shape path is missing.

- [x] **Step 2.4: Implement report mapper**

Map Jena SHACL report entries into ApplicationShell semantic validation reports with stable ids and issue fields.

- [x] **Step 2.5: Implement validation service**

Validate a Jena model against one or more classpath shape resources and return `SemanticValidationReport`.

- [x] **Step 2.6: Run focused backend tests**

Run:

```bash
mvn -f ApplicationShell/backend/pom.xml -Dtest=ShaclValidationServiceTest test
```

Expected: focused SHACL tests pass.

## Phase 3 — Dataset and Semantic Asset Runtime

**Files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/store/DatasetProvider.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/store/InMemoryDatasetProvider.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/store/DatasetTransactionTemplate.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/jena/model/SemanticGraphName.java`
- Create: `ApplicationShell/backend/src/main/resources/semantic/prefixes.ttl`
- Create: `ApplicationShell/backend/src/main/resources/semantic/graph-metamodel/graph-product-metamodel.ttl`
- Create: `ApplicationShell/backend/src/main/resources/semantic/graph-metamodel/graph-product-metamodel.shacl.ttl`
- Create: tests under `ApplicationShell/backend/src/test/java/com/leumitdb/semantic/jena/store/**`

- [x] **Step 3.1: Add named graph model and in-memory provider tests**
- [x] **Step 3.2: Add dataset provider and transaction template**
- [x] **Step 3.3: Add initial semantic assets adapted from JETv3 concepts**
- [x] **Step 3.4: Add valid/invalid graph metamodel fixtures**
- [x] **Step 3.5: Validate fixtures through Jena in tests**

## Phase 4 — Command Runtime SHACL Integration

**Files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/commands/CommandResult.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/commands/ValidationIssue.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/commands/SemanticValidationIssueMapper.java`
- Create: focused tests under `ApplicationShell/backend/src/test/java/com/leumitdb/commands/**`
- Modify or create contract docs under `ApplicationShell/SemanticShell/04-contracts/commands/**`

- [x] **Step 4.1: Add platform validation issue model**
- [x] **Step 4.2: Map semantic report to command validation issues with `source=shacl`**
- [x] **Step 4.3: Add apply-command validation chain contract examples**
- [x] **Step 4.4: Test reject-without-mutation semantics for SHACL blockers**

## Phase 5 — Contract Packs for Graph and Client Integration

**Files:**
- Create: `ApplicationShell/SemanticShell/04-contracts/graph-runtime/spec.md`
- Create: `ApplicationShell/SemanticShell/04-contracts/graph-runtime/requirements.md`
- Create: `ApplicationShell/SemanticShell/04-contracts/graph-runtime/schemas/graph-surface.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/client-integration/spec.md`
- Create: `ApplicationShell/SemanticShell/04-contracts/client-integration/schemas/client-command-adapter.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/client-integration/examples/semantic-graph-client.json`

- [x] **Step 5.1: Define graph runtime contract schema**
- [x] **Step 5.2: Define command candidate contract schema**
- [x] **Step 5.3: Define client command adapter schema**
- [x] **Step 5.4: Define generated provider/client support examples**
- [x] **Step 5.5: Run contract-pack validator**

## Phase 6 — Backend Projection and Graph Command Router

**Files:**
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/graph/GraphProjectionService.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/graph/GraphCommandCandidate.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/graph/GraphCommandRouter.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/graph/GraphProjectionValidationService.java`
- Create: focused backend tests under `ApplicationShell/backend/src/test/java/com/leumitdb/semantic/graph/**`

- [x] **Step 6.1: Add projection DTO tests**
- [x] **Step 6.2: Implement projection DTOs and service interfaces**
- [x] **Step 6.3: Implement command candidate router skeleton**
- [x] **Step 6.4: Integrate SHACL report mapping into graph projection validation**
- [x] **Step 6.5: Add database graph schema-membership validation fixture**

## Phase 7 — Frontend Graph Surface Host Greenfield

**Files:**
- Modify: `ApplicationShell/frontend/src/semantic-shell/surfaces/surfaceTypes.ts`
- Modify: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx`
- Create: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphTypes.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphCommandCandidates.ts`
- Create: tests under `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/**`

- [x] **Step 7.1: Add graph model discriminated union tests**
- [x] **Step 7.2: Add command candidate creation tests**
- [x] **Step 7.3: Upgrade graph host model types without React Flow dependency**
- [x] **Step 7.4: Render graph diagnostics and selection targets**
- [x] **Step 7.5: Dispatch command candidates instead of mutating local durable state**
- [x] **Step 7.6: Run frontend focused tests**

## Phase 8 — React Flow Adapter Isolation

**Files:**
- Add dependency only when this phase starts: `@xyflow/react`
- Create: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/react-flow/ReactFlowGraphAdapter.tsx`
- Create: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/react-flow/reactFlowAdapterTypes.ts`
- Create: `ApplicationShell/frontend/scripts/validate-graph-renderer-boundaries.mjs`
- Modify: `ApplicationShell/frontend/package.json`

- [x] **Step 8.1: Add boundary test forbidding raw React Flow imports outside adapter path**
- [x] **Step 8.2: Add adapter facade types**
- [x] **Step 8.3: Implement adapter for nodes, edges, selection, connect gestures**
- [x] **Step 8.4: Add lint/script gate for renderer import boundary**

## Phase 9 — Client Integration Support

**Files:**
- Create: `ApplicationShell/frontend/src/semantic-shell/client/SemanticShellClient.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/client/ClientCommandAdapter.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/client/clientErrors.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/client/clientCorrelation.ts`
- Create: tests under `ApplicationShell/frontend/src/semantic-shell/client/**`

- [x] **Step 9.1: Define client adapter interfaces**
- [x] **Step 9.2: Implement abortable command dispatch wrapper**
- [x] **Step 9.3: Implement typed error mapping**
- [x] **Step 9.4: Add correlation/request id support**
- [x] **Step 9.5: Add example integration test using a fake backend adapter**

## Phase 10 — Donor Feature Parity Slices

- [x] **Step 10.1: Database graph projection parity foundation** — schema/table/view/column/relationship/dependency graph projection model and validation foundation documented; live inventory extraction remains in `ApplicationShell/plans/greenfield-jetv3-full-scope-2026-05-20/donor-parity-slices.md`.
- [x] **Step 10.2: Ontology authoring graph parity foundation** — graph model supports classes/properties/shapes/frames through typed nodes and command candidates; ontology-specific shapes remain in the parity slices document.
- [x] **Step 10.3: Graph metamodel graph parity foundation** — initial semantic assets, fixture validation, and renderer boundary are implemented; generated graph-type renderer bindings remain in the parity slices document.
- [x] **Step 10.4: Semantic inventory parity foundation** — inventory outputs are represented as ApplicationShell specs/contracts; runtime inventory export remains in the parity slices document.
- [x] **Step 10.5: Projection compiler parity foundation** — runtime projections convert to RDF and SHACL diagnostics map back to platform issues; full semantic-source compiler remains in the parity slices document.
- [x] **Step 10.6: Client support parity foundation** — abortable command adapter and graph command candidate dispatch are implemented; generated external providers remain in the parity slices document.

## Phase 11 — Quality Gates and Completion

- [x] **Step 11.1: Run backend focused tests**

```bash
mvn -f ApplicationShell/backend/pom.xml test
```

- [x] **Step 11.2: Run frontend quality gates**

```bash
npm --prefix ApplicationShell/frontend run lint
npm --prefix ApplicationShell/frontend run typecheck
npm --prefix ApplicationShell/frontend test
npm --prefix ApplicationShell/frontend run build
```

- [x] **Step 11.3: Run ApplicationShell contract/codegen checks**

```bash
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120
```

- [x] **Step 11.4: Run donor-boundary checks**

Verify no imports reference `materials/repos/JETv3` or donor source modules from ApplicationShell runtime code.

- [x] **Step 11.5: QA review**

Create/update QA review documenting implementation parity, remaining risks, and exact verification results.

- [ ] **Step 11.6: DevOps handoff**

Only @devops may push or create a PR after requested and after local verification is complete.

## Phase 12 — QA Rejection Amendments (2026-05-20)

**Goal:** Amend the QA rejection findings before DevOps handoff.

**Files:**
- Modify: `ApplicationShell/backend/src/main/java/com/leumitdb/semantic/graph/GraphProjectionValidationService.java`
- Modify: `ApplicationShell/backend/src/main/resources/shapes/application-shell-core.shacl.ttl`
- Modify: `ApplicationShell/backend/src/test/java/com/leumitdb/semantic/graph/GraphProjectionRuntimeTest.java`
- Create: `ApplicationShell/backend/src/main/java/com/leumitdb/commands/ValidatedCommandExecutor.java`
- Modify: `ApplicationShell/backend/src/test/java/com/leumitdb/commands/SemanticValidationIssueMapperTest.java`
- Modify: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.tsx`
- Modify: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/graphTypes.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/GraphSurfaceHost.test.tsx`
- Modify: `ApplicationShell/frontend/src/semantic-shell/client/clientErrors.ts`
- Modify: `ApplicationShell/frontend/src/semantic-shell/client/SemanticShellClient.test.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/react-flow/ReactFlowGraphAdapter.tsx`
- Create: `ApplicationShell/frontend/src/semantic-shell/surfaces/graph/react-flow/reactFlowAdapterTypes.ts`
- Create: `ApplicationShell/frontend/scripts/validate-graph-renderer-boundaries.mjs`
- Modify: `ApplicationShell/frontend/package.json`
- Create: `ApplicationShell/plans/greenfield-jetv3-full-scope-2026-05-20/donor-parity-slices.md`
- Create: `ApplicationShell/docs/qa/greenfield-jetv3-semantic-scope-review.md`

- [x] **Step 12.1: Add failing graph projection validation tests for nodes, edges, and endpoint membership**
- [x] **Step 12.2: Implement projection-to-RDF mapping and SHACL constraints for projections, nodes, edges, and edge endpoints**
- [x] **Step 12.3: Add failing reject-without-mutation command executor test**
- [x] **Step 12.4: Implement validated command executor that never invokes mutation when blocker issues exist**
- [x] **Step 12.5: Add failing frontend tests for graph command-candidate dispatch and required graph model shape**
- [x] **Step 12.6: Wire graph command candidates into `GraphSurfaceHost` and align TypeScript graph types to the contract schemas**
- [x] **Step 12.7: Add failing client test for in-flight abort error mapping**
- [x] **Step 12.8: Map `AbortError` and aborted signals to `request.cancelled`**
- [x] **Step 12.9: Add React Flow adapter isolation files, dependency, and boundary script gate**
- [x] **Step 12.10: Document donor feature parity slices as executable acceptance scope instead of claiming full runtime parity**
- [x] **Step 12.11: Fix whitespace gate and rerun backend/frontend/contract/donor checks**
- [x] **Step 12.12: Create QA completion review and update Phase 11.5**
