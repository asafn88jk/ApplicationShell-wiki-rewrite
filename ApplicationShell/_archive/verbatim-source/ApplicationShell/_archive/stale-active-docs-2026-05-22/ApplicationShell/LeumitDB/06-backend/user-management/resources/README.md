---
id: leumitdb-backend-user-management-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/user-management/spec]].

## Local resources

- [[ApplicationShell/LeumitDB/06-backend/user-management/resources/ddl/access-ownership-schema.sql|Access ownership schema DDL]]
- [[ApplicationShell/LeumitDB/06-backend/user-management/resources/fixtures/access-ownership-e2e.sql|Access ownership E2E fixture]]

## Shared resources used

- [[ApplicationShell/LeumitDB/04-contracts/users/api/openapi.yaml]]
- [[ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/api/openapi.yaml]]

## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/access/**`
- `ApplicationShell/backend/src/main/java/com/leumitdb/ibmi/profile/**`
- `ApplicationShell/backend/src/main/resources/db/migration/V001__access_ownership_schema.sql`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/access/**`
- `ApplicationShell/backend/src/test/java/com/leumitdb/ibmi/profile/**`
- `ApplicationShell/backend/src/test/resources/fixtures/access-ownership-e2e.sql`
