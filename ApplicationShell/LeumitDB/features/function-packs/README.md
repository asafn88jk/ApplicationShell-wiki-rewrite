---
id: feature.leumitdb.function-packs
aliases:
- feature.leumitdb.function-packs
kind: feature
owner: LeumitDB
status: needs-review
proofStatus: needs-review
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions: []
commands: []
ui: []
backend: []
dto: []
guardrails:
- '[[guardrail.contract-release-gate]]'
codegen: []
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/function-packs/requirements]]'
- '[[_archive/verbatim-source/materials/jetv3-vdb-calcite-implementation-pack/08_function_pack_lifecycle]]'
---

# Function Packs

## Purpose

Represent function-pack authoring intent without claiming current implementation proof.

## User flow

Function-pack material remains source-active reference content until implementation-owned commands, DTOs, backend handlers, and guardrails exist.

## Vertical slice

- none recorded
→ - none recorded
→ - none recorded
→ - none recorded

## Contributions

- none recorded

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.function-packs.commands]]
- [[boundary.leumitdb.function-packs.ui-surfaces]]
- [[boundary.leumitdb.function-packs.dto-boundaries]]
- [[boundary.leumitdb.function-packs.backend-boundaries]]
- [[boundary.leumitdb.function-packs.validation]]
- [[boundary.leumitdb.function-packs.guardrails]]
- [[boundary.leumitdb.function-packs.generated-artifacts]]

## Implementation links

- none recorded

## Guardrails

- [[guardrail.contract-release-gate]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/function-packs/requirements]]
- [[_archive/verbatim-source/materials/jetv3-vdb-calcite-implementation-pack/08_function_pack_lifecycle]]
