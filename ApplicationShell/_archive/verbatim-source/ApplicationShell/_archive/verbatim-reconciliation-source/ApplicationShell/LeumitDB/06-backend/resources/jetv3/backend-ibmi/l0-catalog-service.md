---
id: resource-leumitdb-jetv3-l0-catalog-service
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: external-repo
sourcePath: /home/anahum/git/JETv3/backend/ibmi/src/main/java/com/jet/v3/ibmi/api/IbmiL0CatalogService.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# JETv3 IbmiL0CatalogService Seam

## Purpose

Curate the existing service seam for L0 catalog operations.

## What to keep

- L0 operations are backend services, not frontend-only state.
- Import/refresh is a command-like operation with diagnostics.
- Catalog set management references imported global objects.

## What to drop

- Any old DTO shape that conflicts with global metadata set behavior.
- Tying metadata import to the Connections activity.

## Adapted spec shape

```java
public interface L0CatalogService {
  ImportResult importSqlName(UserId userId, CatalogSetId setId, SqlName name);
  RefreshResult refreshObject(UserId userId, L0ObjectId objectId);
}
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
