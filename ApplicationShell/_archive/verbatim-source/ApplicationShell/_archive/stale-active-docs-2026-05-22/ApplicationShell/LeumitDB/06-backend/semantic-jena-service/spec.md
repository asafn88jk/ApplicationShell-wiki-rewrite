---
id: leumitdb-backend-semantic-jena-service
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/06-backend/backend-root.md
  - ApplicationShell/LeumitDB/06-backend/exact-backend-architecture/spec.md
  - ApplicationShell/LeumitDB/06-backend/validation/spec.md
  - ApplicationShell/LeumitDB/04-contracts/validation-issues/spec.md
  - ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-virtual-database.shacl.ttl
  - ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-sql-object.shacl.ttl
  - ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-field.shacl.ttl
  - ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-relationship.shacl.ttl
  - ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-proposal.shacl.ttl
testingDeps:
  - ApplicationShell/backend Maven scaffold exists
  - Jena 6.0.0 dependencies are resolved locally
  - validation fixture pack is available
---

# Semantic Jena Service

`com.leumitdb.jena` owns LeumitDB semantic graph projection and SHACL execution. It does not serve SQL clients and it does not persist product data outside the backend repositories named by the model specs.

## Runtime graph names

Use these exact Jena named model names when constructing the in-process dataset:

| Named model | Contents | Writer |
|---|---|---|
| `graph:leumitdb:model` | Accepted virtual database authoring facts, SQL object facts, field mapping facts, and relationship facts. | `LeumitSemanticService.writeAcceptedModel(...)` |
| `graph:leumitdb:imported` | Imported L0 metadata facts, metadata set membership references, diagnostics, key tuples, constraints, and dependency edges. | `LeumitSemanticService.writeImportedMetadata(...)` |
| `graph:leumitdb:proposals` | Pending proposed change group facts awaiting preview/apply/discard. | `LeumitSemanticService.writePendingProposals(...)` |
| `graph:leumitdb:validation` | Optional validation report model for diagnostics. This graph is rebuilt per validation request and is not a saved authoring store. | `LeumitDbValidationService` |

Initial implementation uses an in-memory transactional dataset for command-scoped validation. If the implementation later enables persisted graph diagnostics, it may use TDB2 only for diagnostics/cache data, never as the primary saved product store.

## Jena classes verified for this packet

These package/class names and method seams were locally verified against Jena `6.0.0` jars on 2026-05-18 with `javap`. The backend itself is not scaffolded yet, so Spring bean class names below are planned local implementation names.

| Jena package/class | Verified method seam | LeumitDB use |
|---|---|---|
| `org.apache.jena.query.DatasetFactory` | `createTxnMem()` | Create command-scoped in-memory dataset. |
| `org.apache.jena.query.Dataset` | `addNamedModel(String, Model)`, `replaceNamedModel(String, Model)`, `getNamedModel(String)`, `begin(ReadWrite)`, `commit()`, `abort()`, `end()` | Manage named graph models and transaction boundaries. |
| `org.apache.jena.rdf.model.ModelFactory` | `createDefaultModel()` | Build projection and shape models. |
| `org.apache.jena.riot.RDFDataMgr` | `read(Model, InputStream, Lang)` | Load packaged Turtle SHACL resources. |
| `org.apache.jena.riot.Lang` | `TURTLE` enum constant is required by `RDFDataMgr.read(...)`. | Shape file parsing. |
| `org.apache.jena.shacl.Shapes` | `parse(Model)` | Parse loaded SHACL models into executable shapes. |
| `org.apache.jena.shacl.ShaclValidator` | `get()`, `validate(Shapes, Graph)`, `validate(Shapes, Graph, Node)` | Run full graph validation or focused validation. |
| `org.apache.jena.shacl.ValidationReport` | `conforms()`, `getEntries()`, `getModel()`, `getGraph()` | Decide pass/fail and read report entries. |
| `org.apache.jena.shacl.validation.ReportEntry` | `focusNode()`, `resultPath()`, `source()`, `sourceConstraint()`, `sourceConstraintComponent()`, `message()`, `severity()` | Map SHACL findings into LeumitDB validation issues. |
| `org.apache.jena.tdb2.TDB2Factory` | `createDataset()`, `connectDataset(String)` | Optional diagnostics dataset only; not required for v1 command validation. |

