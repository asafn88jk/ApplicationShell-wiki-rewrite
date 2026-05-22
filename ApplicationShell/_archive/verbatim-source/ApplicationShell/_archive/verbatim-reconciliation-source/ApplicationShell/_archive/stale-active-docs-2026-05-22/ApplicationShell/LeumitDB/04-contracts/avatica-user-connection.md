---
id: leumitdb-avatica-user-connection
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/avatica-login-query-guide.md
testingDeps: []
---

# Avatica User Connection

External users connect with the Avatica remote JDBC driver.

The URL selects:

- published virtual database id;
- IBM i connection profile name.

The Avatica username/password authenticates the LeumitDB user.

The selected IBM i connection profile supplies IBM i username/password for backend access to IBM i.

## JDBC URL

```text
jdbc:avatica:remote:url=http://localhost:8765/avatica/{virtualDatabaseId}/{connectionProfileName};serialization=protobuf;authentication=BASIC;avatica_user={leumitdbUser};avatica_password={leumitdbPassword}
```

Example:

```text
jdbc:avatica:remote:url=http://localhost:8765/avatica/claims/PROD;serialization=protobuf;authentication=BASIC;avatica_user=asaf;avatica_password=secret
```

Meaning:

```text
claims -> published virtual database id
PROD   -> IBM i connection profile named PROD owned by LeumitDB user asaf
asaf   -> LeumitDB user
secret -> LeumitDB password
```

## Java Client

```java
package example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public final class LeumitDbAvaticaClient {
    public static void main(String[] args) throws Exception {
        Class.forName("org.apache.calcite.avatica.remote.Driver");

        String url = "jdbc:avatica:remote:"
                + "url=http://localhost:8765/avatica/claims/PROD;"
                + "serialization=protobuf;"
                + "authentication=BASIC;"
                + "avatica_user=asaf;"
                + "avatica_password=secret";

        try (Connection connection = DriverManager.getConnection(url);
             Statement statement = connection.createStatement();
             ResultSet rows = statement.executeQuery("select * from BILLING.CLAIMS fetch first 10 rows only")) {
            while (rows.next()) {
                System.out.println(rows.getObject(1));
            }
        }
    }
}
```

## JDBC Tool Fields

Use these values in a JDBC client that accepts driver class and URL.

```text
Driver class: org.apache.calcite.avatica.remote.Driver
JDBC URL: jdbc:avatica:remote:url=http://localhost:8765/avatica/claims/PROD;serialization=protobuf;authentication=BASIC;avatica_user=asaf;avatica_password=secret
User field: leave empty
Password field: leave empty
```

If the client insists on separate user/password fields, use:

```text
JDBC URL: jdbc:avatica:remote:url=http://localhost:8765/avatica/claims/PROD;serialization=protobuf;authentication=BASIC
User: asaf
Password: secret
```

The LeumitDB JDBC helper must convert separate fields to Avatica properties:

```java
package com.leumitdb.client;

import java.util.Properties;

public final class AvaticaClientProperties {
    public Properties basic(String username, String password) {
        Properties properties = new Properties();
        properties.setProperty("authentication", "BASIC");
        properties.setProperty("avatica_user", username);
        properties.setProperty("avatica_password", password);
        return properties;
    }
}
```

## Resources

- [[ApplicationShell/LeumitDB/04-contracts/resources/guides/avatica-login-query-guide]]

## Contract pack

Artifacts live under [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]].

- Schema: [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/schemas/AvaticaJdbcConnection.schema.json]] defines JDBC driver/url field shape for user-facing helpers.
- Rules/examples: [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/rules/avatica-user-connection-rules.md]], [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/examples/java/LeumitDbAvaticaClient.java]], and [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/examples/jdbc-tool-fields.yaml]] preserve LeumitDB-only Avatica credentials.
- Tests/codegen: [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/contract-test-notes.md]] and [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]].
- Unknowns are tracked in [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/open-gaps.md]].

## Purpose

