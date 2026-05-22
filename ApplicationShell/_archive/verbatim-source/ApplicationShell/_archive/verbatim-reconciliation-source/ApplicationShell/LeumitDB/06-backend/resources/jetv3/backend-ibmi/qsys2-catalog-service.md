---
id: resource-leumitdb-jetv3-qsys2-catalog-service
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/backend/ibmi/src/main/java/com/jet/v3/ibmi/api/IbmiQsys2CatalogService.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# JETv3 IbmiQsys2CatalogService Seam

## Purpose

Curate the existing service seam for QSYS2-backed metadata reads.

## What to keep

- Backend service layer isolates QSYS2/JDBC metadata discovery from UI code.
- Connection/profile context is passed into backend services.
- Methods return typed catalog data and diagnostics.

## What to drop

- Current limited method set as complete LeumitDB API.
- Workbench-side sidecar assumptions.

## Adapted spec shape

```java
public interface IbmiMetadataDiscoveryService {
  ResolvedObject resolve(SqlName name, RuntimeConnectionContext connection);
  ColumnSet readColumns(SqlName name, RuntimeConnectionContext connection);
}
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
