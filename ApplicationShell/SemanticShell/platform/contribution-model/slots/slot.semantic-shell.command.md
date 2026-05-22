---
id: slot.semantic-shell.command
kind: contribution-slot
owner: SemanticShell
allowedContributionTypes:
- command
requiredFields:
- commandId
- label
- sourceRegion
guardrails:
- '[[guardrail.command-handler-coverage]]'
- '[[guardrail.command-inventory-strict]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec]]'
status: source-active
proofStatus: source-only
---

# Command Slot

## Purpose

This slot defines the SemanticShell extension point for `command` contributions.

## Product contribution rule

LeumitDB-owned contribution pages must link back to this slot, then forward to the feature and entity pages that consume the contribution.

## Required fields

- commandId
- label
- sourceRegion

## Guardrails

- [[guardrail.command-handler-coverage]]
- [[guardrail.command-inventory-strict]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]
