---
id: slot.semantic-shell.api-adapter
kind: contribution-slot
owner: SemanticShell
allowedContributionTypes:
- api-adapter
requiredFields:
- adapterId
- dto
- backendEndpoint
guardrails:
- '[[guardrail.frontend-api-adapter-exceptions]]'
- '[[guardrail.generated-contracts-fresh]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec]]'
status: source-active
proofStatus: source-only
---

# API Adapter Slot

## Purpose

This slot defines the SemanticShell extension point for `api-adapter` contributions.

## Product contribution rule

LeumitDB-owned contribution pages must link back to this slot, then forward to the feature and entity pages that consume the contribution.

## Required fields

- adapterId
- dto
- backendEndpoint

## Guardrails

- [[guardrail.frontend-api-adapter-exceptions]]
- [[guardrail.generated-contracts-fresh]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]
