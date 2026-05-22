---
id: slot.semantic-shell.operation-overlay
kind: contribution-slot
owner: SemanticShell
allowedContributionTypes:
- operation-overlay
requiredFields:
- operationId
- commandId
- progressModel
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec]]'
status: source-active
proofStatus: source-only
---

# Operation Overlay Slot

## Purpose

This slot defines the SemanticShell extension point for `operation-overlay` contributions.

## Product contribution rule

LeumitDB-owned contribution pages must link back to this slot, then forward to the feature and entity pages that consume the contribution.

## Required fields

- operationId
- commandId
- progressModel

## Guardrails

- [[guardrail.frontend-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]
