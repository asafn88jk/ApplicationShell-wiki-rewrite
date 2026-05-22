---
id: package.ibmi-calcite-virtual-db.resource.l0-sql-visible-type-contract
kind: spec-resource
status: draft
parent: packages.ibmi-calcite-virtual-db
dependsOn:
  - package.ibmi-calcite-virtual-db.resource.dto-boundaries
  - package.ibmi-calcite-virtual-db.resource.calcite-virtual-db-model
---

# L0 SQL-Visible Type Contract

Public L0 column DTOs use SQL-visible type metadata as the Calcite-facing import model. They do not expose DDS type codes, JT400 native type descriptors, PF/LF/IX object labels, or QDBRTVFD receiver-format fields as public schema fields.

## L0 Column Facts

Every `L0Column` requires:

- `name`
- `ordinal`
- `nullable`
- `sourceSqlTypeName`
- `jdbcType`
- `calciteTypeName`

Optional `L0Column` facts:

- `length`
- `precision`
- `scale`
- `largeObject`
- `generated`
- `identity`

## Type Mapping Rule

`sourceSqlTypeName` preserves the Db2 for i SQL-visible type. `jdbcType` preserves the JDBC metadata type code. `calciteTypeName` is the selected Calcite row-type name used to build `RelDataType`.

If Calcite needs a practical type for a DB2-native type such as `CLOB`, `BLOB`, `DBCLOB`, `XML`, `DECFLOAT`, `BOOLEAN`, or `ROWID`, the DTO still preserves the original `sourceSqlTypeName`.

## Derivation Rule

Type derivation starts from QSYS2/JDBC SQL-visible column metadata. DDS-to-SQL mappings are importer-internal context only. If type derivation fails, validation emits `ValidationIssue`; implementation must not guess.
