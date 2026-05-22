# Current Architecture Model — Repo-Neutral

## Updated constraint

This pack leaves the JETv3 repository alone. It does not read, inspect, modify, or infer exact file paths. It defines a self-contained implementation reference compatible with the stated architecture:

- L0 metadata snapshot is IBM i imported truth.
- L1 projection definition is editable semantic truth.
- Calcite runtime is generated from L0 + L1 + overlays.
- Sidecar exposes a virtual database.
- Avatica/JDBC is current transport.
- AFSQL is future transport.
- Jena/SHACL/UI are outside this pack except metadata compatibility.

## Runtime components

```text
+-----------------------------+
| JETv3 control/backend       |
| - context lifecycle         |
| - projection persistence    |
| - overlay persistence       |
+--------------+--------------+
               |
               | context bundle / projection bundle / overlays
               v
+-----------------------------+
| IBM i Virtual DB Sidecar    |
|-----------------------------|
| VirtualCatalogMetadataService
| ProjectionCompiler
| CalciteRuntimeFactory
| AvaticaServerBootstrap
| IbmiRowAccessProvider
| FieldTransformRuntime
| RelationshipMetadataService
| AccessPathMetadataService
+--------------+--------------+
               |
               +--> Calcite JDBC execution
               +--> Avatica remote JDBC
               +--> future Flight SQL endpoint
```

## Sidecar responsibility split

| Component | Responsibility |
|---|---|
| `ProjectionCompiler` | Converts L0 + L1 + overlays to protocol-neutral virtual catalog DTOs. |
| `CalciteRuntimeFactory` | Builds root `SchemaPlus`, registers schemas, tables, and functions. |
| `JetCalciteSchemaFactory` | Creates `Schema` instances for `RAW_*`, `L1_*`, `L2_*` namespaces. |
| `JetTable` | Implements Calcite table access and `RelDataType`. |
| `JetStatisticProvider` | Converts keys, references, LF/IX keys to Calcite `Statistic`. |
| `VirtualCatalogMetadataService` | Emits metadata rows for Avatica and future AFSQL. |
| `JetAvaticaMeta` | Delegates SQL execution to Calcite JDBC but overrides metadata methods. |
| `IbmiRowAccessProvider` | Fetches IBM i records, applies low-level conversion, and supplies rows/batches. |
| `FieldTransformRuntime` | Applies semantic L1 transforms and derived fields. |

## Runtime data flow

1. Load one virtual database context.
2. Read L0 metadata snapshot.
3. Read L1/L2 projection definitions.
4. Read relationship overlays and access path overlays.
5. Compile `VirtualCatalog`.
6. Register Calcite schemas/tables/functions.
7. Start/refresh Avatica server endpoint.
8. JDBC client connects.
9. SQL execution resolves through Calcite.
10. Metadata calls resolve through `VirtualCatalogMetadataService`.

## Recommended packaging boundaries

```text
virtualdb-core
  - DTOs: catalog/schema/table/column/key/index/reference
  - compiler interfaces
  - transform model
  - metadata service interfaces

virtualdb-calcite
  - SchemaFactory
  - Schema
  - Table
  - Statistic provider
  - function/operator registration

virtualdb-avatica
  - Avatica server bootstrap
  - custom/decorated Meta
  - JDBC metadata row builders

virtualdb-ibmi
  - native metadata readers
  - row access provider
  - CCSID/type conversion helpers

virtualdb-afsql-future
  - no server yet
  - mapping notes / adapter interface tests only
```

## Interface-first seam

```java
public interface VirtualCatalogMetadataService {
  List<VirtualCatalogMetadata> catalogs();
  List<VirtualSchemaMetadata> schemas(CatalogPattern catalog);
  List<VirtualTableMetadata> tables(TablePattern pattern);
  List<VirtualColumnMetadata> columns(ColumnPattern pattern);
  List<VirtualKeyMetadata> primaryKeys(TableRef table);
  List<VirtualReferenceMetadata> importedKeys(TableRef table);
  List<VirtualReferenceMetadata> exportedKeys(TableRef table);
  List<VirtualReferenceMetadata> crossReference(TableRef parent, TableRef foreign);
  List<VirtualIndexMetadata> indexes(TableRef table, boolean uniqueOnly);
}
```

This interface is consumed by Avatica now and AFSQL later.
