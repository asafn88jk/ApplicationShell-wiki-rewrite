---
id: leumitdb-backend-ibmi-connection-profiles
status: draft
kind: backend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec.md
  - ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/libraries/jt400/jdbc-verified-facts.md
  - ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/guides/runtime-connection-execution-packet.md
  - ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/checks/fixture-backed-checks.md
testingDeps:
  - reachable IBM i fixture profile for JT400 success check
  - deterministic JT400 failure fixture or reserved-address timeout fixture
  - log capture for no-password-leak checks
---

# IBM i Connection Profiles

Backend stores per-user IBM i connection profiles and current-session active runtime connection state.

Each profile belongs to exactly one LeumitDB user and contains:

```text
name
host
defaultSchema
tlsEnabled
IBM i username
encrypted IBM i password
```

Request DTOs may carry plaintext IBM i password on create/update. Persistence stores only encrypted IBM i password. Response DTOs expose only `passwordSet`, never plaintext or ciphertext.

Encryption uses AES-256-GCM with a random 96-bit nonce, 128-bit tag, and envelope `v1:<keyId>:<base64url(nonce)>:<base64url(ciphertextAndTag)>`. The active key is a 32-byte base64 backend secret selected by key id. Old keys may be configured for decrypt-only rotation; writes always use the active key. Keys are never stored in profile rows, API responses, logs, or operation events. Associated data includes `owner_user_id` and profile `id`.

## User model to preserve

- Connection profiles are per LeumitDB user.
- IBM i username/password are entered in the Connections activity and saved on the selected profile.
- There is no magic credential source and no alternate credential path for this scope.
- Active runtime connection state is per logged-in LeumitDB user/frontend server-side HTTP session. LeumitDB assumes one browser window per user.
- `connect` means the backend opens and validates direct JT400 JDBC access to IBM i, then stores active state for that user/session.
- `connect` does not import metadata and does not start a sidecar process.

## Port Rule

Profiles and DTOs have no explicit port.

```text
tlsEnabled = false -> 8471
tlsEnabled = true  -> 9471
```

The backend derives the IBM i database host-server port from `tlsEnabled` whenever it builds the JT400 JDBC URL.

## Connect Action

Connecting to a profile means:

```text
LeumitDB user selects one of their profiles
→ backend resolves the current LeumitDB user/session
→ backend loads only that user's profile by name
→ backend decrypts the saved IBM i password inside connection-open scope
→ backend builds direct JT400 JDBC URL/properties
→ backend opens and validates direct JT400 JDBC access
→ backend closes the validation connection
→ backend marks that profile active in that LeumitDB user's frontend HTTP session
```

The active state write happens only after validation succeeds. If validation fails, any previous active state remains unchanged.

## Active Runtime Connection

Active runtime connection is current-session runtime state, not authoring data and not profile persistence.

Metadata Catalog import and refresh use the active runtime connection for the current LeumitDB user/session.

If no active runtime connection exists, import and refresh commands are disabled.

Active state stores:

```text
userId
connectionProfileId
connectionProfileName
connectedAt
lastValidatedAt
```

Active state never stores:

```text
IBM i username
IBM i plaintext password
IBM i encrypted password
JDBC Properties
open JDBC Connection
```

If the active profile is deleted or no longer exists for the current owner, current-active lookup clears stale active state and returns none.

## Concrete implementation map

