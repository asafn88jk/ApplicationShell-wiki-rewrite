# Source Extracts and Compact Notes

These are paraphrased implementation notes, not copied documentation.

## Apache Calcite

### Calcite overview/docs
Source: https://calcite.apache.org/docs/

Relevant note: Calcite is a framework for SQL parsing, validation, relational algebra, optimization, and adapter-based data access. It does not own storage. This matches a virtual database sidecar over IBM i metadata and row access.

### Calcite model docs
Source: https://calcite.apache.org/docs/model.html

Relevant note: Calcite can load models that register schemas. Custom schemas are typically created through `SchemaFactory` and operands. For JETv3, this supports a model entry containing `contextId` and `schemaName`, but the durable truth should be L0/L1/overlay DTOs.

### Adapter docs
Source: https://calcite.apache.org/docs/adapter.html

Relevant note: Adapters expose data sources to Calcite. Table interfaces range from simple scan to filter/project pushdown and custom relational translation. Use `ProjectableFilterableTable` first, `TranslatableTable` only when physical LF/IX selection needs custom rules.

### `Statistic`
Source: https://calcite.apache.org/javadocAggregate/org/apache/calcite/schema/Statistic.html

Relevant note: `Statistic` is planner metadata. It can provide row counts, keys, collations, distribution, and referential constraints. It is not the JDBC metadata source.

### `RelCollation`
Source: https://calcite.apache.org/javadocAggregate/org/apache/calcite/rel/RelCollation.html

Relevant note: `RelCollation` represents sort/order traits over fields. It is the right Calcite vocabulary for LF/IX key order metadata.

### `RelReferentialConstraint`
Source: https://calcite.apache.org/javadocAggregate/org/apache/calcite/rel/RelReferentialConstraint.html

Relevant note: Calcite has a planner-facing referential constraint object. Use it for relationship overlays only after verifying exact implementation API in the selected Calcite version.

## Avatica

### Avatica `Meta`
Source: https://calcite.apache.org/avatica/javadocAggregate/org/apache/calcite/avatica/Meta.html

Relevant note: `Meta` is the server-side surface for both statement execution and metadata calls. JETv3 should use/decorate `JdbcMeta` for execution but override metadata methods from `VirtualCatalogMetadataService`.

### Avatica client/server references
Sources:
- https://calcite.apache.org/avatica/docs/client_reference.html
- https://calcite.apache.org/avatica/docs/server_reference.html

Relevant note: Avatica remote JDBC allows JDBC clients to connect over HTTP with JSON or protobuf serialization. Use protobuf by default unless debugging demands JSON.

## Arrow Flight SQL

### Flight SQL specification
Source: https://arrow.apache.org/docs/format/FlightSql.html

Relevant note: Flight SQL defines standard commands for SQL execution and metadata including catalogs, schemas, tables, primary keys, imported keys, exported keys, and cross references. These map directly to the metadata DTOs needed for Avatica.

### Arrow Java Flight SQL JDBC driver
Source: https://arrow.apache.org/java/main/flight_sql_jdbc_driver.html

Relevant note: The Flight SQL JDBC driver expects a Flight SQL service. It does not make Calcite a Flight SQL server automatically. JETv3 needs a producer/server only in a later phase.

## IBM i

### DDS physical/logical files
Sources:
- https://www.ibm.com/docs/en/i/7.5.0?topic=files-physical
- https://www.ibm.com/docs/en/i/7.5.0?topic=files-logical

Relevant note: PFs own stored records; LFs can define access paths, joins, multiple formats, and select/omit behavior. Therefore LFs must be classified before mapping to indexes or projections.

### QDBRTVFD
Source: https://www.ibm.com/docs/en/i/7.5.0?topic=ssw_ibm_i_75/apis/qdbrtvfd.htm

Relevant note: Runtime file description APIs are important for native DDS facts. QSYS2 catalog views are useful, but they should not be the only source of DDS-native truth.

### QSYS2 catalog views
Sources:
- https://www.ibm.com/docs/en/i/7.5.0?topic=services-sysfiles-view
- https://www.ibm.com/docs/en/i/7.5.0?topic=services-systables-view
- https://www.ibm.com/docs/en/i/7.5.0?topic=services-syscolumns2-view
- https://www.ibm.com/docs/en/i/7.5.0?topic=views-sysindexes
- https://www.ibm.com/docs/en/i/7.5.0?topic=views-syskeys
- https://www.ibm.com/docs/en/i/7.5.0?topic=views-syskeycst

Relevant note: These views provide SQL-facing metadata, object classifications, columns, indexes, keys, and constraints. Use them as supplementary/important metadata and reconcile against native DDS facts.
