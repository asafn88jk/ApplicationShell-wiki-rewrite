---
id: leumitdb-backend-ibmi-connection-profiles-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec]].

## Local resources

- [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/libraries/jt400/jdbc-verified-facts]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/guides/runtime-connection-execution-packet]]
- [[ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/checks/fixture-backed-checks]]

## Shared resources used

- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec]]
- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/persistence/rules]]
- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/persistence/connection-profiles.sql]]
- [[ApplicationShell/LeumitDB/06-backend/exact-backend-architecture/spec]]
- [[ApplicationShell/LeumitDB/06-backend/backend-root]]

## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/**`
- `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/crypto/**`
- `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/runtime/**`
- `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/jdbc/**`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/jdbc/**`
- `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/profile/**`
- `ApplicationShell/backend/src/test/resources/ibmi-fixtures/**`
