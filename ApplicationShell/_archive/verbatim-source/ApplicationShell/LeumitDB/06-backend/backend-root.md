---
id: leumitdb-backend-root-map
status: active
kind: backend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/implementation-guardrail-authority.md
  - ApplicationShell/LeumitDB/06-backend/README.md
testingDeps: []
---

# Backend Root Map

## Truth correction — 2026-05-22

`ApplicationShell/backend` is **not** the LeumitDB backend root anymore. It was removed because it was a fake/stale executable root.

The only active LeumitDB backend implementation root is:

- `[[implementations/leumitdb/backend]]`

The only active contract/guardrail execution root is:

- `[[implementations/leumitdb/contracts]]`
- `[[implementations/leumitdb/tools/contract-kernel]]`

Any older package map in ApplicationShell docs that points to `ApplicationShell/backend/src/**` is stale until remapped into `[[implementations/leumitdb/backend]]` and verified by implementation-repo guardrails.

## Active backend package intent

The package intent remains LeumitDB-owned, but implementation evidence must come from `[[implementations/leumitdb/backend]]`.

| Intended area | Active implementation root |
|---|---|
| User/session host adapter for SemanticShell user-management contract | `[[implementations/leumitdb/backend]]` |
| IBM i profile CRUD, connect/test/disconnect, owner-scoped runtime connection | `[[implementations/leumitdb/backend]]` |
| Direct JT400 JDBC adapter | `[[implementations/leumitdb/backend]]` |
| Metadata catalog and L0 QSYS2 import | `[[implementations/leumitdb/backend]]` |
| Jena/Turtle/SHACL semantic persistence and validation | `[[implementations/leumitdb/backend]]` |
| Virtual database compile/publish/save-state | `[[implementations/leumitdb/backend]]` |
| Calcite runtime and Avatica server | `[[implementations/leumitdb/backend]]` |
| Command handlers | `[[implementations/leumitdb/backend]]` |

## Required verification

Use implementation-repo checks only:

```bash
cd implementations/leumitdb
pnpm run contracts:check
pnpm run contracts:release-gate
pnpm run lint
mvn -q test
```

`contracts:release-gate` is the completion gate. If it fails, backend contracts are not complete.
