---
id: leumitdb-backend-command-handlers-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/command-handlers/spec]].

## Local resources

| Resource | Use |
|---|---|
| [[ApplicationShell/LeumitDB/06-backend/command-handlers/resources/fixtures/command-routing-cases.json]] | Command id to DTO/handler routing fixture. |
| [[ApplicationShell/LeumitDB/06-backend/command-handlers/resources/checks/no-mock-command-checks.json]] | No-mock and fixture-backed command handler checks. |

## Shared resources used

- [[ApplicationShell/LeumitDB/04-contracts/commands/spec.md]]
- [[ApplicationShell/LeumitDB/04-contracts/command-contracts/spec.md]]
- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec.md]]

## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/CommandController.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/LeumitDbCommandDispatcher.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/CommandResultFactory.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/CommandErrorMapper.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/access/AccessCommandHandler.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/connections/ConnectionProfileCommandHandler.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/catalog/MetadataCatalogCommandHandler.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/vdb/VirtualDatabaseCommandHandler.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/proposals/ProposalCommandHandler.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/savedstate/SavedStateCommandHandler.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/management/AvaticaCommandHandler.java`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/commands/LeumitDbCommandDispatcherTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/commands/CommandErrorMapperTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/commands/connections/ConnectionProfileCommandHandlerIT.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/commands/vdb/VirtualDatabaseCommandHandlerIT.java`
