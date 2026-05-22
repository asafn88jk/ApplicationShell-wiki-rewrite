---
id: tests.e2e-and-automation-workbench
kind: test-spec
status: draft
dependsOn:
  - platform.app-shell
  - platform.frontend-shell
  - platform.command-runtime
compatibleWith:
  - platform.app-shell@0.1
owns:
  - tests/e2e/**
  - ApplicationShell/SemanticShell/08-quality/e2e-and-automation-workbench/**
doesNotOwn:
  - backend/modules/automation-gauge/**
  - backend/modules/automation-playwright/**
  - contributions/automation-workbench/**
reviewedAt: 2026-05-14
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# E2E And Automation Testing

## Purpose

Define testing discipline, stable selectors, CI/lint gates, generated docs checks, and the boundary between external E2E verification and product automation workbench runtime.

## Non-Goals

- It does not own product automation modules.
- It does not define module-specific business workflows.
- It does not replace lower-level contract, backend command, service, or frontend tests.

## Owned Paths

```text
tests/e2e/**
ApplicationShell/SemanticShell/08-quality/e2e-and-automation-workbench/**
```

## Dependencies

External CI E2E runs outside the app, verifies the shell and reference modules, and uses Playwright and stable `data-testid` selectors.

Gauge specs are introduced for business-readable workflows once stable.

## Contracts

Test selectors must be stable and contract-aware.

Selector examples:

```text
data-testid="command.calcite.l1.apply"
data-testid="surface.calcite.l1.fields"
data-testid="table.calcite.l1.fields"
data-testid="cell.calcite.l1.fields[customerId].dataType"
data-testid="graph.calcite.l1"
data-testid="node.table.Customer"
data-testid="dialog.ibmi.connect.progress"
```

## Backend Contribution

Backend tests cover contracts, command handlers, services, semantic validation, temp directories, in-memory stores, in-memory Jena datasets, generated test contributions, and external-boundary fakes.

## Frontend Contribution

Frontend tests cover minimal shell/surface/control behavior and Playwright E2E flows with stable selectors.

## Validation And Testing

Tests are planned before implementation.

Required layers:

1. Contract tests.
2. Backend command tests.
3. Backend service tests.
4. Minimal frontend surface/control tests.
5. Playwright E2E tests with stable selectors.
6. Gauge specs for business-readable workflows once stable.

TDD rule:

Every implementation task starts with the smallest failing test that defines the behavior.

Mock policy:

Mocks are allowed at external boundaries: IBM i, browser APIs where unavoidable, network transport, time/clock, unavailable third-party systems.

Prefer real fixtures, temp directories, in-memory stores, in-memory Jena datasets, generated test contributions, and Playwright/Gauge workflows.

## CI Gates

CI fails on:

- invalid JSONC contracts
- stale generated JSON/TS/docs
- duplicate ids
- undeclared command placements
- missing handler keys
- unsupported region/surface type
- direct fetches from generated/custom surfaces
- feature-local theme tokens
- forbidden layout/card patterns
- raw shadcn/Radix imports outside controls
- graph gestures without declared command mapping
- editor surfaces without validate/save behavior
- table editor columns without value paths
- custom renderers using forbidden imports

## Generated Docs

Generate docs for selector/test-id catalog, E2E workflows, Gauge specs, CI gates, and test coverage by contribution.

## Compatibility

Targets `platform.app-shell@0.1`.
