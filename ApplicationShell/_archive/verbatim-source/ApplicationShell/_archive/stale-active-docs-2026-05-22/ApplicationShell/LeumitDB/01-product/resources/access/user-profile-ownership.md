---
id: resource-leumitdb-user-profile-ownership
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: material-adaptation
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: ApplicationShell/LeumitDB/01-product/users-and-access.md
sourceVersion: ""
accessedDate: 2026-05-18
relatedSpecs:
  - ApplicationShell/LeumitDB/01-product/users-and-access.md
  - ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles.md
  - ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/users/**
  - ApplicationShell/backend/src/main/java/com/leumitdb/connections/**
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/users/**
  - ApplicationShell/backend/src/test/java/com/leumitdb/connections/**
implementationDeps: []
testingDeps: []
---

# User Profile Ownership

## Purpose

Keep the user/profile split close to specs that route IBM i access.

## Source scope

Uses [[ApplicationShell/LeumitDB/01-product/users-and-access]].

## What to keep

- LeumitDB users authenticate to the frontend and Avatica.
- IBM i username/password live in per-user connection profiles.
- Profile names are unique per LeumitDB user, not globally.
- Active runtime connection is per logged-in frontend user/session.
- Avatica URL profile name is resolved for the authenticated LeumitDB user.

## What to drop

- Treating LeumitDB users as IBM i users.
- Passing IBM i credentials through Avatica URLs.
- Using the frontend active runtime connection to route Avatica queries.

## Adapted spec shape

```text
LeumitDB user
  owns IBM i connection profiles
  has zero or one active runtime connection in frontend session state

Avatica login
  authenticates LeumitDB user
  resolves connectionProfileName from URL against that user
```

## Use in specs

- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]
- [[ApplicationShell/LeumitDB/04-contracts/avatica-user-connection]]
- [[ApplicationShell/LeumitDB/02-flows/connections/connect]]
- [[ApplicationShell/LeumitDB/02-flows/management/avatica-jdbc-connect]]

## Open gaps

- Password encryption mechanism is selected during backend implementation.
