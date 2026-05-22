---
id: modules.automation-workbench
kind: module-spec
status: draft
dependsOn:
  - platform.app-shell
  - platform.contract-kernel
  - platform.command-runtime
  - platform.frontend-shell
compatibleWith:
  - platform.app-shell@0.1
owns:
  - backend/modules/automation-model/**
  - backend/modules/automation-gauge/**
  - backend/modules/automation-playwright/**
  - contributions/automation-workbench/**
  - contracts/modules/automation-workbench/**
  - ApplicationShell/modules/automation-workbench/**
doesNotOwn:
  - frontend/shell/**
  - tests/e2e/**
reviewedAt: 2026-05-14
---

# Automation Workbench Module

## Purpose

Provide product functionality for authoring, coordinating, and reviewing automation workflows using shell primitives.

Gauge and Playwright have separate roles: external CI E2E verifies the template, while the Automation Workbench Runtime is product functionality.

## Non-Goals

- It does not own external CI E2E tests.
- It does not define the platform testing strategy.
- It does not bypass shell commands, jobs, panels, or validation issues.
- It does not make Gauge or Playwright founding platform dependencies.

## Owned Paths

```text
backend/modules/automation-model/**
backend/modules/automation-gauge/**
backend/modules/automation-playwright/**
contributions/automation-workbench/**
contracts/modules/automation-workbench/**
ApplicationShell/modules/automation-workbench/**
```

## Dependencies

Allowed dependencies include Code Editor Surface, Table Editor Surface, Async Job, Panel, ValidationIssue, artifacts, Gauge provider integration, and Playwright provider integration.

## Contracts

The module contributes automation models, Gauge/spec language modules, Playwright coordination providers, async job providers, panels, validation issues, and artifacts.

## Backend Contribution

Backend modules/plugins run or coordinate Gauge/Playwright and expose job state, artifacts, diagnostics, and commands.

Possible modules:

```text
backend/modules/automation-model
backend/modules/automation-gauge
backend/modules/automation-playwright
contributions/automation-workbench
```

## Frontend Contribution

The module uses shell primitives for authoring and review: Code Editor Surface, Table Editor Surface, Async Job, Panel, ValidationIssue, and artifacts.

## Validation And Testing

Required tests:

- automation jobs expose durable job state
- generated artifacts can be opened through registered editors
- Gauge/spec authoring uses code editor language modules
- Playwright coordination reports validation issues and result targets

## Generated Docs

Generate docs for automation models, job providers, commands, artifact types, result targets, and editor language modules.

## Compatibility

Targets `platform.app-shell@0.1`.
