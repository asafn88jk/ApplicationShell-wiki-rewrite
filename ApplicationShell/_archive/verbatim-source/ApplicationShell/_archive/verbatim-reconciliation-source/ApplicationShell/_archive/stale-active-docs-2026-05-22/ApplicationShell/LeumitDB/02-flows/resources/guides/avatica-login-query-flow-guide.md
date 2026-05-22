---
id: resource-leumitdb-avatica-login-query-flow-guide
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: shared
sourceKind: generated
sourceResources:
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/avatica-login-query-guide.md
relatedSpecs:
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

# Avatica Login Query Flow Guide

## Purpose

Guide Management activity and external JDBC E2E flow around Avatica login and query routing.

## Inputs

- [[ApplicationShell/LeumitDB/04-contracts/resources/guides/avatica-login-query-guide]]

## Combined rule/model

```text
External JDBC client
  connects with Avatica URL
  authenticates as LeumitDB user
  chooses published virtual database and profile name in URL path
  query runtime opens IBM i through selected owned profile
```

## Implementation notes

- Management URL examples must show LeumitDB credentials placeholders only.
- Do not copy IBM i username/password into examples, compiled models, or URLs.
- Runtime query path is independent of the frontend active runtime connection.

## Testing notes

- Test JDBC connection open separately from query execution.
- Test profile ownership rejection before IBM i query execution.
- Test query result rows come through selected profile.

## Use in specs

- [[ApplicationShell/LeumitDB/02-flows/management/avatica-jdbc-connect]]
- [[ApplicationShell/LeumitDB/02-flows/management/avatica-query-execution]]

## Open gaps

- Exact JDBC client fixtures are selected in E2E implementation.