## Local Spring classes

| Target class | Package | Responsibility |
|---|---|---|
| `LeumitDbDatasetFactory` | `com.leumitdb.jena` | Creates the command-scoped `Dataset`, installs named models, and exposes helper methods for graph replacement. |
| `LeumitGraphVocabulary` | `com.leumitdb.jena` | Holds local RDF property/class IRIs used by projection and mapping. |
| `LeumitGraphProjector` | `com.leumitdb.jena` | Projects persisted backend DTO/domain models into RDF facts with UI routing facts. |
| `LeumitShaclShapeLoader` | `com.leumitdb.jena` | Loads and parses the packaged SHACL files into one `Shapes` instance. |
| `LeumitSemanticService` | `com.leumitdb.jena` | Coordinates model/imported/proposal graph writes and invokes SHACL validation. |
| `LeumitValidationIssueMapper` | `com.leumitdb.validation` | Converts `ValidationReport` and product-rule findings into validation issue DTOs. |
| `LeumitDbValidationService` | `com.leumitdb.validation` | Public validation boundary used by command handlers and compile/publish services. |

## Required SHACL rule files

Package these files under `ApplicationShell/backend/src/main/resources/leumitdb/shapes/` with the same filenames. Spec resources are the source packet:

- [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-virtual-database.shacl.ttl]]
- [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-sql-object.shacl.ttl]]
- [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-field.shacl.ttl]]
- [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-relationship.shacl.ttl]]
- [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-proposal.shacl.ttl]]

Every property shape must carry LeumitDB mapping metadata:

```text
lrule:issueCode  -> leumitdb.validation.* code
lrule:targetKind -> one validation target kind
lrule:activityId -> owning activity id when static
```

When a rule can route to a form/table/panel directly, the shape also declares `lrule:formId`, `lrule:fieldId`, `lrule:tableId`, `lrule:columnId`, or `lrule:panelId`. Dynamic fields such as `objectId`, `rowId`, `edgeId`, `nodeId`, and source ranges come from the focus node projection.

## Validation execution

```text
LeumitDbValidationService.validate(request)
  -> load saved backend state through repositories
  -> LeumitGraphProjector creates model/imported/proposals models
  -> LeumitDbDatasetFactory installs named models
  -> LeumitShaclShapeLoader loads and parses packaged shapes
  -> ShaclValidator.get().validate(shapes, unionGraphOrModelGraph)
  -> LeumitValidationIssueMapper maps report entries
  -> merge product-rule issues
  -> return ValidationOutcome
```

The validation graph for SHACL is the union of `model`, `imported`, and `proposals` facts required by the current request. The implementation may build that union as a temporary `Model` for v1 rather than relying on Jena union dataset semantics.

## Validation report to issue mapping

| SHACL/report field | Mapping rule |
|---|---|
| `ValidationReport.conforms()` | `true` means no SHACL issues; `false` means command validation must inspect entries. |
| `ValidationReport.getEntries()` | Iterate every `ReportEntry`; do not parse human-readable report text as the primary mechanism. |
| `ReportEntry.severity()` | `sh:Violation` -> `error`; `sh:Warning` -> `warning`; `sh:Info` -> `info`. Unknown severity maps to `error` and adds a safe diagnostic log line. |
| `ReportEntry.message()` | User message. If blank, read `sh:resultMessage` from `ValidationReport.getModel()`. If still blank, use a generic safe message from the issue code. |
| `ReportEntry.focusNode()` | Lookup the projected focus facts for LeumitDB ids and UI routing fields. |
| `ReportEntry.resultPath()` | Use with shape metadata to choose field/table/code target refinement. |
| `ReportEntry.source()` / `sourceConstraint()` | Lookup `lrule:issueCode` and `lrule:targetKind` from the shape/resource node. |
| Report RDF model | Use only to supplement fields above; do not return raw graph nodes to frontend command results. |

Mapping precedence:

1. Shape metadata `lrule:issueCode` and `lrule:targetKind`.
2. Focus node UI facts written by `LeumitGraphProjector`.
3. Result path fallback table in [[ApplicationShell/LeumitDB/06-backend/validation/spec.md]].
4. Final fallback `leumitdb.validation.unmappedShaclFinding` with a `panelRow` target and a verification-gap diagnostic.

## Verification gaps

- The exact LeumitDB RDF vocabulary class has not been locally compiled because `ApplicationShell/backend` is still empty.
- Jena class and method seams above are locally verified for Jena `6.0.0`; Maven dependency resolution inside the backend build remains to be verified once the backend scaffold exists.
- The operation event transport for streaming validation/compile logs is still owned by the command runtime packet; this service only emits events through the injected operation emitter interface.

## Purpose

Define backend behavior for Semantic Jena Service.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/validation-issues]]
- [[ApplicationShell/LeumitDB/04-contracts/commands]]
- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]

## UI behavior

- Backend behavior is surfaced through command results, validation issues, operation events, and query responses.
- Backend code does not directly render UI.
- UI receives disabled states, errors, refresh hints, and result routing through contracts.

## Failure behavior

- Validation failure returns structured issues and does not save partial changes.
- Unavailable dependency returns a typed error and operation log entry when running under OperationDialog.
- Unexpected exception returns a safe user message plus diagnostic log line without secrets.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Backend check: packaged SHACL files load with `RDFDataMgr`, parse with `Shapes.parse`, and run through `ShaclValidator.get().validate(...)`.
- Backend check: SHACL report entries map to validation issue DTOs using [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/fixtures/validation-report-mapping.json]].
- Integration/E2E check: command/API path works against real runtime dependencies or fixture packs where required.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-112`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.spec.open` | ActivityBar/Explorer/menu selection | `SpecContribution.open` | `local shell selection` | `none` | `SpecViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.spec.refresh` | Refresh button or initial load | `SpecApi.refresh` | `GET /api/leumitdb/spec` | `query params from filter state` | `SpecView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.spec.validate` | Field blur, form submit, or explicit validate command | `SpecApi.validate` | `POST /api/leumitdb/spec/validate or backend validation service` | `SpecRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.spec.apply` | Primary action / Apply / Save / Compile | `SpecApi.apply` | `POST /api/leumitdb/spec` | `SpecRequest` | `SpecResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.spec.cancel` | Cancel button or Escape | `SpecDialog.cancel` | `local UI-only` | `none` | `SpecViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/semantic-jena-service/spec.md` plus row `IRT-112` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-112`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/validation-issues` | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]]; source spec [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/commands` | [[ApplicationShell/LeumitDB/04-contracts/commands]]; source spec [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/operation-overlays` | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]; source spec [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/requirements]] | requirements input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-issue.schema.json]] | schema input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/schemas/validation-target.schema.json]] | schema input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/invalid-target-kind.json]] | fixture/example input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/valid-code-range-issue.json]] | fixture/example input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/examples/valid-table-cell-warning.json]] | fixture/example input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/contract-tests]] | contract test input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/executable-checks]] | contract test input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/validation-issues/tests/gap-closure-tests]] | contract test input for `LeumitDB/validation-issues` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/requirements]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-request.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-result.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/selection-ref.schema.json]] | schema input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/commands/command-registry.yaml]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/invalid-command-id.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-import-command-request.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/examples/valid-rejected-result.json]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/contract-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/executable-checks]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/commands/tests/gap-closure-tests]] | command catalog input for `LeumitDB/commands` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/requirements]] | requirements input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-dialog-action.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-log-entry.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-overlay-event.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-overlay-request.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-overlay-state.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/schemas/operation-progress.schema.json]] | schema input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/commands/operation-overlay-commands.yaml]] | command catalog input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/examples/invalid-operation-overlay-event-password-log.json]] | fixture/example input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/examples/valid-operation-overlay-event-import-started.json]] | fixture/example input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/examples/valid-operation-overlay-event-progress.json]] | fixture/example input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/tests/contract-tests]] | contract test input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/tests/executable-checks]] | contract test input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/tests/gap-closure-tests]] | contract test input for `LeumitDB/operation-overlays` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-112-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-112-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-112-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-112-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-112-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-112-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-112-007 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-112-008 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-112-009 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
