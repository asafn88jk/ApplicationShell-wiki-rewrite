---
id: leumitdb-schema-compile-publish
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
- ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md
- ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/fixtures/lane-e/compiled-model.claims-prod.json
testingDeps:
- L0 metadata fixture
- LeumitDB user fixture
- owner-scoped IBM i connection profile fixture
---

# Schema Compile And Publish

LeumitDB may store many virtual databases.

LeumitDB may publish many virtual databases.

A published virtual database is available through Avatica by URL path.

```text
/avatica/{virtualDatabaseId}/{connectionProfileName}
```

Compilation builds the Calcite model for one virtual database.

Publishing makes that compiled virtual database available to Avatica.

Authoring changes do not affect Avatica until compile and publish run.

Publishing does not embed an IBM i connection profile into the compiled model.

The IBM i runtime profile is selected by the Avatica URL.

Compiled artifacts are immutable. Publishing changes an active pointer from one compiled artifact to another.

Existing Avatica sessions stay pinned to the compiled artifact selected when the session opened. New sessions use the active pointer at open time.

Flow:

```text
User edits virtual database.
User runs validate.
User runs compile.
Backend validates with product checks and Jena/SHACL.
Backend builds Calcite model for the virtual database.
User runs publish.
Backend marks compiled model as published.
Avatica can serve it at /avatica/{virtualDatabaseId}/{connectionProfileName}.
```

## Pack-adapted compile/apply pipeline

The implementation pack compile/apply pipeline is adapted through [[ApplicationShell/LeumitDB/09-decisions/jetv3-vdb-calcite-pack-reconciliation-2026-05-19]] as:

```text
parse saved authoring model
  -> check current user and command state
  -> resolve global metadata revision
  -> resolve L0 object, column, key tuple, and relationship UUID references
  -> infer exposed SQL row types
  -> build candidate compiled artifact
  -> run compile smoke checks
  -> return compile result without publishing
```

Publish is separate:

```text
selected compiled artifact
  -> verify artifact still matches current saved authoring version
  -> verify artifact contains no credentials
  -> swap published pointer
  -> keep previous artifact available for already-open sessions
```

The pack's `apply draft` wording maps to LeumitDB `publishVirtualDatabase`. It does not mean live mutation of a Calcite runtime in place.

## Artifact version pins

Every compiled artifact stores:

```text
virtualDatabaseId
virtualDatabaseVersion
globalMetadataRevisionId
functionPackVersionIds
referencedObjectIds
referencedColumnIds
referencedRelationshipIds
compiledAt
compiledByUserId
credentialPolicy.containsIbmiCredentials=false
credentialPolicy.connectionProfileBinding=runtime-url
```

Named metadata sets are not copied into the artifact. The artifact stores the resolved global metadata UUID references needed to serve the published model.

## Function pack validation

When a VDB draft uses published functions, compile must:

- verify selected function pack versions are published;
- verify referenced function SQL names exist;
- verify argument and return SQL types match view expressions;
- store selected `functionPackVersionIds` in the compiled artifact;
- reject compile before publishing when function resolution fails.


## Purpose

Define backend behavior for Schema Compile And Publish.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- This spec is the contract/model for its scope.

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
- Integration/E2E check: command/API path works against real runtime dependencies where required.

## Lane E compile/publish cold execution packet

### Compile artifact contract

Compilation writes an immutable compiled model artifact for one virtual database version. The artifact is the input to Calcite runtime and Avatica metadata; it is not a connection profile and does not carry IBM i credentials.

Required artifact invariants:

- `virtualDatabaseId` is stable and URL-safe.
- `schemas[].tables[].columns[]` are ordered exactly as Calcite row types expose them.
- `sourceRefs` preserve L0 object/column/access-path references for diagnostics.
- `keys`, `references`, and `indexes` are explicit model facts, not graph-only state.
- `credentialPolicy.containsIbmiCredentials` is `false`.
- `credentialPolicy.connectionProfileBinding` is `runtime-only`.

### Package/class/file map

