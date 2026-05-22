---
id: resource-leumitdb-connection-profile-active-runtime-guide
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
  - ApplicationShell/LeumitDB/04-contracts/resources/ibmi/connection-process-and-ports.md
relatedSpecs:
  - ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles.md
  - ApplicationShell/LeumitDB/02-flows/connections/manage-ibmi-connection-profiles.md
  - ApplicationShell/LeumitDB/02-flows/connections/connect.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/connections/**
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/connections/**
implementationDeps: []
testingDeps: []
---

# Connection Profile Active Runtime Guide

## Purpose

Compile the contract rules for IBM i profiles and active runtime connection selection.

## Inputs

- [[ApplicationShell/LeumitDB/01-product/resources/access/user-profile-ownership]]
- [[ApplicationShell/LeumitDB/04-contracts/resources/ibmi/connection-process-and-ports]]

## Combined rule/model

```text
Connections activity
  manages current user's IBM i connection profiles
  stores IBM i username/password in profile data
  Test connection opens then closes direct IBM i JDBC
  Connect selects one profile as active runtime connection for that user/session

Metadata Catalog
  imports/refreshes only through the active runtime connection
```

## Implementation notes

- Profile ownership is part of every load/save/test/connect/delete check.
- `Connect` does not import metadata and does not open an Avatica connection.
- Active runtime connection is runtime/session state, not shared authoring data.
- TLS selects 8471 or 9471; no profile port field is exposed.

## Testing notes

- Test duplicate profile names per owner and same profile name across two owners.
- Verify password values are write-only in API responses.
- Verify import/refresh commands reject when active runtime connection is absent.

## Use in specs

- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]
- [[ApplicationShell/LeumitDB/02-flows/connections/connect]]
- [[ApplicationShell/LeumitDB/02-flows/connections/manage-ibmi-connection-profiles]]

## Open gaps

- Exact runtime storage mechanism is chosen in backend implementation.
