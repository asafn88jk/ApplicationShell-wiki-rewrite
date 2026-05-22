---
id: resource-leumitdb-connection-profile-flow-guide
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
relatedSpecs:
  - ApplicationShell/LeumitDB/02-flows/connections/manage-ibmi-connection-profiles.md
  - ApplicationShell/LeumitDB/02-flows/connections/connect.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/connections/**
  - ApplicationShell/frontend/src/leumitdb/connections/**
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/connections/**
  - ApplicationShell/frontend/tests/leumitdb/connections/**
implementationDeps: []
testingDeps: []
---

# Connection Profile Flow Guide

## Purpose

Guide Connections activity implementation without mixing it with metadata import or Avatica query routing.

## Inputs

- [[ApplicationShell/LeumitDB/04-contracts/resources/guides/connection-profile-active-runtime-guide]]

## Combined rule/model

```text
Create/edit/delete profile
  -> saved per LeumitDB user
  -> IBM i password is write-only

Test connection
  -> opens direct IBM i JDBC
  -> closes test connection

Connect
  -> selects profile
  -> stores active runtime connection for current user/session
```

## Implementation notes

- Keep this flow inside Connections activity.
- Do not fetch metadata while connecting.
- Do not use Avatica for test/connect.

## Testing notes

- Verify profile list is per user.
- Verify active indicator changes only for the logged-in user.
- Verify Metadata Catalog buttons respond after activity switch.

## Use in specs

- [[ApplicationShell/LeumitDB/02-flows/connections/manage-ibmi-connection-profiles]]
- [[ApplicationShell/LeumitDB/02-flows/connections/connect]]

## Open gaps

- Exact test fixture host values are set in no-mock test configuration.
