---
id: resource-leumitdb-ibmi-runtime-connection-execution-packet
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourceResources:
- ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/libraries/jt400/jdbc-verified-facts.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md
- ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/**
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/**
implementationDeps: []
testingDeps:
- reachable IBM i fixture profile for success checks
- no real credentials checked into fixtures
---
# Runtime Connection Execution Packet

This is the cold implementation packet for per-user IBM i connection profiles, profile password encryption, direct JT400 connection testing, and active runtime connection state.

## Non-negotiable user model

- Connection profiles are owned by one LeumitDB user.
- Profile fields are `name`, `host`, `defaultSchema`, `tlsEnabled`, IBM i username, and encrypted IBM i password.
- Profile DTOs and persistence do not expose a custom port. TLS derives the IBM i database host-server port: `false -> 8471`, `true -> 9471`.
- IBM i username/password are entered in the Connections activity and saved in the selected profile. There is no magic credential source and no alternate credential path.
- Active runtime connection state is scoped to the logged-in LeumitDB user/frontend server-side HTTP session. The product assumes one browser window per user.
- `connect` opens/validates direct JT400 JDBC access before storing active state. It does not import metadata.

## Concrete Java file map

### Profile persistence and API boundary

| Target file | Responsibility |
|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/IbmiConnectionProfile.java` | Domain record with `id`, `ownerUserId`, optional `ownerUsername` display value, `name`, `host`, `defaultSchema`, `tlsEnabled`, `ibmiUsername`, `ibmiPasswordEncrypted`, `createdAt`, `updatedAt`. No plaintext password field. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/IbmiConnectionProfileRepository.java` | Owner-scoped repository interface: list, find, insert, update mutable fields, delete, exists by `(ownerUserId, name)`. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/JdbcIbmiConnectionProfileRepository.java` | Plain JDBC `DataSource` implementation using the contract SQL table `leumitdb_connection_profiles`; every read/update/delete includes `owner_user_id = ?`. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/IbmiConnectionProfileRowMapper.java` | Maps rows to `IbmiConnectionProfile`; never maps encrypted password into DTOs. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/IbmiConnectionProfileService.java` | Transaction boundary for create/list/read/update/delete/test/connect/disconnect/current-active. Resolves current LeumitDB user before repository calls. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/ConnectionProfileController.java` | REST adapter for `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/api/openapi.yaml`. Uses generated `com.leumitdb.connections.dto/**` DTOs. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/ConnectionProfileDtoMapper.java` | Converts domain to `ConnectionProfileView`, `ActiveRuntimeConnectionView`, and `ConnectionTestResult`; emits `passwordSet` only. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/ConnectionProfileExceptionHandler.java` | Maps profile/JT400 exceptions to `ErrorResponse` without secrets. |

### Password encryption and redaction

| Target file | Responsibility |
|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/crypto/IbmiPasswordEncryptor.java` | Interface: `encrypt(UUID ownerUserId, UUID profileId, char[] plaintext)` and `decryptToChars(UUID ownerUserId, UUID profileId, String ciphertext)`; caller clears char arrays after use. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/crypto/AesGcmIbmiPasswordEncryptor.java` | JDK-only AES/GCM/NoPadding implementation. Envelope: `v1:<keyId>:<base64url(nonce)>:<base64url(ciphertextAndTag)>`. 96-bit nonce, 128-bit tag, random nonce per encryption, associated data from owner user id and profile id. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/crypto/IbmiPasswordCryptoProperties.java` | Required backend config binding for active 32-byte base64 AES key plus non-secret key id and optional decrypt-only old keys; application startup fails if active key config is missing. This is an encryption key, not an IBM i credential source. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/crypto/SecretChars.java` | AutoCloseable wrapper for decrypted password chars; `toString()` returns `[REDACTED]`; `close()` zeroes the buffer. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/PasswordRedactor.java` | Sanitizes operation logs, exception details, JDBC URL/property debug summaries, and `ErrorResponse` messages. |

### JT400 JDBC assembly and connection testing

| Target file | Responsibility |
|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiJdbcConnectionSpec.java` | Immutable runtime spec derived from one owned profile plus decrypted `SecretChars`: host, defaultSchema, tlsEnabled, derivedPort, username, password chars. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiJdbcRuntimeProperties.java` | Backend config defaults: `loginTimeoutSeconds=15`, `socketTimeoutMillis=30000`, `validationTimeoutSeconds=10`. Not user-editable profile fields. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/Jt400DriverRegistrar.java` | Registers or verifies `com.ibm.as400.access.AS400JDBCDriver` once. No credentials. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiJdbcUrlBuilder.java` | Builds `jdbc:as400://{host}:{port}/{defaultSchema}`. Brackets IPv6 literals. Does not append semicolon properties or passwords. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiJdbcPropertiesFactory.java` | Builds `Properties` with exact verified JT400 names used by this scope: `user`, `password`, `secure`, `prompt`, `login timeout`, `socket timeout`. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiJdbcConnectionFactory.java` | Opens `DriverManager.getConnection(url, properties)`. Ensures no logging of raw properties. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiConnectionTester.java` | Opens a connection, calls `Connection.isValid(validationTimeoutSeconds)`, closes it, and returns success or throws mapped failure. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/Jt400FailureClassifier.java` | Classifies `SQLException`, cause-chain `AS400SecurityException`, timeout, TLS, DNS, and validation failures into stable LeumitDB error codes. |

### Active runtime connection state

| Target file | Responsibility |
|---|---|
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/runtime/ActiveRuntimeConnectionState.java` | Session state record: `userId`, `connectionProfileId`, optional `connectionProfileName`, `connectedAt`, `lastValidatedAt`. No host, username, password, encrypted password, or JDBC `Connection`. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/runtime/ActiveRuntimeConnectionStore.java` | Interface: get/set/clear/clearIfMatches for the current LeumitDB session. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/runtime/HttpSessionActiveRuntimeConnectionStore.java` | Stores one `ActiveRuntimeConnectionState` in the authenticated browser `HttpSession`; rejects state if user id does not match current session. |
| `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/runtime/ActiveRuntimeConnectionService.java` | Coordinates current-active view, clear-on-delete, and lookup for metadata import/refresh. If profile disappeared, clears state and returns none. |

## Persistence rules

Use the contract table from `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/persistence/connection-profiles.sql`.

Implementation requirements:

- Primary key is profile `id`; uniqueness is `(owner_user_id, name)`.
- Create/update accepts plaintext IBM i password only in request DTOs, encrypts before repository call using the AES-GCM envelope and associated data, and clears plaintext buffers promptly.
- Writes always use the active key id; old keys are decrypt-only for rotation.
- Update replaces `ibmi_password_encrypted` only when `ibmiPassword` is present.
- Read/list DTOs include `ibmiUsername` and `passwordSet=true`; they never include plaintext or encrypted password.
- Delete clears active runtime state only when the current session state points at the deleted profile name.
- Active runtime state is not persisted in `leumitdb_connection_profiles`.

## JDBC URL and property assembly

Given profile:

```text
host = ibmi.example.local
defaultSchema = BILLING
tlsEnabled = true
ibmiUsername = IBMUSER
ibmiPasswordEncrypted = v1:k2026a:...
```

Derived runtime spec:

```text
derivedPort = 9471
jdbcUrl = jdbc:as400://ibmi.example.local:9471/BILLING
```

Properties:

```text
user = IBMUSER
password = <decrypted IBM i password, never logged>
secure = true
prompt = false
login timeout = 15
socket timeout = 30000
```

For `tlsEnabled=false`, `derivedPort = 8471` and `secure = false`.

No DTO, command input, table column, or runtime property accepts a user-entered port.

## Behavior matrix

| Operation | Behavior | Active state effect | Secret handling |
|---|---|---|---|
| create profile | Validate owner session and fields; encrypt `ibmiPassword`; insert owner-scoped row. | none | Plaintext password accepted only in request scope; response has `passwordSet`. |
| update profile | Validate owned row; update mutable fields; replace encrypted password only when new password provided. | active profile name remains if same profile is active | Response never returns plaintext/ciphertext. |
| list/read profile | Owner-scoped lookup; map rows to views. | none | Encrypted password not selected into DTO mapping. |
| test profile | Load owned profile; decrypt; open direct JT400 JDBC; call `Connection.isValid(10)`; close. | none, even on success | Logs use safe descriptor `{owner, profile, host, defaultSchema, tls, derivedPort}` only. |
| connect profile | Run the same direct JT400 validation as `test`. Only after success, write `ActiveRuntimeConnectionState` for current session. | sets selected profile; previous active state remains unchanged if validation fails | No password in active state. |
| disconnect | Clear current session active state. Idempotent. | clears state | no secrets |
| delete active profile | Delete owned row and clear active state if it matches the deleted name. | clears only current user's/session's matching state | no secrets |
| current active | Return `ActiveRuntimeConnectionView` for current session if profile still exists. | clears stale state if profile was deleted | no secrets |

## Failure mapping

| Failure | HTTP/status target | `errorCode` | User message rule | Log rule |
|---|---|---|---|---|
| Missing/invalid LeumitDB session | `401` | `LEUMITDB_UNAUTHORIZED` | Session required. | No IBM i facts. |
| Profile not owned by current user or absent | `404` | `IBMI_PROFILE_NOT_FOUND` | No profile with this name exists for the current user. | Log owner + profile only. |
| Duplicate profile name for owner | `409` | `IBMI_PROFILE_DUPLICATE_NAME` | Profile name already exists. | Log owner + profile only. |
| Invalid request field | `400` | `IBMI_PROFILE_INVALID` | Field-specific validation message. | Do not echo password value. |
| JT400 host/DNS/socket/login timeout | `502` | `IBMI_CONNECTION_UNREACHABLE` or `IBMI_CONNECTION_TIMEOUT` | IBM i connection failed. Check host, TLS, and network. | Include host, derived port, class, SQLState/vendorCode when safe; no password. |
| JT400 authentication/security failure | `502` | `IBMI_AUTH_FAILED` | IBM i sign-on failed for the saved profile credentials. | Include exception class only; do not include password or decrypted credential. |
| TLS handshake/certificate failure | `502` | `IBMI_TLS_FAILED` | TLS connection failed for the selected profile. | Include derived port and sanitized cause class. |
| `Connection.isValid(...)` returns false | `502` | `IBMI_VALIDATION_FAILED` | IBM i connection opened but validation failed. | Include safe descriptor only. |
| Unexpected exception | `500` | `LEUMITDB_INTERNAL_ERROR` | Safe generic message. | Sanitized stack/diagnostic id only. |

Before emitting any `ErrorResponse` or operation log detail, pass text through `PasswordRedactor` with these forbidden values: request password, decrypted password, encrypted password, and JDBC `Properties.toString()` output.

## Logging and diagnostics contract

Allowed diagnostic fields:

- LeumitDB username.
- Profile name.
- Host.
- Default schema.
- `tlsEnabled`.
- Derived port.
- Stable `errorCode`.
- Exception class name.
- SQLState/vendor code when available and sanitized.
- Correlation/operation id.

Forbidden diagnostic fields:

- `ibmiPassword` plaintext.
- `ibmiPasswordEncrypted` ciphertext.
- Encryption keys.
- Full JDBC properties map.
- JDBC URL with semicolon properties.
- Authorization/session cookie values.
- Alternate credential mechanisms.

## Implementation handoff order

1. Add crypto interfaces and AES-GCM implementation.
2. Add profile domain/repository using contract SQL.
3. Add JT400 URL/properties factory and driver registrar.
4. Add connection tester and failure classifier.
5. Add active runtime store/service.
6. Add controller/command adapter mappings to generated DTOs.
7. Add fixture-backed integration checks from [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/checks/fixture-backed-checks]].


## Inputs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/libraries/jt400/jdbc-verified-facts]]
