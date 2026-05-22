---
id: leumitdb-runtime-overview
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/06-backend/backend-root.md
  - ApplicationShell/LeumitDB/06-backend/command-handlers/spec.md
  - ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec.md
  - ApplicationShell/LeumitDB/06-backend/runtime-overview/resources/fixtures/operation-event-sequences.json
  - ApplicationShell/LeumitDB/06-backend/runtime-overview/resources/checks/no-mock-operation-progress-checks.json
testingDeps:
  - ApplicationShell/backend Maven scaffold exists
  - command runtime operation emitter implemented
  - OperationDialog frontend consumes operation events
---

# Backend Runtime Overview

```text
LeumitDB Spring Boot application
  ├─ Spring management API
  │    /api/leumitdb/**
  │
  ├─ local user/password login
  ├─ per-user IBM i connection profile management
  ├─ per-user active runtime connection
  ├─ command handlers
  ├─ virtual database saved state
  ├─ metadata import
  ├─ Jena semantic graph and SHACL validation
  ├─ Calcite model compilation
  └─ embedded Avatica server
       /avatica/{virtualDatabaseId}/{connectionProfileName}
```

LeumitDB is packaged as one Spring Boot application.

The frontend uses the Spring management API.

External JDBC clients use the embedded Avatica endpoint.

Calcite runs inside the Spring application.

Jena runs inside the Spring application.

Avatica does not store saved data. It exposes published virtual databases through Calcite.

Jena does not serve SQL clients. It supports validation, semantic graph checks, and graph-shaped projections for backend/frontend use.

## Implementation Detail

See [[ApplicationShell/LeumitDB/06-backend/exact-backend-architecture/spec.md|exact-backend-architecture]] and [[ApplicationShell/LeumitDB/06-backend/runtime-code/spec.md]].

## Operation progress model

Connection test/connect/disconnect, metadata import/refresh, compile, and publish report progress/log events to the frontend operation overlay contract. These are command-scoped operation events, not a separate background jobs model.

### Runtime classes

| Target class | Package | Responsibility |
|---|---|---|
| `OperationEventEmitter` | `com.leumitdb.operations` | Interface used by command handlers to emit schema-compatible operation events. |
| `CommandScopedOperation` | `com.leumitdb.operations` | Holds `operationId`, `commandId`, `activityId`, request id, title, progress, and logs for one command execution. |
| `OperationProgress` | `com.leumitdb.operations` | Generated DTO with `value`, `max`, and `label`. |
| `OperationLogEntry` | `com.leumitdb.operations` | Generated DTO with `id`, `timestamp`, `message`, and `level`; message must pass password-assignment scan. |
| `OperationOverlayEvent` | `com.leumitdb.operations` | Generated event union: `operation.started`, `operation.progress`, `operation.log`, `operation.succeeded`, `operation.failed`. |
| `OperationOverlayFactory` | `com.leumitdb.operations` | Builds overlay request/state values from command declarations. |

`operationId` format: `operation-{requestId}` when request id exists; otherwise `operation-{commandId}-{monotonic-sequence}`. The id is diagnostic and not saved authoring data.

### Common event sequence

```text
operation.started
  -> operation.progress and operation.log zero or more times
  -> operation.succeeded with final CommandResult
     OR operation.failed with safe errorMessage
```

A handler must emit `operation.failed` before returning a rejected result when failure occurs after `operation.started`. If validation rejects before a blocking command starts, it may return a rejected command result without opening an operation overlay.

## Connection operation events

Applies to `testConnectionProfile`, `connectConnectionProfile`, and `disconnectConnectionProfile`.