| Area | Concrete files | Notes |
|---|---|---|
| Profile domain/repository | `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/IbmiConnectionProfile.java`, `IbmiConnectionProfileRepository.java`, `JdbcIbmiConnectionProfileRepository.java`, `IbmiConnectionProfileRowMapper.java` | Owner-scoped persistence over `leumitdb_connection_profiles`; every mutation includes `owner_user_id`. |
| Profile service/API | `IbmiConnectionProfileService.java`, `ConnectionProfileController.java`, `ConnectionProfileDtoMapper.java`, `ConnectionProfileExceptionHandler.java` | Uses generated `com.leumitdb.connections.dto/**`; maps errors to contract `ErrorResponse`. |
| Password encryption | `com/leumitdb/ibmi/profile/crypto/IbmiPasswordEncryptor.java`, `AesGcmIbmiPasswordEncryptor.java`, `IbmiPasswordCryptoProperties.java`, `SecretChars.java`, `PasswordRedactor.java` | AES-GCM envelope, key id, decrypt-only old-key rotation, and redaction rules are defined in this spec and [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/guides/runtime-connection-execution-packet]]. |
| JT400 direct JDBC | `com/leumitdb/ibmi/jdbc/IbmiJdbcConnectionSpec.java`, `IbmiJdbcRuntimeProperties.java`, `Jt400DriverRegistrar.java`, `IbmiJdbcUrlBuilder.java`, `IbmiJdbcPropertiesFactory.java`, `IbmiJdbcConnectionFactory.java`, `IbmiConnectionTester.java`, `Jt400FailureClassifier.java` | Uses exact local JT400 facts from [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/libraries/jt400/jdbc-verified-facts]]. |
| Active runtime state | `com/leumitdb/ibmi/profile/runtime/ActiveRuntimeConnectionState.java`, `ActiveRuntimeConnectionStore.java`, `HttpSessionActiveRuntimeConnectionStore.java`, `ActiveRuntimeConnectionService.java` | Session-scoped, one active profile name per logged-in user/session. |
| No-mock checks | `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/jdbc/**IT.java`, `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/profile/**IT.java`, `ApplicationShell/backend/src/test/resources/ibmi-fixtures/**` | Defined by [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/checks/fixture-backed-checks]]. |

## JT400/JDBC assembly

Use `net.sf.jt400:jt400:21.0.6` and `com.ibm.as400.access.AS400JDBCDriver`.

For a selected owned profile:

```text
jdbcUrl = jdbc:as400://{host}:{derivedPort}/{defaultSchema}
```

Set these verified JTOpen property names:

```text
user = {profile.ibmiUsername}
password = {decrypted profile IBM i password}
secure = {profile.tlsEnabled as true/false}
prompt = false
login timeout = 15
socket timeout = 30000
```

Timeout defaults are backend-owned config defaults, not profile fields:

- `login timeout`: `15` seconds.
- `socket timeout`: `30000` milliseconds.
- `Connection.isValid(...)` validation timeout: `10` seconds.

Do not set these from profile DTOs:

- `portNumber`.
- `database name`.
- `libraries`.
- JDBC naming mode.
- CCSID or bidi settings.
- alternate credential or current-user properties.

## Operation behavior

| Operation | Behavior | Active state |
|---|---|---|
| create | Validate request; encrypt IBM i password; insert owner-scoped profile; return profile view with `passwordSet`. | unchanged |
| update | Validate owned profile; update provided mutable fields; encrypt replacement password only if supplied. | unchanged by default; if active profile name matches, future operations use updated persisted profile. |
| delete | Delete owned profile. | clear only when current active profile name matches deleted profile. |
| test | Open direct JT400 JDBC and validate; close connection. | never changes active state. |
| connect | Open direct JT400 JDBC and validate; close validation connection; set active state only after success. | sets active profile name for current session. |
| disconnect | Clear current session active state. | idempotently clears active state. |
| current-active | Return current session active profile name if still owned and present. | clears stale state if profile disappeared. |

## Failure behavior

- Validation failure returns structured issues and does not save partial changes.
- Unavailable dependency returns a typed error and operation log entry when running under OperationDialog.
- Unexpected exception returns a safe user message plus diagnostic log line without secrets.

Stable failure mapping:

| Error code | HTTP target | Meaning |
|---|---:|---|
| `LEUMITDB_UNAUTHORIZED` | 401 | Missing, invalid, or disabled LeumitDB session. |
| `IBMI_PROFILE_NOT_FOUND` | 404 | Profile absent or not owned by current user. |
| `IBMI_PROFILE_DUPLICATE_NAME` | 409 | Duplicate profile name within owner. |
| `IBMI_PROFILE_INVALID` | 400 | Invalid create/update body. |
| `IBMI_CONNECTION_UNREACHABLE` | 502 | Host/DNS/socket failure before validation. |
| `IBMI_CONNECTION_TIMEOUT` | 502 | Login or socket timeout. |
| `IBMI_AUTH_FAILED` | 502 | IBM i sign-on/security failure for saved credentials. |
| `IBMI_TLS_FAILED` | 502 | TLS/handshake/trust failure. |
| `IBMI_VALIDATION_FAILED` | 502 | Connection opened but `Connection.isValid(...)` returned false. |
| `LEUMITDB_INTERNAL_ERROR` | 500 | Unexpected exception after sanitization. |

