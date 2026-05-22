---
id: leumitdb-validation
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/validation-issues/spec.md
  - ApplicationShell/LeumitDB/04-contracts/commands/spec.md
  - ApplicationShell/LeumitDB/06-backend/semantic-jena-service/spec.md
  - ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec.md
  - ApplicationShell/LeumitDB/06-backend/validation/resources/fixtures/invalid-virtual-database.json
  - ApplicationShell/LeumitDB/06-backend/validation/resources/checks/no-mock-validation-checks.json
testingDeps:
  - ApplicationShell/backend Maven scaffold exists
  - command dispatcher implemented
  - Jena shape loader implemented
  - Calcite compiler service implemented
---

# Validation

LeumitDB backend validation checks product rules for metadata sets, virtual database authoring, compile, publish, handoff proposals, and saved states. Validation is a command/runtime gate: rejected validation returns structured issues and writes no partial saved changes.

Validation flow:

```text
Command request
  -> load saved LeumitDB state
  -> run product-rule checks that do not need RDF
  -> project relevant state into Jena model/imported/proposals graphs
  -> run SHACL checks
  -> map product-rule and SHACL findings to frontend validation issues
  -> return preview/applied/rejected command result
```

## Implementation boundary

| Target class | Package | Responsibility |
|---|---|---|
| `LeumitDbValidationService` | `com.leumitdb.validation` | Public validation service used by command handlers, compile, publish, and proposal preview/apply. |
| `ValidationScopeLoader` | `com.leumitdb.validation` | Loads metadata set, virtual database, proposal, or saved-state scope from repositories. |
| `ProductRuleValidator` | `com.leumitdb.validation` | Runs deterministic checks that are clearer outside SHACL, such as duplicate ids, owner/session gates, and restore conflicts. |
| `LeumitValidationIssueMapper` | `com.leumitdb.validation` | Converts SHACL `ValidationReport` entries plus product-rule findings into generated validation issue DTOs. |
| `LeumitSemanticService` | `com.leumitdb.jena` | Projects graphs and executes SHACL. See [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/spec.md]]. |

Generated DTO target package remains `com.leumitdb.validation` per [[ApplicationShell/LeumitDB/06-backend/backend-root.md]]. Manual validator classes may live in the same package but must not edit generated DTOs once codegen exists.

## Validation scopes

| Scope | Commands | Data loaded | Save behavior |
|---|---|---|---|
| `metadataSet` | `validateMetadataSet`, `importMetadata`, `refreshMetadata` post-refresh checks | Named metadata set, global metadata objects referenced by membership, schema namespaces, relationships. | Import/refresh persists only after forced-command validation and repository transaction succeed. |
| `virtualDatabase` | `validateVirtualDatabase`, `compileVirtualDatabase`, `publishVirtualDatabase`, `saveSqlObject`, `saveFieldMappings`, relationship commands | Virtual database, schemas, SQL objects, field mappings, relationships, referenced global metadata facts. | Compile/publish stop before compiler/publisher writes when validation has `error` severity issues. |
| `proposal` | `previewProposal`, `applyProposal`, `discardProposal`, `startHandoff` result checks | Pending proposed change group and affected virtual database/metadata facts. | Apply writes only after preview validation succeeds. |
| `savedState` | `saveState`, `restoreState`, `deleteSavedState` | Saved-state manifest, snapshot metadata, current repository state needed for conflicts. | Restore is a single backend transaction; failure rolls back all included entities. |

## Product-rule checks

Product-rule checks run before SHACL when they can cheaply prevent expensive graph work, then again after graph projection when needed.

| Rule id | Severity | Scope | Target mapping |
|---|---|---|---|
| `leumitdb.validation.command.missingSelection` | error | all command-backed scopes | `panelRow` for command result detail or `formField` when the missing field is known. |
| `leumitdb.validation.metadataSet.noInputSqlNames` | error | metadata set import | `metadataSet` target with `metadataSetId`. |
| `leumitdb.validation.metadataSet.noActiveRuntimeConnection` | error | import/refresh | `explorerNode` target for the selected metadata set plus command message. |
| `leumitdb.validation.metadataObject.staleAfterRefresh` | warning | metadata set | `tableCell` target for imported object status. |
| `leumitdb.validation.virtualDatabase.duplicateSqlName` | error | virtual database | `tableRow` for schema table or `codeRange` when the duplicate came from SQL text. |
| `leumitdb.validation.virtualDatabase.missingImportedObject` | error | virtual database | `codeRange` if source range is projected, else `virtualDatabaseObject`. |
| `leumitdb.validation.compile.credentialLeak` | error | compile/publish | `panelRow` compile result; compile/publish must stop. |
| `leumitdb.validation.restore.currentAdminRemoval` | error | saved state restore | `panelRow` restore detail; restore must stop. |
| `leumitdb.validation.restore.connectionCredentialMissing` | warning | saved state restore | `tableRow` for restored connection profile; connect remains disabled until password update. |

## SHACL rule to issue mapping

The SHACL files live in [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-virtual-database.shacl.ttl]], [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-sql-object.shacl.ttl]], [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-field.shacl.ttl]], [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-relationship.shacl.ttl]], and [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/shapes/leumitdb-proposal.shacl.ttl]].

