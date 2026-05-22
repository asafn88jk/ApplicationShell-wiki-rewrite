---
id: resource-leumitdb-auth-permission-object-scope
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: material-adaptation
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/LeumitDB-auth-permission-spec.md
sourceVersion: ""
accessedDate: 2026-05-19
relatedSpecs:
  - ApplicationShell/LeumitDB/01-product/users-and-access.md
  - ApplicationShell/LeumitDB/01-product/permissions-model.md
  - ApplicationShell/LeumitDB/03-architecture/permissions-boundary.md
  - ApplicationShell/LeumitDB/04-contracts/users/spec.md
  - ApplicationShell/LeumitDB/06-backend/user-management/spec.md
targetImplFiles:
  - ApplicationShell/backend/src/main/java/com/leumitdb/access/**
  - ApplicationShell/backend/src/main/java/com/leumitdb/securityz/**
  - ApplicationShell/backend/src/main/java/com/leumitdb/avatica/**
targetTestFiles:
  - ApplicationShell/backend/src/test/java/com/leumitdb/access/**
  - ApplicationShell/backend/src/test/java/com/leumitdb/securityz/**
implementationDeps: []
testingDeps: []
---

# Auth Permission Object Scope

## Purpose

Curate the LeumitDB user, role, object visibility, and Avatica access decisions.

## What to keep

- LeumitDB uses local username/password users in this phase.
- Admins manage users. Self-registration is not implemented.
- Users have stable UUIDs, `enabled`, and `admin` flags.
- Passwords are stored only as encoded hashes.
- IBM i profiles are owned by one LeumitDB user and never become public.
- Object access uses only `ownerUserId`, `visibility: private | public`, and admin override.
- Public VDB means visible and usable through Avatica by authenticated users.
- Public VDB does not mean editable.
- Private VDB means owner/admin only.
- Public VDB execution uses the querying user's own IBM i profile.
- Imported metadata facts are deduplicated backend facts; named sets/catalogs control visible organization and version selection.
- Draft metadata and VDB state is owner/admin only.
- Published L0 metadata may expose names, fields, types, keys, and descriptions, but not data rows or credentials.

## What to drop

- Groups, teams, ACL tables, or role hierarchies.
- External identity-provider implementation in this phase.
- Self-registration, invite flow, or email reset flow.
- Admins reading decrypted IBM i passwords.
- Public edit rights for VDBs or L0 catalogs.
- Treating compiled/running VDB runtime objects as separately owned records.

## Adapted spec shape

```text
LeumitDB user
  id
  username
  passwordHash
  enabled
  admin

Ownable authored object
  ownerUserId
  visibility: private | public

Permission check
  disabled user -> reject
  admin -> allow except secret read
  owner -> allow owner actions
  public -> allow list/view/use/clone
```

## Action vocabulary

```text
LIST
VIEW
USE
CLONE
EDIT
DELETE
PUBLISH
```

## Object rules

| Object | Rule |
|---|---|
| IBM i connection profile | owner only; admin may manage record but not read password. |
| Metadata set | owner/admin edit; public set list/view/use/clone by authenticated users. |
| L0 catalog/version | draft owner/admin; published versions visible/usable/clonable by authenticated users. |
| VDB/version | private owner/admin; public visible/usable/clonable by authenticated users; edit/publish owner/admin. |
| Compiled/runtime VDB | inherits parent VDB/version access. |
| Function pack | Admin-authored Java source; published versions usable by authenticated users through VDB SQL. |

## Avatica rule

```text
Avatica request
  -> authenticate LeumitDB user
  -> check USE on published VDB
  -> resolve profile name/id inside current user's profiles
  -> open runtime pinned to user + VDB version + profile UUID
```

The existing LeumitDB URL shape remains governed by [[ApplicationShell/LeumitDB/04-contracts/avatica-url-contract]]. This resource does not change URL shape by itself.

## Use in specs

- [[ApplicationShell/LeumitDB/01-product/users-and-access]]
- [[ApplicationShell/LeumitDB/01-product/permissions-model]]
- [[ApplicationShell/LeumitDB/03-architecture/permissions-boundary]]
- [[ApplicationShell/LeumitDB/06-backend/user-management/spec.md|user-management]]
- [[ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md|avatica-server]]

## Open gaps

- Exact API endpoints for permission DTOs need a contract pack.
- Exact persistence DDL for metadata sets, L0 catalogs, VDBs, versions, and published artifact pointers needs a later backend contract pass.
