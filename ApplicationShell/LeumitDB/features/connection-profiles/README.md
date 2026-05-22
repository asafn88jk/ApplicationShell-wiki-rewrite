---
id: feature.leumitdb.connection-profiles
aliases:
- feature.leumitdb.connection-profiles
kind: feature
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions:
- '[[contrib.leumitdb.connections.activity]]'
- '[[contrib.leumitdb.connection-profile-editor.editor-surface]]'
- '[[contrib.leumitdb.connection-profile-create-editor.editor-surface]]'
- '[[contrib.leumitdb.connections-tree.editor-surface]]'
- '[[contrib.leumitdb.connection-operation-overlay.editor-surface]]'
- '[[contrib.leumitdb.connection-test.command]]'
commands:
- '[[commands.ibmi.connection.test]]'
ui:
- '[[ui.leumitdb.connection-profile.editor]]'
- '[[ui.leumitdb.connection-profile.create-editor]]'
- '[[ui.leumitdb.connections.tree]]'
- '[[ui.leumitdb.connection-operation.overlay]]'
backend:
- '[[backend.leumitdb.connection-test-handler]]'
- '[[backend.leumitdb.connections-api-controller]]'
- '[[backend.leumitdb.connection-profile-controller]]'
- '[[backend.leumitdb.runtime-connection-controller]]'
dto:
- '[[dto.ConnectionProfileView]]'
- '[[dto.ActiveRuntimeConnectionView]]'
- '[[dto.ConnectionCheckStatus]]'
- '[[dto.ConnectionCheckAction]]'
- '[[dto.ConnectionCheckStep]]'
- '[[dto.ConnectionCheckLogEntry]]'
- '[[dto.ConnectionCheckResult]]'
- '[[dto.ConnectionTestResult]]'
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.generated-contracts-fresh]]'
- '[[guardrail.backend-maven-tests]]'
- '[[guardrail.frontend-tests]]'
codegen:
- '[[codegen.leumitdb.frontend-api]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/README]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]]'
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]'
---

# Connection Profiles

## Purpose

Define, test, and operate IBM i connection profiles without exposing native credentials beyond the guarded runtime boundary.

## User flow

Select or create a connection profile, edit the form surface, test the runtime connection, and persist or use the profile through guarded backend adapters.

## Vertical slice

- [[ui.leumitdb.connection-profile.editor]]
- [[ui.leumitdb.connection-profile.create-editor]]
- [[ui.leumitdb.connections.tree]]
- [[ui.leumitdb.connection-operation.overlay]]
→ - [[commands.ibmi.connection.test]]
→ - [[backend.leumitdb.connection-test-handler]]
- [[backend.leumitdb.connections-api-controller]]
- [[backend.leumitdb.connection-profile-controller]]
- [[backend.leumitdb.runtime-connection-controller]]
→ - [[dto.ConnectionProfileView]]
- [[dto.ActiveRuntimeConnectionView]]
- [[dto.ConnectionCheckStatus]]
- [[dto.ConnectionCheckAction]]
- [[dto.ConnectionCheckStep]]
- [[dto.ConnectionCheckLogEntry]]
- [[dto.ConnectionCheckResult]]
- [[dto.ConnectionTestResult]]

## Contributions

- [[contrib.leumitdb.connections.activity]]
- [[contrib.leumitdb.connection-profile-editor.editor-surface]]
- [[contrib.leumitdb.connection-profile-create-editor.editor-surface]]
- [[contrib.leumitdb.connections-tree.editor-surface]]
- [[contrib.leumitdb.connection-operation-overlay.editor-surface]]
- [[contrib.leumitdb.connection-test.command]]

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.connection-profiles.commands]]
- [[boundary.leumitdb.connection-profiles.ui-surfaces]]
- [[boundary.leumitdb.connection-profiles.dto-boundaries]]
- [[boundary.leumitdb.connection-profiles.backend-boundaries]]
- [[boundary.leumitdb.connection-profiles.validation]]
- [[boundary.leumitdb.connection-profiles.guardrails]]
- [[boundary.leumitdb.connection-profiles.generated-artifacts]]

## Implementation links

- `backend/src/main/java/com/leumitdb/ibmi/profile/ConnectionProfileController.java`
- `backend/src/main/java/com/leumitdb/ibmi/runtime/RuntimeConnectionController.java`
- `backend/src/main/java/com/leumitdb/ibmi/runtime/commands/TestConnectionProfileCommandHandler.java`
- `frontend/src/clients/leumitdb/api/connectionProfiles.ts`
- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.generated-contracts-fresh]]
- [[guardrail.backend-maven-tests]]
- [[guardrail.frontend-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/README]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/requirements]]
- [[_archive/verbatim-source/ApplicationShell/LeumitDB/05-frontend/reconciled-ui-intent]]