| Phase | Progress | Log guidance | Applies to |
|---|---|---|---|
| `resolve-profile` | `value: 0`, `max: 4`, `label: Resolving profile` | Profile name and owner/current user only. | test/connect |
| `open-jdbc` | `value: 1`, `max: 4`, `label: Opening JDBC connection` | Host, derived port, TLS flag; no passwords. | test/connect |
| `verify-jdbc` | `value: 2`, `max: 4`, `label: Verifying JDBC connection` | Success/failure summary only. | test/connect |
| `set-active-runtime` | `value: 3`, `max: 4`, `label: Setting active runtime connection` | Profile name only. | connect |
| `close-test-connection` | `value: 3`, `max: 4`, `label: Closing test connection` | Close outcome. | test |
| `disconnect-active-runtime` | `value: 1`, `max: 2`, `label: Clearing active runtime connection` | Previous profile name if present. | disconnect |
| `done` | terminal event | Final result. | all |

Connection terminal results:

| Command | Success changed resources | Result payload |
|---|---|---|
| `testConnectionProfile` | `connectionProfiles` | `profileName`, `success: true` |
| `connectConnectionProfile` | `connectionProfiles`, `activeRuntimeConnection` | `ActiveRuntimeConnectionView` |
| `disconnectConnectionProfile` | `connectionProfiles`, `activeRuntimeConnection` | no content result inside command envelope |

## Import and refresh operation events

Applies to `importMetadata` and `refreshMetadata`.

Progress is determinate when the requested input/object count is known. `max` starts as requested count plus two persistence phases. If related objects are discovered, the handler may increase `max` before the next progress event.

| Phase | Progress label pattern | Log guidance |
|---|---|---|
| `resolve-active-connection` | `Resolving active runtime connection` | Current user's active profile name and host only. |
| `open-jdbc` | `Opening JDBC connection` | Host, derived port, TLS flag; no credential values. |
| `resolve-input` | `Resolving {sqlSchema}.{sqlName}` | Input SQL name and classifier branch. |
| `import-object` | `{value} / {max} imported; latest {sqlSchema}.{sqlName}` | Imported object kind, related base imports, diagnostics count. |
| `refresh-object` | `{value} / {max} refreshed; latest {sqlSchema}.{sqlName}` | Refreshed object kind, stable id retained. |
| `persist-global-metadata` | `Persisting global metadata` | Counts only. |
| `persist-set-membership` | `Persisting metadata set membership` | Metadata set id/name and count only. |
| `refresh-semantic-graph` | `Refreshing semantic graph` | Counts only. |
| `done` | terminal event | Final command result. |

Import/refresh terminal result fields:

```text
metadataSetId
importedCount or refreshedCount
diagnosticCount
changedObjectIds
```

Changed resources:

```text
metadataSets
globalMetadataSet
metadataObjects
metadataDiagnostics
```

## Compile operation events

Applies to `compileVirtualDatabase`.

| Phase | Progress | Failure behavior |
|---|---|---|
| `load-virtual-database` | `0 / 6`, `Loading virtual database` | Not found -> rejected result, no compiler call. |
| `project-semantic-graph` | `1 / 6`, `Projecting semantic graph` | Jena projection failure -> operation failed and rejected result. |
| `run-shacl-validation` | `2 / 6`, `Running SHACL validation` | Validation errors -> operation failed with rejected command result if operation started. |
| `build-calcite-catalog` | `3 / 6`, `Building Calcite catalog` | Compiler exception -> operation failed with safe compile message. |
| `scan-credential-leaks` | `4 / 6`, `Checking compiled model safety` | Any credential field/value finding -> rejected result; model not stored. |
| `persist-compiled-model` | `5 / 6`, `Persisting compiled model` | Repository failure rolls back compile transaction. |
| `done` | terminal event | Result includes compiled model id and counts. |

Changed resources:

```text
compiledVirtualDatabases
virtualDatabases
validationIssues when present
```

## Publish operation events

Applies to `publishVirtualDatabase`.

| Phase | Progress | Failure behavior |
|---|---|---|
| `load-compiled-model` | `0 / 4`, `Loading compiled model` | Missing compiled model -> rejected result. |
| `check-publish-preconditions` | `1 / 4`, `Checking publish preconditions` | Validation/policy failure -> rejected result. |
| `mark-published` | `2 / 4`, `Marking published model` | Repository failure rolls back publish transaction. |
| `refresh-avatica-registry` | `3 / 4`, `Refreshing Avatica registry` | Runtime refresh failure returns rejected result and keeps prior published state. |
| `done` | terminal event | Result includes `virtualDatabaseId`, `published`, and Avatica path. |

