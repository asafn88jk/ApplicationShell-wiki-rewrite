---
id: leumitdb-backend-manual-save-restore-resources
status: draft
kind: index
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Resources

Start here: [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/spec]].

## Local resources

| Resource | Use |
|---|---|
| [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/fixtures/saved-state-v1.json]] | Saved-state snapshot format fixture. |
| [[ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/checks/no-mock-save-restore-checks.json]] | No-mock and fixture-backed save/restore checks. |

## Shared resources used

- [[ApplicationShell/LeumitDB/04-contracts/saved-states/spec.md]]
- [[ApplicationShell/SemanticShell/06-backend/manual-save-restore]]

## Expected implementation files

- `ApplicationShell/backend/src/main/java/com/leumitdb/savedstate/LeumitSavedStateService.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/savedstate/SavedStateRepository.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/savedstate/SavedStateSnapshotCodec.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/savedstate/SavedStateRestorePlanner.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/savedstate/SavedStateRestoreExecutor.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/savedstate/SavedStateSecretPolicy.java`
- `ApplicationShell/backend/src/main/java/com/leumitdb/commands/savedstate/SavedStateCommandHandler.java`

## Expected test files

- `ApplicationShell/backend/src/test/java/com/leumitdb/savedstate/SavedStateSnapshotCodecTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/savedstate/SavedStateRestorePlannerTest.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/savedstate/SavedStateRestoreExecutorIT.java`
- `ApplicationShell/backend/src/test/java/com/leumitdb/commands/savedstate/SavedStateCommandHandlerIT.java`