| Java package | File | Responsibility |
|---|---|---|
| `com.leumitdb.vdb.publish` | `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/publish/SchemaCompileService.java` | Validates and invokes `VirtualDatabaseCompiler`; returns artifact id + diagnostics. |
| `com.leumitdb.vdb.publish` | `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/publish/CompiledModelRepository.java` | Stores compiled immutable model artifacts and metadata. |
| `com.leumitdb.vdb.publish` | `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/publish/PublishedCatalogRegistry.java` | Maps `virtualDatabaseId` to the currently published compiled artifact. |
| `com.leumitdb.vdb.publish` | `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/publish/PublishVirtualDatabaseService.java` | Atomically publishes a compiled artifact without binding a profile. |
| `com.leumitdb.vdb.publish` | `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/publish/PublishStatusDto.java` | Reports published IDs and artifact versions without secrets. |
| `com.leumitdb.commands` | `ApplicationShell/backend/src/main/java/com/leumitdb/commands/CompileVirtualDatabaseCommandHandler.java` | Command/API entrypoint for compile. |
| `com.leumitdb.commands` | `ApplicationShell/backend/src/main/java/com/leumitdb/commands/PublishVirtualDatabaseCommandHandler.java` | Command/API entrypoint for publish. |

### Fixture pack

| Fixture | Purpose |
|---|---|
| [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/fixtures/lane-e/compiled-model.claims-prod.json]] | Expected compiled model shape with no credentials. |
| [[ApplicationShell/LeumitDB/06-backend/avatica-server/resources/fixtures/jdbc-url-login-examples]] | External JDBC URL/properties examples using LeumitDB credentials. |
| [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/fixtures/smoke-query.sql]] | Query used by runtime and Avatica smoke checks. |

### No-mock smoke checks

```text
compile-model:
  input: saved virtual database + L0 fixture data
  command/API: compile claims-prod
  assert: compiled artifact equals required shape and contains no credential fields

publish-model:
  input: compiled claims-prod artifact
  command/API: publish claims-prod
  assert: PublishedCatalogRegistry resolves claims-prod

start-avatica:
  input: published claims-prod + Avatica config
  command/API: start Avatica server
  assert: server status running and base URL is available

connect-and-query:
  input: JDBC URL/properties + LeumitDB username/password + profile PROD owned by user
  command/API: external JDBC connect and run smoke-query.sql
  assert: query executes or reaches IBM i fixture dependency; no mocks count as passing for this check
```

### Failure behavior additions

- Compile failure does not update the published registry.
- Publish failure leaves the previously published artifact active.
- Avatica queries continue using the previously published artifact until publish succeeds.
- Deleting or disabling a user/profile affects new Avatica connections immediately; compiled artifacts remain credential-free.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-111`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-02 — Product accessibility and shell placement | satisfied | See `IR-02` subsection below or the explicit packet evidence path. |
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |

### IR-SPEC-02 product accessibility and shell placement

| Shell item | Required behavior |
|---|---|
| Route/path | No standalone browser route in v1; reachable inside the authenticated LeumitDB shell by selecting `leumitdb.backend` and node `spec`. |
| ActivityBar item | `leumitdb.backend` labelled `LeumitDB`. |
| ExplorerPane group/node | Group `Backend`; node id `leumitdb.backend.spec` labelled `Schema Compile And Publish`. |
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
| `leumitdb.spec.open` | Schema Compile And Publish | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.spec.open` | `data-testid="leumitdb.spec.open"; aria-label="Open Schema Compile And Publish"` |
| `leumitdb.spec.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.spec.refresh` | `data-testid="leumitdb.spec.refresh"` |
| `leumitdb.spec.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.spec.filter.local` | `data-testid="leumitdb.spec.search"` |
| `leumitdb.spec.list` | Schema Compile And Publish list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.spec.select` | `data-testid="leumitdb.spec.list"; role="tree" or role="table"` |
| `leumitdb.spec.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.spec.apply` | `data-testid="leumitdb.spec.primary"` |
| `leumitdb.spec.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.spec.select` | `data-testid="leumitdb.spec.details"` |
| `leumitdb.spec.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.spec.cancel` | `data-testid="leumitdb.spec.cancel"` |
| `leumitdb.spec.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.spec.submit` | `data-testid="leumitdb.spec.submit"` |
| `leumitdb.spec.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.spec.error"; role="alert"` |
| `leumitdb.spec.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.spec.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-14 explicit N/A rule

- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec.md` plus row `IRT-111` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-111`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct generated dependency | N/A | This spec currently has no direct local contract/codegen dependency. A successor packet must add an explicit dependency link before generated files are required. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| N/A | No direct codegen source inputs apply. | N/A | If generated files become required, add a direct contract/codegen dependency first. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-111-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