Changed resources:

```text
publishedVirtualDatabases
avaticaStatus
virtualDatabases
```

## Log redaction rules

Allowed in operation logs:

- profile name;
- host name;
- derived port number;
- TLS flag;
- SQL schema/object names;
- metadata set and virtual database names;
- counts, phase names, and safe exception class summaries.

Forbidden in operation logs and command results:

- plaintext IBM i password values;
- encrypted IBM i password persistence values;
- LeumitDB password hashes;
- Avatica password values;
- full JDBC property maps when they contain credentials.

## Fixtures and no-mock checks

- Operation event sequence fixture: [[ApplicationShell/LeumitDB/06-backend/runtime-overview/resources/fixtures/operation-event-sequences.json]].
- Operation no-mock checks: [[ApplicationShell/LeumitDB/06-backend/runtime-overview/resources/checks/no-mock-operation-progress-checks.json]].

Required checks:

| Check | Type | Requires |
|---|---|---|
| event schema fixture validation | contract fixture | operation overlay schemas and sequence fixture |
| operation log secret scan | backend integration | running handlers and operation emitter |
| connection operation reaches real dependency | runtime integration | reachable IBM i test server/profile |
| import/refresh reaches QSYS2 or fixture pack | runtime integration | reachable IBM i metadata fixture or approved fixture pack |
| compile/publish use real validation/compiler | backend integration | Jena shape files and Calcite compiler service |

## Verification gaps

- The LeumitDB operation overlay contract currently does not declare a concrete event transport such as SSE, WebSocket, or buffered command response. Backend handlers must emit through `OperationEventEmitter`; transport binding remains command-runtime integration work.
- `ApplicationShell/backend` is not scaffolded, so operation DTO class names are planned generated targets, not compiled classes.

## Purpose

Define backend behavior for Backend Runtime Overview.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]
- [[ApplicationShell/LeumitDB/04-contracts/commands]]
- [[ApplicationShell/LeumitDB/04-contracts/state-and-events]]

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
Task row: `IRT-110`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.spec.open` | Backend Runtime Overview | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.spec.open` | `data-testid="leumitdb.spec.open"; aria-label="Open Backend Runtime Overview"` |
| `leumitdb.spec.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.spec.refresh` | `data-testid="leumitdb.spec.refresh"` |
| `leumitdb.spec.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.spec.filter.local` | `data-testid="leumitdb.spec.search"` |
| `leumitdb.spec.list` | Backend Runtime Overview list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.spec.select` | `data-testid="leumitdb.spec.list"; role="tree" or role="table"` |
| `leumitdb.spec.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.spec.apply` | `data-testid="leumitdb.spec.primary"` |
| `leumitdb.spec.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.spec.select` | `data-testid="leumitdb.spec.details"` |
| `leumitdb.spec.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.spec.cancel` | `data-testid="leumitdb.spec.cancel"` |
| `leumitdb.spec.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.spec.submit` | `data-testid="leumitdb.spec.submit"` |
| `leumitdb.spec.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.spec.error"; role="alert"` |
| `leumitdb.spec.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.spec.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/runtime-overview/spec.md` plus row `IRT-110` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-110`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/operation-overlays` | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]; source spec [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/commands` | [[ApplicationShell/LeumitDB/04-contracts/commands]]; source spec [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/state-and-events` | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]]; source spec [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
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
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/requirements]] | requirements input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/primary-selection.schema.json]] | schema input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/product-event.schema.json]] | schema input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/schemas/query-key.schema.json]] | schema input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/invalid-product-event-password.json]] | fixture/example input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/valid-product-event.json]] | fixture/example input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/examples/valid-query-key.json]] | fixture/example input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/contract-tests]] | contract test input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/executable-checks]] | contract test input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/state-and-events/tests/gap-closure-tests]] | contract test input for `LeumitDB/state-and-events` | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-110-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-110-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-110-003 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-110-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-110-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-110-006 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-110-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-110-008 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
