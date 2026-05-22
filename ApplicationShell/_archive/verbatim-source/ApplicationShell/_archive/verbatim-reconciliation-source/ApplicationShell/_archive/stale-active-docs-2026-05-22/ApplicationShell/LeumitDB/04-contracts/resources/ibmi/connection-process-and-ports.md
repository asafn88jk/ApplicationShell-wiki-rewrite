---
id: resource-leumitdb-ibmi-connection-process-and-ports
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: ibmi-doc-reference
curationMode: adapted-summary
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/jetv3_ibmi_research_pack/01_condensed_reference/ibmi_connection_and_ports.md
sourceVersion: ""
accessedDate: 2026-05-18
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

# IBM i Connection Process And Ports

## Purpose

Keep IBM i connection profile fields narrow and aligned with the current product model.

## Source scope

Uses the condensed IBM i connection and ports material.

## What to keep

- Profile needs host, IBM i username, IBM i password, TLS choice, and default schema/current library context.
- Database host server defaults are 8471 without TLS and 9471 with TLS.
- Secure host server ports generally use the 947x range.
- Port choice is derived from TLS in current scope.

## What to drop

- A user-entered custom port field.
- Non-database host server diagnostics in the basic profile contract.
- Any non-username/password IBM i sign-in mode for current scope.

## Adapted spec shape

```text
IbmiConnectionProfile
  host
  defaultSchema
  tlsEnabled -> database port 8471 or 9471
  ibmiUsername
  encrypted IBM i password
```

## Use in specs

- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles]]
- [[ApplicationShell/LeumitDB/02-flows/connections/manage-ibmi-connection-profiles]]
- [[ApplicationShell/LeumitDB/02-flows/connections/connect]]

## Open gaps

- Exact JDBC property names are filled in the backend implementation packet.
