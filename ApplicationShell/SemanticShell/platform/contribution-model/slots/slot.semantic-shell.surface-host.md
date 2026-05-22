---
id: slot.semantic-shell.surface-host
kind: contribution-slot
owner: SemanticShell
allowedContributionTypes:
- surface-host
requiredFields:
- surfaceKind
- model
- actions
guardrails:
- '[[guardrail.frontend-shell-policy]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec]]'
status: source-active
proofStatus: source-only
---

# Surface Host Slot

## Purpose

This slot defines the SemanticShell extension point for `surface-host` contributions.

## Product contribution rule

LeumitDB-owned contribution pages must link back to this slot, then forward to the feature and entity pages that consume the contribution.

## Required fields

- surfaceKind
- model
- actions

## Guardrails

- [[guardrail.frontend-shell-policy]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]
