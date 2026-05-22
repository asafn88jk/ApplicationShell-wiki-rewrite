---
id: package.ibmi-calcite-virtual-db.resource.calcite-virtual-db-model
kind: spec-resource
status: draft
parent: packages.ibmi-calcite-virtual-db
sourceMaterial:
  - materials/jetv3_ibmi_research_pack/00_INDEX/deep_research_summary.md
  - materials/jetv3_ibmi_research_pack/01_condensed_reference/ibmi_data_types.md
  - materials/calcite-avatica-afsql-implementation-pack/
  - /home/anahum/git/JTOpen/
  - materials/jetv3-ibmi-qsys-qsys2-quirks-pack/
  - materials/jetv3-qsys2-sql-visible-l0-import-pack/
---

# Calcite Virtual DB Model

The virtual DB package turns imported IBM i metadata and authored mappings into a portable Calcite runtime artifact. The package must remain usable outside the workbench through Java APIs and Avatica remote JDBC.

## Ownership Boundary

The workbench owns live connection profiles, metadata import scope, authoring surfaces, and user commands.

The virtual DB package owns:

- imported metadata snapshot inputs
- virtual database artifact shape
- explicit compiled snapshot shape
- Calcite schema declarations
- tables and views
- columns
- relationships
- field transforms
- validation issue codes
- Calcite schema factory
- Avatica runtime integration

## Core Model Terms

| Term | Meaning |
|---|---|
| L0 import result | Immutable SQL-visible relation, column, access-path, dependency, constraint, and diagnostic facts imported from IBM i through QSYS2/JDBC metadata. |
| Virtual database | Editable semantic SQL namespace built from generated and authored objects. |
| Virtual database snapshot | Immutable compiled SQL surface served by Calcite/Avatica. |
| Calcite schema | Runtime schema exposed to Calcite. |
| Nested schema | Child schema used when library, namespace, or package hierarchy requires it. |
| Schema namespace | Stable naming scope for Calcite table, function, and relationship exposure. |
| Table mapping | Mapping from L0 relation and column facts to a Calcite table or view. |
| Saved SQL view | SQL-visible view object authored from a saved query. |
| Field mapping | Mapping from L0 column facts to SQL/Calcite column facts. |
| Field transform | Authored expression that derives one exposed value from one or more L0 columns. |
| Field aggregation/transformation | Authored transformation that derives one exposed value from one or more native fields. |
| Relationship overlay | Authored PK/FK or relationship fact not represented by formal SQL/Db2 constraints. |
| L0 model | Imported SQL-visible metadata level. |
| L1 model | Internal augmentation level used by the compiler. |
| Visible semantic schema | User-facing JDBC schema containing generated semantic views and saved SQL views. |

## L0 To L1 Rule

L0 imported metadata may map one-to-many into L1 authored artifacts. One SQL-visible relation may produce multiple exposed tables, views, columns, functions, or transforms when the authoring model requires it.

The package must preserve source references from generated artifacts back to the L0 relation, column, access-path, dependency, and constraint facts that produced them.

QSYS2/JDBC SQL-visible metadata defines public L0 schema shape. JTOpen source context remains binding for connection policy and optional importer diagnostics.

## Visible SQL Namespace Rule

The default Avatica/JDBC surface exposes semantic schemas, not pipeline stages.

```text
catalog = virtual database id
schema  = semantic schema name, such as crm or finance
object  = SQL-visible table, view, or function
```

Generated semantic views and saved SQL views share the same schema namespace. Object metadata may record whether an object is generated or authored, but namespace names must not encode lifecycle ceremonies.

L1/internal augmentation objects remain compiler-private in the normal surface.

## Saved SQL View Rule

A saved SQL query is a SQL-visible view object in the working virtual database.

Saving a query changes working state only. Explicit snapshot compilation builds the immutable virtual database snapshot that Avatica serves.

Name collision is forbidden across all SQL-visible objects in the same schema.

Avatica does not create saved views. AppShell commands author working state; the compiler publishes snapshots; Avatica exposes the active snapshot.

## Type Rule

Every exposed column must preserve:

- L0 relation and column source references
- source SQL type name
- JDBC type code
- SQL type
- derived Calcite type
- text expression policy when authored

## Text Expression Rule

Every generated L1 text expression wraps the source expression with `TRIM(...)`. CCSID casting is record-level opt-in, and bidi conversion is per-field opt-in.

Detailed DTO requirements for trim, record-level CCSID cast, and per-field bidi conversion are defined in [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/text-expression-contract|Text Expression Contract]].

## Relationship Rule

Authored PK overrides, FK overlays, based-on file relationships, access path facts, and discovered constraints must be represented as explicit model facts. They must not live only in graph UI state.
