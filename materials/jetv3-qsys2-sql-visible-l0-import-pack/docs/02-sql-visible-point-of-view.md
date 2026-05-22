# 02 — SQL-visible Point of View

## Decision

JETv3 L0 import uses a SQL-visible QSYS2-first point of view.

QSYS2/JDBC metadata supplies the Calcite-facing schema shape. SQL-visible names and SQL-visible data types are the public L0 facts used to build Calcite schemas.

Calcite models schemas, tables, and row types through `Schema`, `SchemaPlus`, `Table`, and `RelDataType`. Sources: Calcite `Schema` API https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Schema.html, `SchemaPlus` API https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/SchemaPlus.html, `Table` API https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Table.html, `RelDataType` API https://calcite.apache.org/javadocAggregate/org/apache/calcite/rel/type/RelDataType.html.

## What the decision removes

The public DTO model does not expose:

- DDS type codes
- native object attributes
- PF/LF/IX labels
- QDBRTVFD receiver-format details
- DSPFD/DSPFFD command-output shape
- JT400 native type descriptors as public schema fields

Those details belong in importer internals, diagnostics, and future enrichment layers.

## DB2-native SQL tables are first-class

SQL tables are normal base relations. They are not an afterthought of the DDS bridge. They introduce SQL-native type and constraint behavior that is absent from DDS-centric thinking:

- LOB columns: CLOB, BLOB, DBCLOB
- XML
- BOOLEAN
- DECFLOAT
- ROWID
- identity columns
- generated columns
- formal PK/unique/FK constraints

The type importer reads SQL-visible metadata from QSYS2.SYSCOLUMNS and JDBC metadata. Source: IBM SYSCOLUMNS documentation https://www.ibm.com/docs/en/i/7.6.0?topic=views-syscolumns; IBM Db2 for i data types https://www.ibm.com/docs/en/i/7.6.0?topic=elements-data-types.

## Why this serves Calcite

Calcite needs a relation name, fields, nullability, SQL-compatible types, and stable row type construction. It does not need DDS storage history to parse, validate, or generate SQL. Native metadata is valuable for explanation and repair, not for the public L0 semantic API.
