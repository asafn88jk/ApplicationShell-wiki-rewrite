---
id: resource-leumitdb-jt400-jdbc-verified-facts
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: spec-local
sourceKind: local-source
sourcePath: /home/anahum/git/JTOpen/src/main/java/com/ibm/as400/access/AS400JDBCDriver.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/**
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/jdbc/**
implementationDeps: []
testingDeps: []
---
# JT400 JDBC Verified Facts

This resource pins the exact local JTOpen/JT400 facts that the LeumitDB IBM i connection-profile backend may use. Facts not verified from the local source tree or local Maven artifact are marked as **needs verification**.

## What to keep

- Use JTOpen/JT400 JDBC through `AS400JDBCDriver` and standard `java.sql.Connection`.
- Build URLs as `jdbc:as400://{host}:{derivedPort}` when `defaultSchema` is blank, and `jdbc:as400://{host}:{derivedPort}/{defaultSchema}` only when `defaultSchema` is non-blank.
- Pass username/password through `Properties`, not the URL.
- Use `Connection.isValid(seconds)` for connection testing.

## Local evidence checked

| Evidence | Checked item | Verified use |
|---|---|---|
| Maven artifact | local Maven artifact for `net.sf.jt400:jt400:21.0.6` | The backend dependency is `net.sf.jt400:jt400:21.0.6`; jar contains the JDBC classes below. |
| Backend dependency declaration | `ApplicationShell/LeumitDB/06-backend/exact-backend-architecture/spec.md` | Pins `jt400.version` to `21.0.6`. |
| JDBC driver source | `AS400JDBCDriver.java` in local JTOpen checkout | Documents and implements the `jdbc:as400://...` URL grammar and uses `DriverManager` connection flow. |
| JDBC URL parser source | `JDDataSourceURL.java` in local JTOpen checkout | Parses `host:port`, default schema path, and semicolon properties. |
| JDBC property source | `JDProperties.java` in local JTOpen checkout | Defines the exact JDBC property names and default strings. |
| JDBC data-source source | `AS400JDBCDataSource.java` in local JTOpen checkout | Documents setter units and behavior for `prompt`, `secure`, login timeout, and socket timeout. |
| JDBC connection source | `AS400JDBCConnectionImpl.java` in local JTOpen checkout | Implements `Connection.isValid(int)` with seconds-based validation timeout. |

## Classes and packages

| Concern | Exact class/package | Curation status | Notes |
|---|---|---|---|
| JDBC driver | `com.ibm.as400.access.AS400JDBCDriver` | verified local jar + source | Register once or rely on JDBC service loading; implementation can still instantiate/register deterministically. |
| JDBC connection interface | `com.ibm.as400.access.AS400JDBCConnection` | verified local jar + source | Exposes `isValid(int)` through standard `java.sql.Connection`. Backend should type against `java.sql.Connection`. |
| JDBC connection implementation | `com.ibm.as400.access.AS400JDBCConnectionImpl` | verified local source | `isValid(int)` sends a driver test-connection request; use `Connection.isValid(validationTimeoutSeconds)` rather than a guessed validation query. |
| Security exception | `com.ibm.as400.access.AS400SecurityException` | verified local jar | Use only for cause-chain classification; do not expose raw message if it contains secrets or server internals. |
| Data source | `com.ibm.as400.access.AS400JDBCDataSource` | verified local source | Optional. Lane C connection factory uses `DriverManager` for a smaller surface. |
| Native `AS400`/`SecureAS400` | `com.ibm.as400.access.AS400` / `SecureAS400` | verified local overview/source context, not used directly here | Direct connection-profile connect/test stays JDBC-only. Do not add alternate credential paths. |

## JDBC URL assembly

Local JTOpen source documents this grammar:

```text
jdbc:as400://system-name/default-schema;properties
```

LeumitDB assembles the URL with an explicit derived database host-server port and no semicolon password properties. The default schema path segment is optional and must be omitted when the profile default schema is blank:

```text
jdbc:as400://{host}:{derivedPort}
jdbc:as400://{host}:{derivedPort}/{defaultSchema}
```

Rules:

- `derivedPort = 8471` when `tlsEnabled=false`.
- `derivedPort = 9471` when `tlsEnabled=true`.
- `{defaultSchema}` is the profile `defaultSchema` path segment, not the JTOpen `database name` property. It is optional; blank input means no path segment, not a validation error.
- Password must be passed through `Properties`, never appended to the URL.
- `JDDataSourceURL` locally verifies that `host:port` is parsed and that IPv6 host strings can be bracketed. The implementation must bracket IPv6 literals before URL assembly.

## JDBC properties to set

| Property name | Value source | Backend value | Local verification | Notes |
|---|---|---|---|---|
| `user` | profile `ibmiUsername` | profile value | `JDProperties.USER_ = "user"` | IBM i username comes only from the selected saved profile. |
| `password` | decrypted profile password | decrypted profile value | `JDProperties.PASSWORD_ = "password"` | Exists only inside connection-open scope. Never log it. |
| `secure` | profile `tlsEnabled` | `"true"` or `"false"` | `JDProperties.SECURE_ = "secure"`; `AS400JDBCDataSource#setSecure(boolean)` | Must agree with derived port rule. |
| `prompt` | backend policy | `"false"` | `JDProperties.PROMPT_ = "prompt"`; data-source docs say false fails instead of prompting | Backend must not show sign-on UI or ask another credential source. |
| `login timeout` | backend config | default `15` seconds | property name verified; `AS400JDBCDriver` multiplies property by 1000 | Backend-owned default. Override only through backend config, not profile DTO. |
| `socket timeout` | backend config | default `30000` milliseconds | property name verified; driver treats property as milliseconds | Backend-owned default. Override only through backend config, not profile DTO. |

## Properties intentionally not set by Lane C profiles

| Property | Status | Reason |
|---|---|---|
| `portNumber` | verified property, not used | DTO has no port. Use URL `host:derivedPort` from TLS only. |
| `database name` | verified property, not used | It targets a relational database directory entry and is not the profile default schema. |
| `libraries` | verified property, not used | Library-list behavior is not a profile field in this model. |
| `naming` | verified property, not used | JDBC naming mode is not a profile field in this model. |
| `ccsid` and bidi-related properties | verified family, not used | CCSID and bidi settings are not profile fields in this model. |
| `metadata source` | verified property, not set by connect/test | Metadata import can decide this separately if a later packet requires it. |
| `extended metadata` | verified property, not set by connect/test | Metadata import can decide this separately if a later packet requires it. |
| `secure current user` | verified property, not used | Would imply current-user behavior; LeumitDB uses explicit IBM i username/password from the profile. |
| Alternate credential flows | not part of Lane C | The user model explicitly allows only IBM i username/password in connection profiles. |

## Needs verification

- A live IBM i fixture is still required to prove the selected default timeouts are operationally acceptable for LeumitDB networks.
- The TLS certificate/truststore deployment path is not fixed by this profile packet. JTOpen property names `tls truststore` and `tls truststore password` exist locally, but no LeumitDB truststore policy is specified here.
- The 8471/9471 port rule is a LeumitDB product rule and is also present in local IBM i research notes; Lane C did not prove it with a live host connection.
