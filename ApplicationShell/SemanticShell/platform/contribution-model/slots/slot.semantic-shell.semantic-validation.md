---
id: slot.semantic-shell.semantic-validation
kind: contribution-slot
owner: SemanticShell
allowedContributionTypes:
- semantic-validation
requiredFields:
- shapeSet
- validationPlan
- resultModel
guardrails:
- '[[guardrail.shacl-validation]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]'
- '[[_archive/verbatim-source/ApplicationShell/SemanticShell/03-architecture/app-shell-platform/spec]]'
status: source-active
proofStatus: source-only
---

# Semantic Validation Slot

## Purpose

This slot defines the SemanticShell extension point for `semantic-validation` contributions.

## Product contribution rule

LeumitDB-owned contribution pages must link back to this slot, then forward to the feature and entity pages that consume the contribution.

## Required fields

- shapeSet
- validationPlan
- resultModel

## Guardrails

- [[guardrail.shacl-validation]]

## Source material

- [[_archive/verbatim-source/ApplicationShell/SemanticShell/README]]
