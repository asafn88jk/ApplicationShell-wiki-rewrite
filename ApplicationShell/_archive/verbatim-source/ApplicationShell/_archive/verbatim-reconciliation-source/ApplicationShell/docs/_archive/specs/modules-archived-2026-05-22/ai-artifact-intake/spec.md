---
id: modules.ai-artifact-intake
kind: module-spec
status: draft
dependsOn:
  - platform.app-shell
  - platform.contract-kernel
  - platform.command-runtime
compatibleWith:
  - platform.app-shell@0.1
owns:
  - backend/modules/ai-artifact-intake/**
  - contributions/ai-artifact-intake/**
  - contracts/modules/ai-artifact-intake/**
  - ApplicationShell/modules/ai-artifact-intake/**
doesNotOwn:
  - frontend/shell/**
  - backend/contract-kernel/**
reviewedAt: 2026-05-14
---

# AI Artifact Intake Module

## Purpose

Provide a module for accepting AI or external tool artifacts, validating them, and converting known artifact types into reviewable shell candidates.

Copilot is one possible producer. The module owns the broader AI/external artifact intake concept.

## Non-Goals

- It does not let AI output bypass command validation.
- It does not open unknown artifact types for review.
- It does not own feature-specific candidate editors.
- It does not replace async jobs.

## Owned Paths

```text
backend/modules/ai-artifact-intake/**
contributions/ai-artifact-intake/**
contracts/modules/ai-artifact-intake/**
ApplicationShell/modules/ai-artifact-intake/**
```

## Dependencies

Allowed dependencies include platform async jobs, artifact contracts, candidate draft contracts, command runtime, and registered editor providers.

## Contracts

Distinct concepts:

```text
Async Job     work execution and status
Artifact      produced output file/payload
Candidate     shell-editable draft derived from artifact
```

Only artifact types with registered editors can enter review.

## Backend Contribution

Flow:

```text
AI/external job produces artifacts
  -> validate artifact contract
  -> create reviewable candidates for known authorable artifact types
  -> user edits candidates in shell
  -> accept runs normal command
```

Rules:

- Unknown artifact types are stored but not opened for review.
- Candidate drafts are editable in the shell.
- Accepting a candidate runs a normal backend command.
- AI output never bypasses command validation.

## Frontend Contribution

The module contributes artifact review entry points, candidate lists, diagnostics, and command dispatch to registered editors.

## Validation And Testing

Required tests:

- unknown artifacts are stored but not opened
- known artifacts create editable candidate drafts
- accepting candidates dispatches normal backend commands
- invalid artifacts produce validation issues

## Generated Docs

Generate docs for artifact types, candidate types, registered editors, validation codes, and commands.

## Compatibility

Targets `platform.app-shell@0.1`.