No error response, operation event, or log line may contain plaintext IBM i password, encrypted IBM i password, full JDBC properties, session cookies, or authorization headers.

## Curated resources

| Local resource | Use | Curation level |
|---|---|---|
| [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/libraries/jt400/jdbc-verified-facts]] | Exact locally verified JT400/JTOpen class, URL, and property names. | curated local |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/guides/runtime-connection-execution-packet]] | Cold implementation packet with concrete file map, encryption, behavior, and failure handling. | curated local |
| [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/checks/fixture-backed-checks]] | Required no-mock fixture-backed success/failure/no-leak checks. | curated local |

## Purpose

Define backend behavior for IBM i Connection Profiles.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Backend saved data owns persisted records.
- Operation state owns in-flight command progress and logs.
- Active runtime connection state is current-session runtime state.
- Server state cache in the frontend reflects backend responses; it is not a second saved model.

## Contracts

- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec.md|IBM i Connection Profiles Contract Pack]]
- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]
- [[ApplicationShell/LeumitDB/04-contracts/state-and-events]]

## UI behavior

- Backend behavior is surfaced through command results, validation issues, operation events, and query responses.
- Backend code does not directly render UI.
- UI receives disabled states, errors, refresh hints, and result routing through contracts.
- UI shows no custom port input; it may display derived `8471`/`9471` text from TLS state.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Backend check: validation rejects invalid input before save/apply.
- Integration/E2E check: command/API path works against real runtime dependencies where required.
- Fixture-backed/no-mock checks required by this packet:
  - success: real JT400 connection against configured IBM i fixture profile;
  - failure: real JT400 failure path with stable error mapping and unchanged active state;
  - no password leaks: sentinel plaintext/ciphertext absent from responses, active state, operation events, and captured logs.

## Open concerns

- Success checks require a reachable IBM i fixture profile; no real credentials are stored in this spec tree.
- TLS truststore deployment is not fixed here. JTOpen truststore property names are locally visible, but product truststore policy needs a separate decision before TLS fixture rollout.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]
Task row: `IRT-106`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.spec.open` | IBM i Connection Profiles | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.spec.open` | `data-testid="leumitdb.spec.open"; aria-label="Open IBM i Connection Profiles"` |
| `leumitdb.spec.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.spec.refresh` | `data-testid="leumitdb.spec.refresh"` |
| `leumitdb.spec.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.spec.filter.local` | `data-testid="leumitdb.spec.search"` |
| `leumitdb.spec.list` | IBM i Connection Profiles list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.spec.select` | `data-testid="leumitdb.spec.list"; role="tree" or role="table"` |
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

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md` plus row `IRT-106` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-106`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-004-leumitdb-backend-runtime/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/ibmi-connection-profiles` | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]; source spec [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/operation-overlays` | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]]; source spec [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |
| Direct contract dependency `LeumitDB/state-and-events` | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]]; source spec [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]] | requirements input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ActiveRuntimeConnectionView.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ConnectProfileRequest.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ConnectionProfileView.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/CreateConnectionProfileRequest.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/ErrorResponse.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/schemas/UpdateConnectionProfileRequest.schema.json]] | schema input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/api/openapi.yaml]] | OpenAPI input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/commands/connection-profile.commands.yaml]] | command catalog input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/create-missing-password.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/create-with-custom-port.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/invalid/view-leaks-password.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/active-runtime-connection.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/connect-profile-request.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/create-prod.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/profile-view.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/examples/valid/update-default-schema.json]] | fixture/example input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/contract-test-notes]] | contract test input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/executable-checks]] | contract test input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/tests/gap-closure-tests]] | contract test input for `LeumitDB/ibmi-connection-profiles` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java`, `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` plus 4 more | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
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
| GF-IRT-106-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ActiveRuntimeConnectionView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-002 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-003 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ConnectionProfileView.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-004 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/CreateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-005 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/ErrorResponse.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-006 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/ibmiconnectionprofiles/UpdateConnectionProfileRequest.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-007 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/api.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-008 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]] | [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-009 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/operationoverlays/OperationOverlay.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-010 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-011 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/operation-overlays/routing-types.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec]] | [[ApplicationShell/LeumitDB/04-contracts/operation-overlays]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-012 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-106-013 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/state-and-events/product-events.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events/spec]] | [[ApplicationShell/LeumitDB/04-contracts/state-and-events]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