Define the boundary model for Avatica User Connection.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Contract data is passed across the declared boundary.
- Long-lived application data stays in backend saved data or server state cache.
- UI-only flags stay in component state or shell store.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- This spec does not directly render UI unless referenced by a frontend spec.
- UI behavior is implemented by shell components, editor surfaces, Panel, OverlayHost, and toast according to the consuming spec.

## Failure behavior

- Invalid payloads are rejected at the boundary.
- Unknown ids, missing registrations, or unsupported kinds fail startup or command validation.
- Backend failures return typed errors; UI must not infer success from partial data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Contract validation check: required fields, ids, and enum values are enforced.
- Startup check: references to registries, commands, surfaces, and bindings resolve.

## RPK-003 contract/codegen remediation addendum — 2026-05-20

Disposition: `satisfied` for `IRT-041`. This addendum is contract remediation only; it changes no product source and raises no readiness above `contracted`.

### Scope and consumers

- Bounded slice: Avatica user connection contract for LeumitDB contract/codegen consumers.
- In scope: local schemas, API/command manifests, examples, generated target declarations, acceptance checks, and validation routing for [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]].
- Out of scope: handwritten product implementation, runtime service classes, UI component files, database migrations, and any generator implementation beyond the local codegen safety check.
- Direct consumers: [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]], [[ApplicationShell/codegen/README]], and future executable packets that cite this note.

### Applicability and explicit N/A

| Area | Disposition |
|---|---|
| UI/shell placement | N/A: this contract/codegen note renders no UI. Concrete controls and shell placement, when relevant, are carried by [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]] and [[ApplicationShell/LeumitDB/05-frontend/management-screens]]. |
| Backend/runtime behavior | Applies to consuming backend/API/DTO boundaries only; RPK-003 changes specs, not handwritten backend classes. Generated backend target paths, if any, are listed below and must not be hand edited. |
| SHACL/Jena | N/A: validation is JSON Schema/OpenAPI/command/product/security/persistence validation; no semantic graph shapes are evaluated by this contract pack. |

### Command/API contract map

| Command/API | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Avatica JDBC connection boundary | external JDBC client opens connection | JDBC tool/client or management copy helper | `/avatica/{virtualDatabaseId}/{connectionProfileName}` Avatica endpoint | URL parts / JDBC properties | connection accepted or typed Avatica error | backend loads published VDB and owned IBM i profile after LeumitDB auth | `AVATICA_BAD_URL`, `AVATICA_LOGIN_FAILED`, `AVATICA_PROFILE_NOT_FOUND`, `AVATICA_VDB_NOT_PUBLISHED` |

Auth/session/CSRF rule: browser REST calls use the current LeumitDB HTTP session when an endpoint is named; command-runtime entries require the current authenticated user unless the row says login/anonymous. External JDBC/Avatica calls use Avatica BASIC properties and do not use the browser session.

### State ownership map

| State item | Owner | Init source | Update path | Persistence | Reset/invalidated by | Tests |
|---|---|---|---|---|---|---|
| Avatica client credential properties | external JDBC client and backend authenticator | tool fields or JDBC `Properties` | Avatica BASIC auth request | ephemeral request only | new JDBC connection | contract examples and Avatica login checks |

### Exact generated target paths

Generated output is limited to the roots allowed by [[ApplicationShell/codegen/README]]. Current codegen is a safety stub: target paths below are declared layout, not evidence that files already exist.

| Target path | Source manifest | Generator command | Edit policy |
|---|---|---|---|
| `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |
| `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java` | `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml` | `pnpm --dir ApplicationShell/frontend codegen:contracts` (current safety stub writes nothing) | Generated-only path; do not hand edit; consumers import only after generator support lands and files are committed. |

### Dependency impact

| Dependency | Version/source | First consumer | If this changes | Coupled files/tests | Command |
|---|---|---|---|---|---|
| [[ApplicationShell/codegen/README]] | current vault codegen policy | `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen` | Codegen root, command, or generated-root rules change all target paths in this addendum. | codegen manifests and generated roots | `pnpm --dir ApplicationShell/frontend codegen:check` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection` local artifacts | current vault schemas/API/commands/examples/tests | this contract pack | Schema/API/command changes require examples, tests, generated target declarations, and consuming specs to move together. | pack tests and examples | `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/avatica-user-connection --max-errors 120` |
| Calcite Avatica remote driver | backend Maven property `avatica.version` | Avatica JDBC client examples | Version or auth property changes require examples and generated helper DTOs to move together. | linked specs/tests and generated target manifests | local pack tests plus packet validation commands |

