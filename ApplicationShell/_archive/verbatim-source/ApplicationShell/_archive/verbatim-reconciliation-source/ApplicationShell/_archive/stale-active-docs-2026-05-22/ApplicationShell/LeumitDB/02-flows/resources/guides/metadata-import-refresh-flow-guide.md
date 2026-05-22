---
id: resource-leumitdb-metadata-import-refresh-flow-guide
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: shared
sourceKind: generated
sourceResources:
  - ApplicationShell/LeumitDB/04-contracts/resources/guides/connection-profile-active-runtime-guide.md
  - ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/guides/import-refresh-guide.md
relatedSpecs:
  - ApplicationShell/LeumitDB/02-flows/metadata-catalog/manage-metadata-sets.md
  - ApplicationShell/LeumitDB/02-flows/metadata-catalog/refresh-metadata.md
  - ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/catalog/l0/**
  - ApplicationShell/frontend/src/leumitdb/metadata-catalog/**
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/catalog/l0/**
  - ApplicationShell/frontend/tests/leumitdb/metadata-catalog/**
implementationDeps: []
testingDeps: []
---

# Metadata Import Refresh Flow Guide

## Purpose

Guide Metadata Catalog import/refresh around the active runtime connection and L0 resource model.

## Inputs

- [[ApplicationShell/LeumitDB/04-contracts/resources/guides/connection-profile-active-runtime-guide]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/guides/import-refresh-guide]]

## Combined rule/model

```text
Metadata Catalog activity
  metadata set stores input SQL names and membership refs
  Import/Refresh requires active runtime connection
  backend reads IBM i through active profile
  global metadata set stores imported objects
  named metadata sets reference imported objects
```

## Implementation notes

- Input SQL names are set properties, not explorer nodes.
- IX/access-path objects attach as key tuple detail, not explorer table/view nodes.
- Refresh updates imported objects in place and keeps stable ids where possible.

## Testing notes

- Test disabled import/refresh with no active runtime connection.
- Test LF/IX input importing base relation detail.
- Test duplicate imported objects across metadata sets resolve to shared global objects.

## Use in specs

- [[ApplicationShell/LeumitDB/02-flows/metadata-catalog/manage-metadata-sets]]
- [[ApplicationShell/LeumitDB/02-flows/metadata-catalog/refresh-metadata]]
- [[ApplicationShell/LeumitDB/03-architecture/metadata-catalog]]

## Open gaps

- Exact IBM i fixture names are set in backend no-mock fixtures.
