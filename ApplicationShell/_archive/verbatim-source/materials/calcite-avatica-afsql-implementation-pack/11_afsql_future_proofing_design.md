# Arrow Flight SQL Future-Proofing Design

## Position

Do not implement Arrow Flight SQL now. Build the protocol-neutral metadata/result seam now so an AFSQL server can be added later without rewriting Calcite integration.

## Why AFSQL later

Potential benefits:

- Arrow-native columnar result batches.
- Better fit for analytics clients and high-throughput transport.
- Standard SQL metadata commands parallel to JDBC metadata.
- Potential ADBC/JDBC client ecosystem.
- Cleaner future split between query planning and result transport.

## What to avoid baking into Avatica

| Avoid | Use instead |
|---|---|
| JDBC-only table metadata DTOs | `VirtualTableMetadata` |
| JDBC-only type enums | protocol-neutral `VirtualSqlType` + renderers |
| `Object[]` as only result format | `VirtualResultBatch` |
| Avatica `MetaResultSet` as metadata source | metadata service returns DTOs; Avatica renders them |
| JDBC rule codes in overlays | neutral enum; Avatica renderer maps to JDBC constants |
| catalog/schema/table string concatenation | `TableRef` DTO |

## Internal seam

```java
public interface VirtualQueryService {
  VirtualPreparedQuery prepare(String sql, QueryContext context);
  Stream<VirtualResultBatch> execute(VirtualPreparedQuery query, QueryParameters parameters);
}

public record VirtualResultBatch(
    VirtualRowSchema schema,
    int rowCount,
    List<VirtualColumnVector> columns
) {}

public record VirtualColumnVector(
    String columnName,
    VirtualSqlType type,
    Object values
) {}
```

For Avatica, adapt `VirtualResultBatch` to rows. For AFSQL, adapt it to Arrow vectors.

## Metadata command mapping

| Current Avatica/JDBC method | Future Flight SQL command |
|---|---|
| `getCatalogs` | `CommandGetCatalogs` |
| `getSchemas` | `CommandGetDbSchemas` |
| `getTables` | `CommandGetTables` |
| `getColumns` | `CommandGetTables` with schema details / column metadata stream |
| `getPrimaryKeys` | `CommandGetPrimaryKeys` |
| `getImportedKeys` | `CommandGetImportedKeys` |
| `getExportedKeys` | `CommandGetExportedKeys` |
| `getCrossReference` | `CommandGetCrossReference` |
| `getSqlInfo` equivalent | `CommandGetSqlInfo` |
| query execution | `CommandStatementQuery` |
| prepared statement | `CommandPreparedStatementQuery` |

## Metadata DTOs must carry enough fields

```java
public record VirtualReferenceMetadata(
    String name,
    TableRef sourceTable,
    List<String> sourceColumns,
    TableRef targetTable,
    List<String> targetColumns,
    ReferenceRule updateRule,
    ReferenceRule deleteRule,
    Deferrability deferrability,
    boolean enforced,
    Visibility visibility
) {}

public record VirtualIndexMetadata(
    String name,
    TableRef table,
    boolean unique,
    IndexKind kind,
    List<VirtualIndexColumn> columns,
    Optional<Long> cardinality,
    Optional<String> filterCondition,
    NativeObjectRef nativeSource,
    Visibility visibility
) {}
```

These fields can render to both JDBC metadata and Flight SQL metadata.

## AFSQL later implementation sketch

```java
public final class JetFlightSqlProducer extends NoOpFlightSqlProducer {
  private final VirtualCatalogMetadataService metadata;
  private final VirtualQueryService queryService;
  private final BufferAllocator allocator;

  @Override
  public void getPrimaryKeys(
      CommandGetPrimaryKeys command,
      CallContext context,
      ServerStreamListener listener) {
    TableRef table = FlightSqlMappings.toTableRef(command);
    List<VirtualKeyMetadata> keys = metadata.primaryKeys(table);
    VectorSchemaRoot root = FlightSqlVectorBuilders.primaryKeys(allocator, keys);
    listener.start(root);
    listener.putNext();
    listener.completed();
  }

  @Override
  public void getStreamStatement(
      TicketStatementQuery ticket,
      CallContext context,
      ServerStreamListener listener) {
    VirtualPreparedQuery query = queryService.resolve(ticket);
    try (Stream<VirtualResultBatch> batches = queryService.execute(query, QueryParameters.empty())) {
      ArrowBatchWriter.write(listener, batches);
    }
  }
}
```

## Minimal now

Add tests for DTO completeness without adding Flight runtime:

- Render primary key DTO to JDBC rows.
- Render same DTO to hypothetical Flight SQL record schema.
- Render FK DTO to JDBC imported/exported/cross-reference rows.
- Render same FK DTO to Flight SQL command output shape.
- Render index DTO to JDBC index rows.
