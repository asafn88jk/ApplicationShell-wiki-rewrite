---
id: platform.docs-and-telemetry
kind: platform-spec
status: draft
dependsOn:
  - platform.app-shell
  - platform.contract-kernel
compatibleWith:
  - platform.app-shell@0.1
owns:
  - ApplicationShell/docs/vault/**
  - .agent-runs/**
  - ApplicationShell/SemanticShell/08-quality/docs-and-telemetry/**
doesNotOwn:
  - contracts/**
  - frontend/generated/**
  - backend/modules/**
reviewedAt: 2026-05-14
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# Docs And Telemetry

## Purpose

Define Obsidian docs as a projection target and structured agent telemetry as artifact-backed feedback for improving schemas, lint rules, templates, and contribution guidance.

## Non-Goals

- Obsidian docs are not runtime contract sources.
- Free-form run journals are not the primary telemetry record.
- Generated docs do not replace source contracts.
- Telemetry does not own module behavior.

## Owned Paths

```text
docs/vault/**
.agent-runs/**
ApplicationShell/SemanticShell/08-quality/docs-and-telemetry/**
```

## Dependencies

Docs generation depends on normalized contracts, generated artifacts, and module contribution maps.

Telemetry depends on command/test/lint outputs, diffs, generated docs checks, and validation failures.

## Contracts

Generated docs are derived from contracts. Handwritten docs use frontmatter linking them to related contracts and generated companions.

## Backend Contribution

Backend tooling emits structured run and event records:

```text
.agent-runs/runs/*.json
.agent-runs/events/*.jsonl
docs/vault/Agent Metrics/*.md
```

Track:

- contract validation failures
- stale generated docs
- direct fetch/style/layout lint violations
- test coverage by contribution
- e2e failures by selector/surface
- backend command rejection mapping defects
- files touched per task
- custom renderer usage
- dependency additions requested or avoided
- repeated helper duplication
- mocks introduced
- retries per task
- review rejection reasons

## Frontend Contribution

Frontend generated docs include shell regions, surfaces, graph types, editor modules, async jobs, modals/settings, selector/test-id catalog, contribution maps, and diagrams.

## Validation And Testing

Required checks:

- generated docs are current
- generated docs link to source contracts
- handwritten docs link to generated companions where applicable
- telemetry JSON conforms to schema
- metrics generator can project telemetry into Obsidian dashboards

## Generated Docs

Obsidian is the docs projection target.

Use it for:

- generated docs from contracts
- contribution guides
- module maps
- command/surface catalogs
- diagrams
- testing workflow docs
- reference-module walkthroughs

Do not use it for:

- command definitions
- model schemas
- UI metamodel enforcement
- generated source code

Docs lifecycle:

```text
contract edited
  -> contract-cli normalize
  -> generate TS/Java artifacts
  -> generate Obsidian docs
  -> CI checks generated files are current
```

Feedback loop:

```text
telemetry JSON
  -> metrics generator
  -> Obsidian dashboard
  -> update lint rules / schemas / templates / contribution guide
```

## Compatibility

Targets `platform.app-shell@0.1`.
