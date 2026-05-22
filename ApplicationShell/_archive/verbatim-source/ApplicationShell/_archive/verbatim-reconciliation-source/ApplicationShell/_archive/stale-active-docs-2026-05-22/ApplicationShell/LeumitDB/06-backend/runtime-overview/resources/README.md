---
id: leumitdb-backend-runtime-overview-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/runtime-overview/spec]].

## Local resources

| Resource | Use |
|---|---|
| [[ApplicationShell/LeumitDB/06-backend/runtime-overview/resources/fixtures/operation-event-sequences.json]] | Expected operation event sequences for connection, import/refresh, compile, and publish. |
| [[ApplicationShell/LeumitDB/06-backend/runtime-overview/resources/checks/no-mock-operation-progress-checks.json]] | No-mock and fixture-backed operation progress checks. |

## Shared resources used

- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec.md]]
- [[ApplicationShell/LeumitDB/06-backend/command-handlers/spec.md]]

## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/operations/OperationEventEmitter.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/operations/CommandScopedOperation.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/operations/OperationOverlayFactory.java`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/operations/OperationOverlayFactoryTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/operations/OperationLogRedactionTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/operations/OperationEventSequenceContractTest.java`
