---
id: packages.ibmi-calcite-virtual-db
kind: package-spec
status: draft
dependsOn:
  - platform.contract-kernel
compatibleWith:
  - platform.app-shell@0.1
owns:
  - packages/ibmi-calcite-virtual-db/**
  - backend/modules/ibmi-calcite-virtual-db/**
  - implementations/leumitdb/contracts/virtual-db-model/**
doesNotOwn:
  - frontend/shell/**
  - frontend/controls/**
  - contributions/ibmi-calcite-workbench/**
reviewedAt: 2026-05-14
sourceMaterial:
  - materials/calcite-avatica-afsql-implementation-pack/
  - /home/anahum/git/JTOpen/
  - materials/jetv3-qsys2-sql-visible-l0-import-pack/
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# IBM i Calcite Virtual DB Package

## Purpose

Provide a reusable IBM i virtual database runtime built from JT400, virtual database artifacts, Calcite, and Avatica.

The package lets the workbench author a portable virtual DB artifact, then exposes that artifact through Calcite execution and Avatica remote JDBC.

## Non-Goals

- It does not own the workbench UI.
- It does not define shell layout or controls.
- It does not store graph-only relationship state.
- It does not make REST the primary SQL/data interface.
- It does not require Drools or a business rule engine in v1.

## Owned Paths

```text
packages/ibmi-calcite-virtual-db/**
backend/modules/ibmi-calcite-virtual-db/**
implementations/leumitdb/contracts/virtual-db-model/**
```

## Dependencies

Allowed:

- JT400 for IBM i access.
- Apache Calcite for schema/runtime/query execution.
- Apache Calcite Avatica for remote JDBC.
- Platform contract and validation types.

Forbidden:

- Imports from workbench UI modules.
- Imports from `frontend/shell`.
- Workbench-specific graph state as runtime metadata.

## Contracts

The package consumes and emits JSON contracts for:

- connection profiles
- SQL-visible L0 import results
- virtual databases
- virtual database snapshots
- schemas
- tables/views
- columns
- transforms
- relationships
- validation issues
- query requests/results

SQL-visible L0 DTOs are defined from QSYS2/JDBC metadata. JTOpen context remains binding for connection construction and optional importer diagnostics, not public L0 schema shape.

DTO family boundaries are defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/dto-boundaries|DTO Boundaries]]. Implementation-ready contracts must preserve those boundaries and must not merge connection, import scope, working state, compiled snapshot, runtime health, diagnostics, operations, or validation issue DTOs.

L0 column type DTO requirements are defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract|L0 SQL-Visible Type Contract]]. Public L0 columns must preserve SQL-visible type facts before Calcite row-type construction.

SHACL may validate virtual database rules when useful.

## Backend Contribution

The package provides:

- JT400 adapter.
- Virtual database model.
- Metadata fetch service.
- Calcite schema factory.
- Calcite JDBC execution path.
- Avatica server/runtime.
- Validation service.
- Query result paging.
- Optional control API for health, metadata fetch, validation, jobs, and settings.

REST or HTTP JSON endpoints are for control operations. Avatica is the v1 SQL/data interface.

JDBC runtime policy is backend-owned. The user-facing connection profile stays concise, while runtime policy sets JTOpen properties such as disabled prompting, read-only access, TLS flag, and binary translation behavior.

## Virtual Database And Snapshot Model

A virtual database is the durable SQL namespace boundary. It is not a connection profile and it is not an Avatica session.

The package model separates:

- virtual database: editable semantic namespace and object definitions
- connection profile: source access settings owned by the workbench module
- L0 import result: immutable SQL-visible relation, column, access-path, dependency, constraint, and diagnostic facts used as compiler input
- virtual database snapshot: immutable compiled SQL surface served by Calcite/Avatica
- sidecar endpoint: runtime serving one or more active snapshots

Snapshot compilation is explicit. Saving a table, view, field mapping, or SQL view updates working virtual database state only. Avatica exposes the active compiled snapshot.

## SQL Namespace Rules

The user-facing SQL namespace is domain-oriented:

```text
catalog = virtual database id
schema  = semantic schema name
object  = SQL-visible table, view, or function
```

Generated semantic views and saved SQL views share the same visible schema namespace. Pipeline terms such as L1 and L2 are compiler metadata, not required schema names.

L1/internal augmentation objects and raw IBM i source projections are not exposed through normal Avatica JDBC metadata. If an internal/debug exposure exists, it must be a separate declared capability and not the default SQL surface.

Name collision is forbidden. A saved SQL view cannot replace or shadow an existing SQL-visible object.

## Calcite And Avatica Rules

Calcite may use nested `SchemaPlus` structures internally. The Avatica/JDBC metadata surface exposes the compiled visible projection as JDBC catalog/schema/table metadata.

Avatica is not an authoring API. The package must not rely on Avatica `CREATE` or other DDL execution to create saved SQL views. Saved SQL views are authored through AppShell commands, compiled into virtual database snapshots, then exposed through Calcite/Avatica.

## Frontend Contribution

None directly. The workbench module contributes the UI and calls the package through declared commands and providers.

## Validation And Testing

Required tests:

- virtual database validates without IBM i runtime
- invalid mappings produce `ValidationIssue`
- Calcite schema exposes authored tables and columns
- Avatica query path can execute a smoke query
- authored relationships are exposed through JDBC metadata where supported
- metadata fetch can run against a fake or test IBM i adapter
- saved SQL views appear in JDBC metadata only after explicit snapshot compilation
- Avatica DDL is not required for authoring saved SQL views

Mocks are allowed at the IBM i boundary. Prefer real Calcite/Avatica tests for package behavior.

Contract tests must verify that imported metadata snapshots preserve JTOpen record-format and field-description facts before SQL/Calcite derivation.

## Generated Docs

Generate docs for:

- virtual DB artifact shape
- Avatica connection usage
- authored relationship metadata behavior
- supported control operations
- validation issue codes

## Compatibility

Targets `platform.app-shell@0.1`.

The package must remain usable outside the workbench through Java APIs and Avatica remote JDBC.
