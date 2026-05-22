# Calcite / Avatica / AFSQL Technical Glossary

## Calcite runtime model

| Term | Exact role for this integration |
|---|---|
| `Schema` | Calcite object that exposes table names, sub-schema names, functions, and expression metadata. Implement with `AbstractSchema` for JET virtual namespaces. |
| `SchemaPlus` | Calcite wrapper around `Schema`; used during model construction and root schema registration. Treat as mutable runtime registration context, not durable truth. |
| `SchemaFactory` | Creates a `Schema` from model operands. Use it as the canonical entry point from `contextId` + projection bundle to runtime Calcite schema. |
| `Table` | Base interface for something queryable with a row type and statistics. Use one table object per L0 raw table, L1 projection, or L2 derived projection. |
| `AbstractTable` | Convenience base class for implementing `Table`. Override `getRowType` and `getStatistic`. |
| `ScannableTable` | Simplest table: provides `Enumerable<Object[]> scan(DataContext)`. Good for spikes; poor for pushdown. |
| `FilterableTable` | Allows Calcite to pass mutable filter list to the table. Useful when a sidecar can consume simple predicates. |
| `ProjectableFilterableTable` | Allows projection and filter pushdown. Best first real target for IBM i row retrieval because it prevents fetching unused columns. |
| `TranslatableTable` | Allows custom relational expression generation. Use only when you need custom convention/rules, LF/IX physical access path selection, or advanced pushdown. |
| `RelDataTypeFactory` | Builds SQL-visible row/field types. The compiler maps L1 field definitions to `RelDataType` fields. |
| `RelDataType` | Calcite type descriptor for SQL fields, structs, precision, scale, nullability, charset/collation where supported. |
| `Statistic` | Planner-facing table metadata: row count, unique keys, referential constraints, collations, distribution. |
| `Statistics` | Utility class for common `Statistic` instances. Use for simple static metadata; implement `Statistic` directly when overlays must drive all facets. |
| `RelCollation` | Ordered column metadata. Use to represent LF/IX key ordering when known. |
| `RelReferentialConstraint` | Planner-facing FK/UK relationship. Map relationship overlays to this for Calcite. |
| `RelOptTable` | Planner representation of a table. Appears once Calcite has resolved catalog/schema/table into optimization context. |
| `SqlOperatorTable` | Registry of SQL functions/operators. Use custom operator table or chained operator table for JET scalar functions. |
| `ScalarFunction` | Java method exposed as SQL scalar function. Useful for small transforms. Prefer generated projection expressions where possible. |
| `TableFunction` | SQL function that returns a table. Useful for diagnostic access, not canonical table exposure. |
| `TableMacro` | Function that returns a `TranslatableTable`; useful for parameterized views/projections. |
| `AggregateFunction` | User-defined aggregate. Usually not needed for first IBM i projection work; include only when L2 query semantics require it. |
| `SqlValidator` | Validates SQL against Calcite catalog, type system, and operator table. Needed for SQL editor/autocomplete correctness. |

## Avatica model

| Term | Role |
|---|---|
| Avatica | Remote JDBC framework from Calcite; client/server protocol for JDBC operations. |
| `Meta` | Server-side command handler for statements and metadata. This is the integration point for arbitrary PK/FK/index metadata. |
| `JdbcMeta` | `Meta` implementation backed by a JDBC connection. Can delegate execution to Calcite JDBC, but overlay metadata still needs custom/decorated methods. |
| `MetaResultSet` | Avatica result wrapper for metadata rows. Custom metadata methods return these. |
| `ConnectionHandle` | Avatica connection id. Use to route per-context metadata. |
| `StatementHandle` | Avatica statement id. Not the right place for static catalog metadata. |
| Remote JDBC URL | Usually `jdbc:avatica:remote:url=http://host:port;serialization=protobuf`. |

## Arrow Flight SQL model

| Term | Role |
|---|---|
| Arrow Flight SQL | SQL protocol over Arrow Flight RPC. Good future fit for columnar result transfer and analytics clients. |
| `CommandStatementQuery` | Flight SQL command for running a SQL statement. |
| `CommandGetCatalogs` | Metadata command equivalent to JDBC catalogs. |
| `CommandGetDbSchemas` | Metadata command equivalent to JDBC schemas. |
| `CommandGetTables` | Metadata command equivalent to JDBC tables. |
| `CommandGetPrimaryKeys` | Metadata command equivalent to JDBC primary keys. |
| `CommandGetImportedKeys` | Metadata command equivalent to JDBC imported keys. |
| `CommandGetExportedKeys` | Metadata command equivalent to JDBC exported keys. |
| `CommandGetCrossReference` | Metadata command equivalent to JDBC cross-reference FK metadata. |
| ADBC | Arrow Database Connectivity; potential future client ecosystem. |

## JETv3-specific vocabulary proposed here

| Term | Definition |
|---|---|
| `VirtualCatalog` | In-memory compiled model for one JET context: schemas, tables, fields, keys, indexes, functions. |
| `VirtualSchemaId` | Protocol-neutral schema identity; rendered as Calcite schema, JDBC schema, or AFSQL db_schema. |
| `VirtualTableId` | Protocol-neutral table/projection identity. |
| `NativeObjectRef` | IBM i origin: system alias, library, object, member, record format, object type. |
| `FieldTransform` | One input field to one output field conversion. |
| `FieldUnpack` | One physical input field to multiple semantic output fields. |
| `FieldCompose` | Multiple input fields to one semantic output field. |
| `FieldMapping` | Direct field-to-field mapping preserving source identity and type lineage. |
| `RelationshipOverlay` | Canonical PK/FK/UK relationship object with provenance and visibility flags. |
| `AccessPathOverlay` | Canonical LF/IX key/order/unique metadata object with provenance and visibility flags. |
