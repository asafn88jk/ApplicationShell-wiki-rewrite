---
id: platform.app-shell
kind: platform-spec
status: draft
dependsOn: []
compatibleWith: []
owns:
  - backend/app/**
  - ApplicationShell/SemanticShell/03-architecture/app-shell-platform/**
doesNotOwn:
  - backend/modules/**
  - contributions/**
  - frontend/shell/**
  - packages/**
reviewedAt: 2026-05-14
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# App Shell Platform

## Purpose

Define the greenfield Java + React app-shell template boundary and the platform-level design principles shared by the kernel, command runtime, and frontend shell.

The core is domain-neutral. IBM i / Calcite, document ingestion, AI artifact intake, and automation ship as reference modules or packages, not assumptions baked into the shell.

## Non-Goals

- It does not define domain-specific module behavior.
- It does not own optional backend modules.
- It does not own reusable packages such as IBM i Calcite virtual DB.
- It does not make Obsidian docs the runtime contract source.

## Owned Paths

```text
backend/app/**
ApplicationShell/SemanticShell/03-architecture/app-shell-platform/**
```

## Dependencies

The platform app shell coordinates the contract kernel, command runtime, semantic validation package, and frontend shell. It must not depend on modules.

Core Java libraries stay framework-light. Spring Boot is the reference runtime adapter. Micronaut can be added later by reusing the kernel libraries.

Only `backend/app`, `backend/contract-kernel`, and `backend/semantic-jena` are core backend packages in v1. Domain and integration features live under `backend/modules/*` and are enabled by contributions.

## Repository Shape

```text
app-template/
  backend/
    app/                    # Spring Boot runtime adapter
    contract-kernel/         # contract load/validate/generate, command runtime, diagnostics
    semantic-jena/           # Jena + SHACL helpers
    modules/                 # optional backend modules

  frontend/
    app/                     # Vite React app
    shell/                   # generic workbench shell
    controls/                # approved controls pool
    generated/               # generated TS bindings, hooks, surfaces

  contracts/
    shell/
    models/
    commands/
    surfaces/
    graphs/
    editors/
    jobs/
    settings/

  semantic/
    vocab/
    shapes/

  contributions/

  tools/
    contract-cli/
    eslint-plugin-shell/

  ApplicationShell/docs/
    specs/
    vault/
    superpowers/
```

## Design Principles

- Contracts are data-first.
- React UI is generated or assembled from approved surface types.
- Backend commands give the final verdict.
- SHACL/Jena validates graph/model rules where useful.
- Drafts can be previewed before apply.
- Apply creates a backup snapshot.
- Keep vocabulary plain: draft, preview, apply, snapshot, contract, invalid.
- Avoid heavy lifecycle language and prose-only architecture.
- Contributors and agents edit contracts plus backend handlers, not shell internals.

## Contracts

The app shell consumes normalized platform contracts from the contract kernel and registers models, commands, surfaces, graphs, editors, jobs, settings, and events.

## Backend Contribution

The Spring Boot runtime adapter loads and wires the platform packages, contribution modules, command handlers, semantic validation, and generated contract registry.

## Frontend Contribution

The frontend app renders the generic shell and generated contribution surfaces from normalized contracts.

## Validation And Testing

Required tests:

- platform starts with valid generated contracts
- invalid contracts fail startup with diagnostics
- module contributions are loaded without platform imports from modules
- generated frontend can render the shell with an empty contribution set

## Generated Docs

Generate a platform map showing registered contracts, modules, commands, surfaces, jobs, and settings.

## Compatibility

This is the root platform spec for `platform.app-shell@0.1`.
## Greenfield JETv3 Integration Notes

- See [[ApplicationShell/SemanticShell/03-architecture/semantic-jena-runtime]] for the current ApplicationShell greenfield integration boundary.
