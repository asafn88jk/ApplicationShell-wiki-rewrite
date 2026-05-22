---
id: module.ibmi-calcite-workbench.resource.catalog-import-policy
kind: spec-resource
status: draft
parent: leumitdb.ibmi-calcite-workbench
sourceMaterial:
  - materials/jetv3_ibmi_research_pack/01_condensed_reference/ibmi_connection_and_ports.md
  - materials/jetv3_ibmi_research_pack/04_qsys2_sql/catalog_native_files.sql
  - materials/jetv3_ibmi_research_pack/04_qsys2_sql/columns_and_fields.sql
  - materials/jetv3_ibmi_research_pack/04_qsys2_sql/members_and_stats.sql
  - materials/jetv3-ibmi-qsys-qsys2-quirks-pack/
  - materials/jetv3-qsys2-sql-visible-l0-import-pack/
---

# Catalog Import Policy

IBM i catalogs can be too large to fetch broadly. Metadata import must be scoped by an explicit import request, not by overloading the connection profile.

## Connection Profile Ownership

Connection profiles are owned by the workbench module. A virtual DB package may reference an imported metadata snapshot or package artifact, but it must not own live credentials or user connection state.

Required user-facing connection profile settings:

- host
- username
- password
- use TLS flag
- default schema

The connection profile UI must not expose JDBC naming mode, library list, metadata filters, connection pool settings, timeout settings, per-service ports, or CCSID/bidi settings in v1. Public L0 import records SQL-visible relations and columns; CCSID casts and bidi conversion are L1 expression decisions.

## Backend JDBC Construction

Backend code builds JDBC connections from the clean profile plus operation-specific intent. The user profile does not mirror every Toolbox JDBC property.

Default metadata/query JDBC URL shape:

```text
jdbc:as400://{host}/{defaultSchema}
```

Required JDBC properties for non-interactive backend use:

```properties
user={username}
password={password}
prompt=false
secure={useTls}
access=read only
```

Rules:

- Always set `prompt=false`; backend services must fail explicitly instead of opening Toolbox prompts.
- Use the profile `defaultSchema` in the JDBC URL. Do not use a library list in v1.
- Do not expose JDBC naming mode. Use the driver default unless a future implementation proof shows a specific backend-only need.
- Use `access=read only` for metadata import, diagnostics queries, and preview/read flows.
- Do not expose port fields in the v1 profile. Diagnostics may report the IBM i host-server ports involved, and backend connection code uses JT400/driver defaults unless an advanced backend-only override is explicitly specified later.
- Keep `translate binary=false` by default. Do not globally translate binary/varbinary data as character data.

## Diagnostics Policy

Connection diagnostics report per-capability status, not a single ping result. The initial capabilities are:

- sign-on/authentication
- JDBC metadata query
- QSYS2 catalog query
- remote command call
- native record-level access
- text field metadata visibility

Diagnostics may show the related host server or port when known. Port values are diagnostics defaults, not hard-coded assumptions.

## Import Scope

Metadata import requires an explicit import-time scope:

- target SQL names
- allowed schemas
- optional allowed relation names
- include related access paths flag
- include related derived relations flag
- maximum row/object count guardrail

The workbench must reject unbounded full-catalog import unless an operator-only mode is explicitly added later. Scope controls belong to the import action or import wizard, not to the saved connection profile.

## Import Result

An import produces a metadata snapshot read model. The snapshot records:

- connection profile id
- import scope
- QSYS2 query source ids
- imported relation, column, access-path, dependency, and constraint counts
- warnings for partial or skipped objects
- timestamp

The L0 import result feeds table, graph, and code editor projections. Compiling a virtual database snapshot must reference explicit L0 import results.

## Field Hint Policy

Field analysis that reads data values is an explicit on-demand action against one selected field. It is used only to show a transient hint to the user, such as possible enum values or date-like patterns.

The system must not persist:

- raw sampled values
- decoded sampled values
- sample-derived conclusions
- sample capture artifacts

If the user turns a hint into an L1 mapping, only the authored L1 mapping is persisted.
