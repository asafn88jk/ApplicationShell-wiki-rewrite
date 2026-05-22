---
id: feature.leumitdb.management
aliases:
- feature.leumitdb.management
kind: feature
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
platform:
- '[[slot.semantic-shell.activity]]'
- '[[slot.semantic-shell.command]]'
- '[[slot.semantic-shell.editor-surface-binding]]'
contributions:
- '[[contrib.leumitdb.theme.shell]]'
commands: []
ui: []
backend:
- '[[backend.leumitdb.operation-controller]]'
dto:
- '[[dto.FieldErrorView]]'
- '[[dto.ApiErrorEnvelope]]'
guardrails:
- '[[guardrail.contracts-check]]'
- '[[guardrail.contract-release-gate]]'
- '[[guardrail.docs-index-fresh]]'
codegen:
- '[[codegen.docs.indexes]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
- '[[_archive/verbatim-source/ApplicationShell/spec-system]]'
- '[[_archive/verbatim-source/SEMANTIC-RECONCILIATION-REPORT]]'
---

# Management

## Purpose

Collect operational, guardrail, release-gate, and shell-management surfaces that are not a single product feature.

## User flow

Use release gates, contract-kernel checks, shell policy checks, and generated indexes to keep implementation evidence deterministic.

## Vertical slice

- none recorded
→ - none recorded
→ - [[backend.leumitdb.operation-controller]]
→ - [[dto.FieldErrorView]]
- [[dto.ApiErrorEnvelope]]

## Contributions

- [[contrib.leumitdb.theme.shell]]

## State ownership

- Shell state owns activity, selection, editor, overlay, theme, and user-management slots.
- LeumitDB state owns product drafts, runtime connection state, metadata sets, VDB drafts, operation progress, and permission-backed user/session state.
- Backend persisted state remains under `implementations/leumitdb/backend/**`.

## Contracts and boundaries

- [[boundary.leumitdb.management.commands]]
- [[boundary.leumitdb.management.ui-surfaces]]
- [[boundary.leumitdb.management.dto-boundaries]]
- [[boundary.leumitdb.management.backend-boundaries]]
- [[boundary.leumitdb.management.validation]]
- [[boundary.leumitdb.management.guardrails]]
- [[boundary.leumitdb.management.generated-artifacts]]

## Implementation links

- `tools/contract-kernel/release-gate.mjs`
- `tools/contract-kernel/validate-contract-packs.mjs`

## Guardrails

- [[guardrail.contracts-check]]
- [[guardrail.contract-release-gate]]
- [[guardrail.docs-index-fresh]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]
- [[_archive/verbatim-source/ApplicationShell/spec-system]]
- [[_archive/verbatim-source/SEMANTIC-RECONCILIATION-REPORT]]
