---
id: module.ibmi-calcite-workbench.resource.ibmi-metadata-model
kind: spec-resource
status: draft
parent: leumitdb.ibmi-calcite-workbench
sourceMaterial:
  - materials/jetv3-qsys2-sql-visible-l0-import-pack/
  - materials/jetv3_ibmi_research_pack/04_qsys2_sql/catalog_native_files.sql
  - materials/jetv3_ibmi_research_pack/04_qsys2_sql/columns_and_fields.sql
  - materials/jetv3-ibmi-qsys-qsys2-quirks-pack/
---

# IBM i Metadata Model

The public L0 metadata model is SQL-visible and Calcite-facing. It uses QSYS2/JDBC metadata to represent selectable relations, columns, access paths, relation dependencies, formal constraints, and diagnostics.

Native IBM i terms such as PF, LF, IX, record format, DDS name, and JT400 field description are importer context. They may appear in diagnostics or future enrichment artifacts, but they are not public L0 object families.

## Public L0 Objects

Public L0 uses these DTO families:

- `L0Relation`
- `L0Column`
- `L0AccessPath`
- `L0RelationDependency`
- `L0Constraint`
- `L0Diagnostic`

## Relations

`L0Relation` is a selectable SQL-visible relation.

Relation kinds:

- `BASE`: SQL table or DDS physical file visible through SQL.
- `DERIVED`: SQL view or DDS logical file visible through SQL.

SQL indexes and native index-like providers are not `L0Relation` objects. They are modeled as `L0AccessPath` when enough ordered-key metadata is available.

## Columns

`L0Column` is a SQL-visible column on an `L0Relation`.

Required column facts:

- SQL-visible column name
- ordinal position
- nullability
- source SQL type name
- JDBC type code
- Calcite type name
- length, precision, and scale where present
- large object flag where present

Public L0 columns do not expose DDS type codes or JT400 native type descriptors.

## Access Paths

`L0AccessPath` is an ordered key tuple attached to a base relation. It is not selectable.

The model preserves tuple order and usable prefixes. It must not represent keys as independent per-column booleans.

## Dependencies And Constraints

`L0RelationDependency` records derived relation dependencies, such as a SQL view depending on a base relation.

`L0Constraint` records formal SQL/Db2 constraints only:

- primary key
- unique
- foreign key
- check

Access paths, logical-file keys, and name similarity do not create formal constraint facts.

## Sampling Rule

Metadata nodes do not store sample values, decoded sample values, or sample-derived conclusions.
