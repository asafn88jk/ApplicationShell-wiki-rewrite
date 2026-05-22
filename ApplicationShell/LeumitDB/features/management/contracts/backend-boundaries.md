---
owner: LeumitDB
kind: domain
status: implementation-proven
proofStatus: implementation-proven
feature: '[[feature.leumitdb.management]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/implementation-guardrail-authority]]'
- '[[_archive/verbatim-source/ApplicationShell/spec-system]]'
- '[[_archive/verbatim-source/SEMANTIC-RECONCILIATION-REPORT]]'
id: boundary.leumitdb.management.backend-boundaries
aliases:
- boundary.leumitdb.management.backend-boundaries
links:
- '[[backend.leumitdb.operation-controller]]'
guardrails:
- '[[guardrail.contracts-check]]'
- '[[guardrail.contract-release-gate]]'
- '[[guardrail.docs-index-fresh]]'
---

# Backend Boundaries

## Purpose

Backend handlers, controllers, services, or runtime seams linked to this feature.

## Feature

- [[feature.leumitdb.management]]

## Linked graph nodes

- [[backend.leumitdb.operation-controller]]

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