| Shape file | Primary rule ids | Default target |
|---|---|---|
| `leumitdb-virtual-database.shacl.ttl` | `leumitdb.validation.virtualDatabase.nameRequired`, `leumitdb.validation.virtualDatabase.schemaRequired`, `leumitdb.validation.schema.nameRequired` | `formField` for field-level failures, else `virtualDatabaseObject`. |
| `leumitdb-sql-object.shacl.ttl` | `leumitdb.validation.sqlObject.nameRequired`, `leumitdb.validation.sqlObject.sourceObjectRequired`, `leumitdb.validation.sqlObject.sqlTextType` | `codeRange` when projected source range exists; otherwise `virtualDatabaseObject` or `formField`. |
| `leumitdb-field.shacl.ttl` | `leumitdb.validation.field.nameRequired`, `leumitdb.validation.field.sourceRequired`, `leumitdb.validation.field.calciteTypeRequired` | `tableCell` in `schema.fieldsTable`. |
| `leumitdb-relationship.shacl.ttl` | `leumitdb.validation.relationship.fromObjectRequired`, `leumitdb.validation.relationship.toObjectRequired`, `leumitdb.validation.relationship.fieldPairRequired` | `graphEdge` or `graphHandle` in `schema.graph`. |
| `leumitdb-proposal.shacl.ttl` | `leumitdb.validation.proposal.idRequired`, `leumitdb.validation.proposal.changeRequired` | `panelRow` in proposal review panel. |

## Validation issue target mapping

The generated issue DTO follows [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec.md]]. The mapper must produce only these target kinds:

```text
explorerNode
metadataSet
metadataObject
virtualDatabaseObject
graphNode
graphEdge
graphHandle
tableRow
tableCell
codeRange
formField
panelRow
```

Mapping algorithm:

1. Start with `severity`, `code`, `message`, and `source`.
2. For SHACL findings, set `source: jena-shacl`; for product checks, set `source: product-rule`; for infrastructure rejections, set `source: command-runtime` or `backend-dependency`.
3. Use shape metadata `lrule:targetKind` when present.
4. Read projected focus facts: `activityId`, `metadataSetId`, `virtualDatabaseId`, `objectKind`, `objectId`, `surfaceId`, `nodeId`, `edgeId`, `handleId`, `tableId`, `rowId`, `columnId`, `formId`, `fieldId`, `panelId`, and code range.
5. If the chosen target lacks required fields, downgrade to the next focusable target: `codeRange -> virtualDatabaseObject -> panelRow`; `tableCell -> tableRow -> panelRow`; `graphHandle -> graphEdge -> graphNode -> panelRow`.
6. If no focusable target can be formed, return `panelRow` with `panelId: validation.results` and add a backend diagnostic log line. Do not expose RDF node ids as the only user-facing target.

## Command gating

| Command | Validation behavior |
|---|---|
| `validateMetadataSet` | Runs metadata-set product checks and SHACL; returns `status: applied` when no `error` issues, because no saved data is changed. |
| `validateVirtualDatabase` | Runs virtual-database product checks and SHACL; returns `status: applied` when no `error` issues. |
| `compileVirtualDatabase` | Runs validation first. If any `error` issue exists, returns `status: rejected` and does not call the compiler. |
| `publishVirtualDatabase` | Runs validation first, verifies a compiled model exists, scans for credential leakage, then publishes. If validation fails, publisher is not called. |
| `previewProposal` | Validates proposed change group and affected targets; no saved data writes. |
| `applyProposal` | Reuses preview validation; if valid, applies in one transaction. |
| `restoreState` | Validates snapshot format and conflicts; if valid, restores in one transaction. |

Warnings do not block save/compile/publish by default, but command results must include them so the UI can show them.

## Fixtures and no-mock checks

- Invalid virtual database fixture: [[ApplicationShell/LeumitDB/06-backend/validation/resources/fixtures/invalid-virtual-database.json]].
- SHACL report mapping fixture: [[ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/fixtures/validation-report-mapping.json]].
- No-mock check pack: [[ApplicationShell/LeumitDB/06-backend/validation/resources/checks/no-mock-validation-checks.json]].

Required checks:

| Check | Type | Requires |
|---|---|---|
| SHACL files load and parse | backend integration | Jena dependencies and packaged shape resources |
| invalid virtual database maps to focusable issues | backend integration | validation service and fixture pack |
| compile/publish block on validation errors | backend integration | command dispatcher, validation service, compiler/publisher services |
| operation logs contain no credential values | E2E/runtime | OperationDialog and command operation emitter |

## Purpose

Define backend behavior for Validation.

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
- Backend check: validation rejects invalid input before save/apply.
- Integration/E2E check: command/API path works against real runtime dependencies or fixture packs where required.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-115`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `leumitdb.backend` and node `spec`. |
| ActivityBar item | `leumitdb.backend` labelled `LeumitDB`. |
| ExplorerPane group/node | Group `Backend`; node id `leumitdb.backend.spec` labelled `Validation`. |
| EditorArea surface id | `leumitdb.spec.surface`. |
| SecondarySideBar behavior | Shows selected object details and allowed commands; shows empty guidance when no selection exists. |
| Panel behavior | Shows last command result, validation issues, query output, or operation log depending on command result target. |
| OverlayHost/dialog/toast behavior | Create/edit/delete/compile/apply operations that need confirmation or progress use OverlayHost/OperationDialog. |
| Current-user/session prerequisite | `GET /api/leumitdb/me` must succeed before this surface is reachable. |
| Role visibility | Admin-only commands are hidden or disabled for non-admin users; normal read commands remain visible when allowed by product policy. |
| Unauthenticated behavior | Redirect to login state; do not mount this contribution. |
| Forbidden behavior | Render forbidden state in EditorArea with no destructive controls. |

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

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/validation/spec.md` plus row `IRT-115` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-115`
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
| GF-IRT-115-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/validationissues/ValidationIssue.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-115-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-115-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/validation-issues/issue-routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues/spec]] | [[ApplicationShell/LeumitDB/04-contracts/validation-issues]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-115-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-115-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-115-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-115-007 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-115-008 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-115-009 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
