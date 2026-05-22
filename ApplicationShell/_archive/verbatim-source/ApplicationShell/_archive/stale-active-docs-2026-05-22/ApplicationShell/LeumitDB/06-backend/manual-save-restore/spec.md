---
id: leumitdb-backend-manual-save-restore
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/saved-states/spec.md
  - ApplicationShell/LeumitDB/04-contracts/commands/spec.md
  - ApplicationShell/LeumitDB/06-backend/command-handlers/spec.md
  - ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/fixtures/saved-state-v1.json
  - ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/checks/no-mock-save-restore-checks.json
testingDeps:
  - ApplicationShell/backend Maven scaffold exists
  - real persistence repositories exist
  - transaction manager exists
---

# Manual Save And Restore

LeumitDB supports manual saved states.

Users can:

- save current application state;
- list saved states;
- restore a saved state;
- delete a saved state.

Manual saved states cover LeumitDB saved application authoring data.

They do not include active JDBC client sessions.

They do not include IBM i external state.

They do not include hidden automatic revision behavior.

## Runtime classes

| Target class | Package | Responsibility |
|---|---|---|
| `SavedStateCommandHandler` | `com.leumitdb.commands.savedstate` | Handles `saveState`, `restoreState`, and `deleteSavedState` commands. |
| `LeumitSavedStateService` | `com.leumitdb.savedstate` | Public service for snapshot create/list/read/restore/delete. |
| `SavedStateRepository` | `com.leumitdb.savedstate` | Persists saved-state manifest and snapshot content. |
| `SavedStateSnapshotCodec` | `com.leumitdb.savedstate` | Serializes/deserializes `leumitdb.saved-state.v1` JSON. |
| `SavedStateRestorePlanner` | `com.leumitdb.savedstate` | Compares snapshot entities with current repository state and produces conflicts/warnings. |
| `SavedStateRestoreExecutor` | `com.leumitdb.savedstate` | Executes restore inside one transaction. |
| `SavedStateSecretPolicy` | `com.leumitdb.savedstate` | Removes or preserves only allowed credential references according to this spec. |

## Save-state format

Format id: `leumitdb.saved-state.v1`.

Fixture: [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/fixtures/saved-state-v1.json]].

Top-level shape:

```json
{
  "formatVersion": "leumitdb.saved-state.v1",
  "manifest": {},
  "entities": {},
  "integrity": {}
}
```

### Manifest

`manifest` must validate against [[ApplicationShell/LeumitDB/04-contracts/saved-states/schemas/saved-state-manifest.schema.json]]. It contains:

```text
savedState.id
savedState.title
savedState.createdAt
savedState.note
savedState.createdByUserId
scope: leumitdb-authoring-data
includes[]
excludes[]
sourceCommandId: saveState
```

### Included entities

| Include key | Entity records saved | Secret policy |
|---|---|---|
| `users` | `id`, `username`, `enabled`, `admin`, created/updated timestamps when available. | Do not include plaintext passwords. Do not expose password hashes in manifest, API response, logs, or exported diagnostic output. Restore of missing users creates disabled users requiring admin password reset unless an existing current hash can be retained by user id or username match. |
| `connectionProfiles` | `id`, `ownerUserId`, `ownerUsername` display value, `name`, `host`, `defaultSchema`, `tlsEnabled`, `ibmiUsername`, timestamps. | Do not include plaintext IBM i password or encrypted password persistence value in the snapshot. Restore keeps an existing encrypted value only when `id` matches an existing profile; otherwise `passwordSet=false` and connect is disabled until password update. |
| `metadataSets` | Metadata set id/name/description, input SQL names, membership references to global metadata object ids. | No credentials. |
| `virtualDatabases` | Virtual database id/name/description, schemas, SQL objects, field mappings, relationships, compile status metadata. | No runtime connection profile binding. No credentials. |
| `publishedVirtualDatabases` | Published virtual database id, compiled model id, published flag, Avatica path metadata. | Compiled model must not include IBM i credentials or per-object connection profile binding. |
| `savedStates` | Saved-state manifest catalog entries. | Do not nest full saved-state blobs inside another snapshot. |
| `l0Relationships` | Authored L0 relationships and virtual-database relationships. L0 relationships are global and projected through metadata sets. | No credentials. |

### Excluded entities

