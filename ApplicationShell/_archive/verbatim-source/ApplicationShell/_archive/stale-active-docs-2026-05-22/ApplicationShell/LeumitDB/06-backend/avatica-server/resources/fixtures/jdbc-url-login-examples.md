---
id: resource-leumitdb-avatica-jdbc-url-login-fixtures
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: fixture-pack
curationMode: authored-fixture
resourceScope: spec-local
sourceKind: generated
sourcePath: ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md
targetImplFiles: []
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/avatica/**
implementationDeps: []
testingDeps: []
---
# Avatica JDBC URL And Login Examples

These examples use LeumitDB credentials for Avatica login. They do not include IBM i usernames or IBM i passwords.

## Fixture classification

This file is a contract example pack with a smoke-reference URL. It documents URL shape and credential placement. It does not seed runtime state by itself. Runtime no-mock smoke still requires users, a connection profile, a published virtual database, and Avatica server readiness from [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]].

## What to keep

- Canonical Avatica URL shape includes virtual database id and connection profile name in the path.
- Avatica login uses LeumitDB username/password.
- IBM i profile credentials never appear in URL examples.

## Canonical URL With Credentials In Properties

```text
jdbc:avatica:remote:url=http://localhost:8765/avatica/claims-prod/PROD;serialization=PROTOBUF;authentication=BASIC
```

```properties
avatica_user=asaf
avatica_password=${LEUMITDB_PASSWORD}
```

## Discouraged All-In-One URL Fixture

Use only for scrubbed contract fixtures and local smoke tests where logs are scrubbed. Do not show this as the canonical copy example:

```text
jdbc:avatica:remote:url=http://localhost:8765/avatica/claims-prod/PROD;serialization=PROTOBUF;authentication=BASIC;avatica_user=asaf;avatica_password=${LEUMITDB_PASSWORD}
```

## Java Smoke Connection

```java
Class.forName("org.apache.calcite.avatica.remote.Driver");

String url = "jdbc:avatica:remote:"
    + "url=http://localhost:8765/avatica/claims-prod/PROD;"
    + "serialization=PROTOBUF;"
    + "authentication=BASIC";

Properties props = new Properties();
props.setProperty("avatica_user", "asaf");
props.setProperty("avatica_password", System.getenv("LEUMITDB_PASSWORD"));

try (Connection c = DriverManager.getConnection(url, props);
     Statement s = c.createStatement();
     ResultSet rs = s.executeQuery("SELECT CLAIM_ID, STATUS, AMOUNT FROM BILLING.CLAIMS FETCH FIRST 5 ROWS ONLY")) {
  while (rs.next()) {
    System.out.println(rs.getObject("CLAIM_ID"));
  }
}
```

## JDBC Tool Fields

| Tool field | Value |
|---|---|
| Driver class | `org.apache.calcite.avatica.remote.Driver` |
| JDBC URL | `jdbc:avatica:remote:url=http://localhost:8765/avatica/claims-prod/PROD;serialization=PROTOBUF;authentication=BASIC` |
| Username / user property | LeumitDB username; map to `avatica_user` if the tool supports custom properties |
| Password / password property | LeumitDB password; map to `avatica_password` if the tool supports custom properties |
| Custom property | `avatica_user=asaf` |
| Custom property | `avatica_password=${LEUMITDB_PASSWORD}` |

## Negative Fixtures

```text
# missing profile path segment
jdbc:avatica:remote:url=http://localhost:8765/avatica/claims-prod;serialization=PROTOBUF;authentication=BASIC

# forbidden: IBM i credentials in URL or properties
jdbc:avatica:remote:url=http://localhost:8765/avatica/claims-prod/PROD;serialization=PROTOBUF;authentication=BASIC;ibmi_user=QUSER;ibmi_password=<redacted>
```
