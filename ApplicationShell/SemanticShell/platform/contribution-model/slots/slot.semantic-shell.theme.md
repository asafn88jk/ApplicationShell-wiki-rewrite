---
id: slot.semantic-shell.theme
kind: contribution-slot
owner: SemanticShell
allowedContributionTypes:
- theme
requiredFields:
- themeId
- tokens
- density
guardrails:
- '[[guardrail.frontend-shell-policy]]'
- '[[guardrail.semgrep]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec]]'
status: source-active
proofStatus: source-only
---

# Theme Slot

## Purpose

This slot defines the SemanticShell extension point for `theme` contributions.

## Product contribution rule

LeumitDB-owned contribution pages must link back to this slot, then forward to the feature and entity pages that consume the contribution.

## Required fields

- themeId
- tokens
- density

## Guardrails

- [[guardrail.frontend-shell-policy]]
- [[guardrail.semgrep]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]