| Exclude key | Rule |
|---|---|
| `activeJdbcClientSessions` | Never saved or restored. Active Avatica/JDBC clients must reconnect after restore if their served model changes. |
| `ibmiExternalState` | Never saved or restored. Restore does not create, alter, or delete IBM i objects. |
| `hiddenAutomaticRevisions` | Not implemented in this scope. Save/restore is manual only. |
| `ibmiPasswords` | Plaintext and encrypted IBM i password values are not written to saved-state snapshot, manifest, logs, or command result. |
| `avaticaPasswords` | Avatica password values are user login passwords and are not stored in saved states. |

## Command DTOs

| Command | Request DTO | Result DTO |
|---|---|---|
| `saveState` | `SaveStateRequest(String title, String note)` | `SaveStateResult(SavedStateManifest manifest)` |
| `restoreState` | `RestoreStateRequest(String savedStateId, RestoreConflictMode conflictMode)` | `RestoreStateResult(SavedStateManifest manifest, Map<String,Integer> restoredCounts, List<ValidationIssue> warnings)` |
| `deleteSavedState` | `SavedStateIdRequest(String savedStateId)` | `NoContentCommandResult` |

`RestoreConflictMode` initially supports one value: `replace-authoring-data`. If a future UI adds merge modes, they must be added to this spec and to the saved-state command contract before implementation.

## Save behavior

```text
saveState request
  -> validate title/note
  -> read current repositories in one read transaction
  -> apply secret policy to users and connection profiles
  -> serialize leumitdb.saved-state.v1 snapshot
  -> write manifest and snapshot content
  -> return applied command result with changed: savedStates
```

`saveState` must not start metadata import, compile, publish, Avatica server restart, or any external IBM i operation.

## Restore behavior

```text
restoreState request
  -> load snapshot by savedStateId
  -> validate formatVersion and manifest
  -> validate includes/excludes
  -> plan restore against current repository state
  -> reject hard conflicts as validation issues
  -> execute replace-authoring-data in one transaction
  -> clear active runtime connection state for affected users/profiles
  -> refresh server state cache keys through changed resources
  -> return applied command result
```

Restore is atomic. If any included entity write fails, the transaction rolls back all included entity changes and the command returns `status: rejected` with safe error details.

## Restore conflict behavior

| Conflict | Default behavior | Issue code |
|---|---|---|
| Snapshot `formatVersion` unsupported | Reject before writes. | `leumitdb.validation.restore.unsupportedFormat` |
| Snapshot manifest fails schema | Reject before writes. | `leumitdb.validation.restore.invalidManifest` |
| Snapshot would remove or disable the current logged-in admin and no other enabled admin remains | Reject before writes. | `leumitdb.validation.restore.currentAdminRemoval` |
| Existing connection profile matches by `id` | Restore nonsecret fields and retain existing encrypted IBM i password value. | warning only if host/default schema changed |
| Restored connection profile has no existing secret to retain | Restore profile with `passwordSet=false`; connect/test disabled until password update. | `leumitdb.validation.restore.connectionCredentialMissing` warning |
| Existing entity id also exists in snapshot | Replace current entity with snapshot entity. | none unless validation fails |
| Existing entity id is absent from snapshot but belongs to an included category | Delete current entity in that category. | none; preview should show counts |
| Entity references missing after snapshot load | Reject before writes. | `leumitdb.validation.restore.brokenReference` |
| Published virtual database references missing compiled model | Reject publish portion; restore other included entities only if transaction plan can preserve consistency. Default v1 rejects entire restore. | `leumitdb.validation.restore.missingCompiledModel` |
| Saved-state catalog contains the snapshot currently being restored | Preserve the current snapshot record until restore command completes; do not delete the selected saved-state blob mid-command. | none |

## Post-restore effects

- Changed resources include `metadataSets`, `globalMetadataSet`, `virtualDatabases`, `publishedVirtualDatabases`, `savedStates`, and `avaticaStatus` when published models changed.
- Active runtime connection selections for affected users are cleared because restored connection profile credentials may require password update.
- Avatica running/stopped process state is not restored. If Avatica is running, its registry must refresh after restored published models commit.
- Server state cache refresh is requested through command result changed resources; no frontend hidden state is mutated directly.

## Fixtures and no-mock checks

- Snapshot fixture: [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/fixtures/saved-state-v1.json]].
- No-mock check pack: [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/checks/no-mock-save-restore-checks.json]].

Required checks:

| Check | Type | Requires |
|---|---|---|
| save-state round trip | backend integration | real repositories and transaction manager |
| restore conflict policy | backend integration | conflicting current-user fixture |
| secret exclusion scan | fixture/runtime scan | snapshot, manifest, command result, operation logs |
| restore refreshes affected resources | E2E | Management, Metadata Catalog, and Virtual Databases activities |

## Verification gaps

- Exact database table/file storage for saved-state snapshot blobs is not fixed by the current contract pack. This spec fixes the JSON content shape and restore behavior, not the storage engine.
- Password hash retention for deleted users requires a backend security decision. V1 safest behavior is to restore missing users as disabled and require admin password reset.

## Purpose

Define backend behavior for Manual Save And Restore.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/saved-states]]
- [[ApplicationShell/LeumitDB/04-contracts/commands]]
- [[ApplicationShell/SemanticShell/06-backend/manual-save-restore]]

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
Task row: `IRT-108`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `leumitdb.backend` and node `spec`. |
| ActivityBar item | `leumitdb.backend` labelled `LeumitDB`. |
| ExplorerPane group/node | Group `Backend`; node id `leumitdb.backend.spec` labelled `Manual Save And Restore`. |
| EditorArea surface id | `leumitdb.spec.surface`. |
| SecondarySideBar behavior | Shows selected object details and allowed commands; shows empty guidance when no selection exists. |
| Panel behavior | Shows last command result, validation issues, query output, or operation log depending on command result target. |
| OverlayHost/dialog/toast behavior | Create/edit/delete/compile/apply operations that need confirmation or progress use OverlayHost/OperationDialog. |
| Current-user/session prerequisite | `GET /api/leumitdb/me` must succeed before this surface is reachable. |
| Role visibility | Admin-only commands are hidden or disabled for non-admin users; normal read commands remain visible when allowed by product policy. |
| Unauthenticated behavior | Redirect to login state; do not mount this contribution. |
| Forbidden behavior | Render forbidden state in EditorArea with no destructive controls. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.spec.open` | Manual Save And Restore | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.spec.open` | `data-testid="leumitdb.spec.open"; aria-label="Open Manual Save And Restore"` |
| `leumitdb.spec.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.spec.refresh` | `data-testid="leumitdb.spec.refresh"` |
| `leumitdb.spec.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.spec.filter.local` | `data-testid="leumitdb.spec.search"` |
| `leumitdb.spec.list` | Manual Save And Restore list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.spec.select` | `data-testid="leumitdb.spec.list"; role="tree" or role="table"` |
| `leumitdb.spec.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.spec.apply` | `data-testid="leumitdb.spec.primary"` |
| `leumitdb.spec.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.spec.select` | `data-testid="leumitdb.spec.details"` |
| `leumitdb.spec.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.spec.cancel` | `data-testid="leumitdb.spec.cancel"` |
| `leumitdb.spec.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.spec.submit` | `data-testid="leumitdb.spec.submit"` |
| `leumitdb.spec.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.spec.error"; role="alert"` |
| `leumitdb.spec.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.spec.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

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
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/manual-save-restore/spec.md` plus row `IRT-108` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-108`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/saved-states` | [[ApplicationShell/LeumitDB/04-contracts/saved-states]]; source spec [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/commands` | [[ApplicationShell/LeumitDB/04-contracts/commands]]; source spec [[ApplicationShell/LeumitDB/04-contracts/commands/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/requirements]] | requirements input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/schemas/saved-state-manifest.schema.json]] | schema input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/schemas/saved-state.schema.json]] | schema input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/commands/saved-state-commands.yaml]] | command catalog input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/examples/invalid-session-included.json]] | fixture/example input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/examples/valid-saved-state-manifest.json]] | fixture/example input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/tests/contract-tests]] | contract test input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/tests/executable-checks]] | contract test input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/saved-states/tests/gap-closure-tests]] | contract test input for `LeumitDB/saved-states` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-108-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/savedstates/SavedState.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]] | [[ApplicationShell/LeumitDB/04-contracts/saved-states]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-108-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/saved-states/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec]] | [[ApplicationShell/LeumitDB/04-contracts/saved-states]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-108-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/commands/CommandEnvelope.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-108-004 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/command-client.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-108-005 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/commands/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/commands/spec]] | [[ApplicationShell/LeumitDB/04-contracts/commands]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
