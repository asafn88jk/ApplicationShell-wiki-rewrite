---
id: slot.semantic-shell.editor-surface-binding
kind: contribution-slot
owner: SemanticShell
allowedContributionTypes:
- editor-surface-binding
requiredFields:
- bindingId
- surfaceKind
- selectionKind
guardrails:
- '[[guardrail.frontend-tests]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec]]'
status: source-active
proofStatus: source-only
---

# Editor Surface Binding Slot

## Purpose

This slot defines the SemanticShell extension point for `editor-surface-binding` contributions.

## Product contribution rule

LeumitDB-owned contribution pages must link back to this slot, then forward to the feature and entity pages that consume the contribution.

## Required fields

- bindingId
- surfaceKind
- selectionKind

## Guardrails

- [[guardrail.frontend-tests]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]
