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
id: boundary.leumitdb.management.dto-boundaries
aliases:
- boundary.leumitdb.management.dto-boundaries
links:
- '[[dto.FieldErrorView]]'
- '[[dto.ApiErrorEnvelope]]'
guardrails:
- '[[guardrail.contracts-check]]'
- '[[guardrail.contract-release-gate]]'
- '[[guardrail.docs-index-fresh]]'
---

# DTO Boundaries

## Purpose

DTOs crossing generated frontend API, backend API, and command result boundaries.

## Feature

- [[feature.leumitdb.management]]

## Linked graph nodes

- [[dto.FieldErrorView]]
- [[dto.ApiErrorEnvelope]]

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
