---
id: modules.evidence-workbench
kind: module-spec
status: superseded
dependsOn:
  - platform.app-shell
  - platform.command-runtime
compatibleWith:
  - platform.app-shell@0.1
owns:
  - backend/modules/document-ingest/**
  - backend/modules/evidence-model/**
  - contracts/modules/evidence-workbench/**
  - contributions/evidence-workbench/**
doesNotOwn:
  - frontend/shell/**
  - backend/contract-kernel/**
supersededBy:
  - docs.specs.application-shell-docs-merge-map
reviewedAt: 2026-05-14
---

# Evidence Workbench Module

> [!warning] Deprecated module-centric view
> This note is retained as source material only. Current authority is [[ApplicationShell/implementation-guardrail-authority.md]] plus the ApplicationShell split in [[ApplicationShell/documentation-merge-map.md]]. Reusable shell behavior belongs under [[ApplicationShell/SemanticShell/README.md]]; LeumitDB product and IBM i behavior belongs under [[ApplicationShell/LeumitDB/README.md]].

## Purpose

Provide document ingestion and evidence viewing as a reference module.

DOC/DOCX/XLSX/HTML inputs become normalized artifacts and evidence models that can be explored in the shell.

## Non-Goals

- It does not define the shell metamodel.
- It does not own AI artifact intake.
- It does not make Obsidian a runtime contract source.

## Owned Paths

```text
backend/modules/document-ingest/**
backend/modules/evidence-model/**
contracts/modules/evidence-workbench/**
contributions/evidence-workbench/**
```

## Dependencies

Allowed:

- platform command runtime
- evidence/document parsing libraries
- JSON artifact stores

Forbidden:

- frontend shell internals
- workbench-specific global state

## Contracts

Contributes:

- evidence document model
- evidence section/table/anchor models
- import commands
- preview surfaces
- evidence explorer tree
- normalization jobs

## Backend Contribution

Provides:

- document normalization
- spreadsheet export
- evidence AST mapping
- evidence artifact store
- query/preview providers

## Frontend Contribution

Provides generated explorer, preview, and diagnostics surfaces for evidence documents and anchors.

## Validation And Testing

Required tests:

- DOCX normalization produces stable evidence ids
- XLSX normalization produces stable row/table anchors
- unsupported formats produce clear issues
- preview surfaces use backend artifacts

## Generated Docs

Generate:

- supported format matrix
- evidence model catalog
- import command docs

## Compatibility

Targets `platform.app-shell@0.1`.
