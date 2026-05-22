---
id: resource-leumitdb-ibmi-connection-profile-fixture-backed-checks
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: verification-plan
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourceResources:
- ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/guides/runtime-connection-execution-packet.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md
targetImplFiles: []
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/**
implementationDeps: []
testingDeps:
- reachable IBM i fixture profile for success checks
- log capture test utility
---
# Fixture-Backed Checks

These checks are no-mock checks: they use the real JT400 driver path and fixture data. They may be skipped only when the IBM i fixture is not configured; they must not be replaced with mocked `Connection`, mocked `DriverManager`, or mocked JT400 classes.

## Fixture configuration

Create implementation test fixture support under the backend test tree:

| Future file | Purpose |
|---|---|
| `ApplicationShell/backend/src/test/resources/ibmi-fixtures/connection-profile-success.fixture.json` | Non-secret profile shape for a reachable IBM i test server. Values may reference environment variables; no real password in git. |
| `ApplicationShell/backend/src/test/resources/ibmi-fixtures/connection-profile-failure.fixture.json` | Non-secret profile shape for deterministic failure paths such as unroutable host or TLS mismatch. |
| `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/profile/fixture/IbmiConnectionFixture.java` | Loads fixture files and resolves environment-backed secrets only during test execution. |

Example success fixture shape:

```json
{
  "enabledEnv": "LEUMITDB_IBMI_FIXTURE_ENABLED",
  "ownerUsername": "fixture-user",
  "name": "FIXTURE_SUCCESS",
  "hostEnv": "LEUMITDB_IBMI_HOST",
  "defaultSchemaEnv": "LEUMITDB_IBMI_DEFAULT_SCHEMA",
  "tlsEnabledEnv": "LEUMITDB_IBMI_TLS_ENABLED",
  "ibmiUsernameEnv": "LEUMITDB_IBMI_USERNAME",
  "ibmiPasswordEnv": "LEUMITDB_IBMI_PASSWORD"
}
```

Example failure fixture shape:

```json
{
  "ownerUsername": "fixture-user",
  "name": "FIXTURE_UNREACHABLE",
  "host": "203.0.113.254",
  "defaultSchema": "BILLING",
  "tlsEnabled": false,
  "ibmiUsername": "NOLOGIN",
  "ibmiPassword": "leak-sentinel-failure-password",
  "expectedErrorCode": "IBMI_CONNECTION_TIMEOUT"
}
```

`203.0.113.0/24` is documentation address space. The implementation test must set short backend-owned timeouts when using this fixture so the check is deterministic.

## Required no-mock checks

| Check id | Future test file | Path | Required assertions |
|---|---|---|---|
| `TEST-ibmi-profile-jt400-success` | `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/jdbc/IbmiJdbcConnectionFactoryIT.java` | Real `AS400JDBCDriver` + fixture profile | Builds URL with derived port; opens JT400 connection; `Connection.isValid(validationTimeoutSeconds)` returns true; connection closes; no active state changes when run through `test`. |
| `TEST-ibmi-profile-jt400-failure` | `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/jdbc/IbmiJdbcConnectionFailureIT.java` | Real `AS400JDBCDriver` + failure fixture | Failure maps to stable `ErrorResponse.errorCode`; `connect` does not overwrite existing active runtime state on failure; exception detail is sanitized. |
| `TEST-ibmi-profile-encryption-envelope` | `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/profile/crypto/IbmiPasswordEncryptorIT.java` | Real AES-GCM encryptor | Ciphertext matches `v1:<keyId>:...`, decrypt requires matching owner/profile associated data, old keys decrypt only, active key writes new ciphertext, and missing active key fails startup. |
| `TEST-ibmi-profile-no-password-leaks` | `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/profile/ConnectionProfileSecretLeakIT.java` | Real service/controller path + log capture | Create/update/test/connect responses, operation logs, captured application logs, exception messages, and active-state views do not contain plaintext sentinel, encrypted ciphertext, key ids, keys, JDBC properties, or session cookies. |
| `TEST-ibmi-profile-active-session-state` | `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/profile/runtime/ActiveRuntimeConnectionStoreIT.java` | Real HTTP/session store | Active profile is scoped to current authenticated session/user; disconnect clears only that state; deleting active profile clears matching state; stale active profile clears on read. |

## Success check target snippet

```java
@Test
@Tag("ibmi-fixture")
void opensAndValidatesReachableFixtureProfile() {
    IbmiConnectionFixture fixture = IbmiConnectionFixture.requireEnabled();
    IbmiConnectionProfile profile = fixture.toEncryptedProfile(encryptor);

    IbmiConnectionTestResult result = tester.test(profile);

    assertThat(result.success()).isTrue();
    assertThat(urlBuilder.derivedPort(profile)).isEqualTo(profile.tlsEnabled() ? 9471 : 8471);
    assertThat(activeRuntimeConnectionStore.current()).isEmpty();
}
```

## Failure check target snippet

```java
@Test
void failedConnectDoesNotReplaceExistingActiveProfile() {
    activeRuntimeConnectionStore.setActive("fixture-user", "KNOWN_GOOD");
    IbmiConnectionProfile unreachable = failureFixture.toEncryptedProfile(encryptor);

    ErrorResponse response = assertThrowsMappedError(
            () -> service.connect("fixture-user", unreachable.name()));

    assertThat(response.errorCode()).isIn("IBMI_CONNECTION_TIMEOUT", "IBMI_CONNECTION_UNREACHABLE");
    assertThat(activeRuntimeConnectionStore.current().orElseThrow().connectionProfileName())
            .isEqualTo("KNOWN_GOOD");
}
```

## No password leak check target snippet

```java
@Test
void failedConnectionDoesNotLeakPlaintextOrCiphertext() {
    String sentinelPassword = "leak-sentinel-" + UUID.randomUUID();
    IbmiConnectionProfile profile = fixtureProfileWithPassword(sentinelPassword);
    String ciphertext = profile.ibmiPasswordEncrypted();

    ErrorResponse response = assertThrowsMappedError(() -> service.test("fixture-user", profile.name()));
    String allLogs = capturedLogs.text();

    assertThat(response.toString()).doesNotContain(sentinelPassword, ciphertext);
    assertThat(allLogs).doesNotContain(sentinelPassword, ciphertext);
    assertThat(service.currentActive("fixture-user")).doesNotContainPasswordFields();
}
```

## Gate rule

The implementation is not complete until:

- Success check has run against a configured reachable IBM i fixture at least once in the target environment.
- Failure check has run without mocks and completes within the configured timeout budget.
- Encryption envelope check verifies key id and owner/profile associated data behavior.
- No-password-leak check uses a unique sentinel value and proves responses/logs/active state do not contain it, ciphertext, key material, JDBC properties, or session cookies.


## Inputs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/guides/runtime-connection-execution-packet]]
