# JETv3 QSYS2 SQL-visible L0 Import Pack

This pack defines a QSYS2-first metadata import strategy for IBM i / Db2 for i integration in JETv3.

The design replaces the old “import PF/LF/IX as L0 objects” model with a smaller SQL-visible model:

- **L0Relation**: selectable SQL-visible relation.
- **L0Column**: SQL-visible column with Calcite-facing type metadata.
- **L0AccessPath**: ordered key tuple attached to a base relation.
- **L0RelationDependency**: derived-relation dependency edge.
- **L0Constraint**: formal SQL/Db2 constraint only.

The pack intentionally avoids public DTO fields named `ddsType`, `nativeType`, `objectAttribute`, `pf`, `lf`, `ix`, `physicalFile`, or `logicalFile`.

## Design rule

JETv3 is a Calcite-facing SQL workbench. The L0 import model uses QSYS2/JDBC metadata for SQL-visible schema shape. Native DDS details stay out of public semantic DTOs.

## Important clarification folded into this pack

DB2-native SQL tables are first-class base relations, not legacy edge cases. They introduce SQL-native data types such as LOBs, XML, DECFLOAT, BOOLEAN, and ROWID. The type mapper must handle these through SQL/JDBC/Calcite metadata, not through DDS mapping tables.

SQL-native tables also carry formal PK, unique, and FK relationship metadata through Db2 catalog constraints. These constraints are imported as `L0Constraint`. DDS PF/LF key metadata is not promoted to FK metadata.

## Source basis

Primary IBM references:
- Db2 for i catalog views: https://www.ibm.com/docs/en/i/7.5.0?topic=reference-db2-i-catalog-views
- QSYS2.SYSFILES: https://www.ibm.com/docs/en/i/7.5.0?topic=services-sysfiles-view
- QSYS2.SYSTABLES: https://www.ibm.com/docs/en/i/7.4.0?topic=views-systables
- QSYS2.SYSCOLUMNS: https://www.ibm.com/docs/en/i/7.6.0?topic=views-syscolumns
- QSYS2.SYSINDEXES: https://www.ibm.com/docs/en/i/7.4.0?topic=views-sysindexes
- QSYS2.SYSKEYS: https://www.ibm.com/docs/en/i/7.4.0?topic=views-syskeys
- Db2 for i data types: https://www.ibm.com/docs/en/i/7.6.0?topic=elements-data-types
- DDS/SQL data type mappings: https://www.ibm.com/support/pages/ddssql-data-type-mappings
- CREATE INDEX: https://www.ibm.com/docs/en/i/7.4.0?topic=statements-create-index

Primary Calcite references:
- Schema: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Schema.html
- SchemaPlus: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/SchemaPlus.html
- Table: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Table.html
- RelDataType: https://calcite.apache.org/javadocAggregate/org/apache/calcite/rel/type/RelDataType.html
- Adapter documentation: https://calcite.apache.org/docs/adapter.html
