---
id: resource-leumitdb-avatica-login-query-guide
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: shared
sourceKind: generated
sourceResources:
  - ApplicationShell/LeumitDB/01-product/resources/access/user-profile-ownership.md
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/connection-profile-active-runtime-guide.md
  - ApplicationShell/LeumitDB/06-backend/avatica-server/resources/guides/server-lifecycle-guide.md
  - ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/guides/query-runtime-guide.md
relatedSpecs:
  - ApplicationShell/LeumitDB/04-contracts/avatica-url-contract.md
  - ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md
  - ApplicationShell/LeumitDB/02-flows/management/avatica-jdbc-connect.md
  - ApplicationShell/LeumitDB/02-flows/management/avatica-query-execution.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/avatica/**
  - ApplicationShell/backend/src/main/java/com/leumitdb/calcite/runtime/**
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/avatica/**
  - ApplicationShell/backend/src/test/java/com/leumitdb/calcite/runtime/**
implementationDeps: []
testingDeps: []
---

# Avatica Login Query Guide

## Purpose

Compile the Avatica login, URL routing, and query runtime rules.

## Inputs

- [[ApplicationShell/LeumitDB/01-product/resources/access/user-profile-ownership]]
- [[ApplicationShell/LeumitDB/04-contracts/resources/guides/connection-profile-active-runtime-guide]]
- [[ApplicationShell/LeumitDB/06-backend/avatica-server/resources/guides/server-lifecycle-guide]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/guides/query-runtime-guide]]

## Combined rule/model

```text
Avatica JDBC URL
  /avatica/{virtualDatabaseId}/{connectionProfileName}
  avatica_user / avatica_password authenticate LeumitDB user
  connectionProfileName selects that user's IBM i profile
  compiled model never stores IBM i credentials
```

## Implementation notes

- Avatica login uses LeumitDB username/password only.
- IBM i username/password are read from the selected profile after authentication.
- Avatica query routing does not depend on the frontend active runtime connection.
- Reject disabled users, unpublished virtual databases, and missing owned profile names before query execution.

## Testing notes

- Test same `connectionProfileName` for two users resolves to each user's own profile.
- Test wrong LeumitDB password opens no IBM i connection.
- Test query execution reads through the selected profile and not through compiled model credentials.

## Use in specs

- [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]
- [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]
- [[ApplicationShell/LeumitDB/02-flows/management/avatica-jdbc-connect]]
- [[ApplicationShell/LeumitDB/02-flows/management/avatica-query-execution]]

## Open gaps

- Exact Avatica property handling belongs in the Avatica server implementation packet.
