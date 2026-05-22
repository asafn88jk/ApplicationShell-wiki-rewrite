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
id: boundary.leumitdb.management.guardrails
aliases:
- boundary.leumitdb.management.guardrails
links: &id001
- '[[guardrail.contracts-check]]'
- '[[guardrail.contract-release-gate]]'
- '[[guardrail.docs-index-fresh]]'
guardrails: *id001
---

# Guardrails

## Purpose

Deterministic proof commands and static checks relevant to this feature.

## Feature

- [[feature.leumitdb.management]]

## Linked graph nodes

- [[guardrail.contracts-check]]
- [[guardrail.contract-release-gate]]
- [[guardrail.docs-index-fresh]]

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