### Offline DTO/API example

Local fixture: `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/examples/jdbc-tool-fields.yaml`.

```yaml
driverClass: org.apache.calcite.avatica.remote.Driver
preferred:
  jdbcUrl: jdbc:avatica:remote:url=http://localhost:8765/avatica/claims/PROD;serialization=protobuf;authentication=BASIC
  userProperty: avatica_user
  user: asaf
  passwordProperty: avatica_password
  passwordFromEnvironment: LEUMITDB_PASSWORD
discouragedScrubbedFixtureOnly:
  urlWithPasswordPlaceholder: jdbc:avatica:remote:url=http://localhost:8765/avatica/claims/PROD;serialization=protobuf;authentication=BASIC;avatica_user=asaf;avatica_password=${LEUMITDB_PASSWORD}
notes:
  - User/password fields are LeumitDB credentials.
  - Prefer separate JDBC properties or tool fields instead of copying a URL containing a password.
  - All-in-one URLs with avatica_password are for scrubbed local fixtures only.
  - IBM i credentials are selected from the named owned connection profile on the backend.
```

External citations are optional only; the local artifacts above are sufficient for cold implementation of this contract boundary.

### Preset acceptance criteria

- [ ] AC-IRT-041-001: The generated target paths for `avatica-user-connection` stay under the generated roots allowed by [[ApplicationShell/codegen/README]] and are checked by `pnpm --dir ApplicationShell/frontend codegen:check`.
- [ ] AC-IRT-041-002: Local schemas/API/command manifests and valid/invalid fixtures for `avatica-user-connection` produce deterministic pass/fail outcomes through the pack tests or resource-standard validator.
- [ ] AC-IRT-041-003: Consuming packets map every runtime/UI/backend/SHACL category either to the rows above or to an explicit local successor spec before editing product code.

### Verification commands

```bash
git diff --check -- ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md
pnpm --dir ApplicationShell/frontend codegen:check
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/04-contracts/avatica-user-connection --max-errors 120
```

## Required generated files manifest — 2026-05-20

Task row: `IRT-041`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-003-leumitdb-contracts-codegen/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct contract dependency `LeumitDB/avatica-user-connection` | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]; source spec [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]; manifest [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | This spec may consume generated declarations from this direct dependency only after generated output is committed or a successor packet chooses handwritten consumers. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/requirements]] | requirements input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/schemas/AvaticaJdbcConnection.schema.json]] | schema input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/examples/jdbc-tool-fields.yaml]] | fixture/example input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/contract-test-notes]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/executable-checks]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |
| [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/tests/gap-closure-tests]] | contract test input for `LeumitDB/avatica-user-connection` | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java`, `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | `pnpm --dir ApplicationShell/frontend codegen:check` plus contract-pack validators. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-041-001 | `ApplicationShell/backend/src/main/generated/java/com/applicationshell/generated/leumitdb/avaticauserconnection/AvaticaClientProperties.java` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |
| GF-IRT-041-002 | `ApplicationShell/frontend/src/generated/contracts/leumitdb/avatica-user-connection/index.ts` | Required target declaration for generated-consumer implementation; not evidence of an existing generated file. | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]] | [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]] | `pnpm --dir ApplicationShell/frontend codegen:contracts` | Generated-only; never hand edit. Consumers must import only after generator output is committed or explicitly use handwritten adapters in their own manifest. | `pnpm --dir ApplicationShell/frontend codegen:check` validates root, duplicate ownership, and target layout; it does not prove file existence. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
