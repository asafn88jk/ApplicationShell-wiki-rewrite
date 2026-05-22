---
id: resource-leumitdb-jetv3-calcite-query-router
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/backend/ibmi/src/main/java/com/jet/v3/ibmi/calcite/execute/CalciteQueryExecutionRouter.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# JETv3 Calcite Query Execution Router

## Purpose

Curate the current query routing seam as context for LeumitDB Calcite runtime execution.

## What to keep

- Query execution is behind a backend service seam.
- Runtime connection context selects the IBM i connection used under the Calcite table scan path.
- Errors and diagnostics should cross to the UI through operation/results contracts.

## What to drop

- Sidecar naming and lifecycle assumptions.
- Old activity-specific models as final LeumitDB runtime contracts.

## Adapted spec shape

```java
public interface VirtualQueryService {
  QueryResult execute(UserId userId, VirtualDatabaseId databaseId, String sql);
}
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
