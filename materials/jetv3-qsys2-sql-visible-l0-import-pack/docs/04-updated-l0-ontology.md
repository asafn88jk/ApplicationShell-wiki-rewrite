# 04 — Updated L0 Ontology

## L0Relation

A selectable SQL-visible relation.

Kinds:

- `BASE`: SQL table or DDS PF visible through SQL.
- `DERIVED`: SQL view, DDS LF imported as selectable relation, join-like derived relation visible through SQL.

`L0Relation` is the only public object that represents a selectable target.

## L0Column

A SQL-visible column of an `L0Relation`.

It carries:

- SQL-visible column name
- ordinal position
- nullability
- source SQL type name
- JDBC type code
- Calcite type name
- precision/scale/length when present
- large-object flag when present

It does not carry DDS type.

## L0AccessPath

An ordered key tuple attached to a base relation.

It carries:

- base relation ID
- provider name
- provider kind
- key tuple
- derived usable prefixes
- uniqueness when known
- coverage
- diagnostics

It is not selectable.

## L0RelationDependency

A dependency edge from one relation to another.

Examples:

- SQL view depends on base table.
- DDS LF imported as relation depends on base relation.
- Join-like derived relation depends on multiple base relations.

## L0Constraint

A formal SQL/Db2 constraint.

Kinds:

- `PRIMARY_KEY`
- `UNIQUE`
- `FOREIGN_KEY`
- `CHECK`

Only catalog-backed constraints enter this object. Access paths and LF joins do not create `L0Constraint`.
