---
id: leumitdb-backend-schema-compile-publish-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec]].

## Local resources

- [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/fixtures/lane-e/compiled-model.claims-prod.json]] - Lane E compiled model fixture with credential-free policy.


## Shared resources used


## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/vdb/publish/**`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/CompileVirtualDatabaseCommandHandler.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/PublishVirtualDatabaseCommandHandler.java`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/vdb/publish/**`
