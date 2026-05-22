---
id: feature.leumitdb.avatica-runtime
aliases:
- feature.leumitdb.avatica-runtime
kind: feature
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions: []
commands: []
ui: []
backend:
- '[[backend.leumitdb.avatica-server]]'
- '[[backend.leumitdb.avatica-handler]]'
dto: []
guardrails:
- '[[guardrail.contract-pack-validation]]'
- '[[guardrail.semantic-shell-static-guard]]'
- '[[guardrail.backend-maven-tests]]'
codegen: []
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/requirements]]'
- '[[_archive/verbatim-source/materials/calcite-avatica-afsql-implementation-pack/10_avatica_sidecar_design]]'
---

# Avatica Runtime

## Purpose

Expose runtime-only Avatica access routed through active virtual database snapshots and connection profiles.

## User flow

Clients reach Avatica with profile-routed URL parts and BASIC authentication; runtime must avoid authoring or DDL behavior.

## Vertical slice

- none recorded
→ - none recorded
→ - [[backend.leumitdb.avatica-server]]
- [[backend.leumitdb.avatica-handler]]
→ - none recorded

## Contributions

- none recorded

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.avatica-runtime.commands]]
- [[boundary.leumitdb.avatica-runtime.ui-surfaces]]
- [[boundary.leumitdb.avatica-runtime.dto-boundaries]]
- [[boundary.leumitdb.avatica-runtime.backend-boundaries]]
- [[boundary.leumitdb.avatica-runtime.validation]]
- [[boundary.leumitdb.avatica-runtime.guardrails]]
- [[boundary.leumitdb.avatica-runtime.generated-artifacts]]

## Implementation links

- `backend/src/main/java/com/leumitdb/avatica/LeumitDbAuthenticatingAvaticaHandler.java`
- `backend/src/main/java/com/leumitdb/avatica/LeumitDbAvaticaServer.java`

## Guardrails

- [[guardrail.contract-pack-validation]]
- [[guardrail.semantic-shell-static-guard]]
- [[guardrail.backend-maven-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/requirements]]
- [[_archive/verbatim-source/materials/calcite-avatica-afsql-implementation-pack/10_avatica_sidecar_design]]
