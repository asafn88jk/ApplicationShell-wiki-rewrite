# Avatica Sidecar Design

## Position

Expose JETv3's virtual Calcite database through Avatica remote JDBC. Use Calcite JDBC internally for SQL execution and a custom/decorated Avatica `Meta` for metadata correctness.

## Basic deployment

```text
DBeaver / JDBC client
    |
    | jdbc:avatica:remote:url=http://sidecar:8765;serialization=protobuf
    v
Avatica HTTP server
    |
    v
JetAvaticaMeta
    |-- execution --> Calcite JDBC connection / Calcite root schema
    |-- metadata  --> VirtualCatalogMetadataService
```

## Why custom metadata

Calcite planner metadata and JDBC `DatabaseMetaData` are separate surfaces.

- `Table.getStatistic()` helps Calcite optimize.
- Avatica `Meta` methods answer client metadata calls.
- DBeaver cares about `getTables`, `getColumns`, `getPrimaryKeys`, `getImportedKeys`, `getExportedKeys`, `getIndexInfo`.
- Therefore relationship/access-path overlays must be exposed through Avatica `Meta` methods.

## Required `Meta` methods

| Method | Required behavior |
|---|---|
| `getCatalogs` | list virtual contexts exposed by this sidecar |
| `getSchemas` | list `RAW_*`, `L1_*`, `L2_*`, system schemas |
| `getTables` | list raw PF tables, L1 projections, L2 projections, optional system views |
| `getColumns` | list SQL-visible columns with type, nullability, remarks, ordinal |
| `getPrimaryKeys` | emit overlay primary keys |
| `getImportedKeys` | emit overlay FKs where requested table is child |
| `getExportedKeys` | emit overlay FKs where requested table is parent |
| `getCrossReference` | emit overlay FKs matching parent + child |
| `getIndexInfo` | emit LF/IX/access path metadata |
| `getTableTypes` | include `TABLE`, `VIEW`, maybe `SYSTEM TABLE` |
| `getFunctions` | only if custom functions are client-visible |
| `getFunctionColumns` | only if custom functions are client-visible |

## Custom Meta skeleton

Avatica method signatures can vary across versions. Treat this as the integration shape and verify against the selected Avatica artifact.

```java
public final class JetAvaticaMeta extends JdbcMeta {
  private final VirtualCatalogMetadataService metadata;

  public JetAvaticaMeta(
      String calciteJdbcUrl,
      Properties calciteProperties,
      VirtualCatalogMetadataService metadata) throws SQLException {
    super(calciteJdbcUrl, calciteProperties);
    this.metadata = metadata;
  }

  @Override
  public MetaResultSet getCatalogs(ConnectionHandle ch) {
    return JetMetaResultSets.catalogs(ch, metadata.catalogs());
  }

  @Override
  public MetaResultSet getSchemas(
      ConnectionHandle ch,
      String catalog,
      Pat schemaPattern) {
    return JetMetaResultSets.schemas(
        ch, metadata.schemas(CatalogPattern.of(catalog), PatternAdapter.of(schemaPattern)));
  }

  @Override
  public MetaResultSet getTables(
      ConnectionHandle ch,
      String catalog,
      Pat schemaPattern,
      Pat tableNamePattern,
      List<String> typeList) {
    return JetMetaResultSets.tables(ch, metadata.tables(
        TablePattern.of(catalog, schemaPattern, tableNamePattern, typeList)));
  }

  @Override
  public MetaResultSet getColumns(
      ConnectionHandle ch,
      String catalog,
      Pat schemaPattern,
      Pat tableNamePattern,
      Pat columnNamePattern) {
    return JetMetaResultSets.columns(ch, metadata.columns(
        ColumnPattern.of(catalog, schemaPattern, tableNamePattern, columnNamePattern)));
  }

  @Override
  public MetaResultSet getPrimaryKeys(
      ConnectionHandle ch,
      String catalog,
      String schema,
      String table) {
    return JetMetaResultSets.primaryKeys(ch, metadata.primaryKeys(TableRef.of(catalog, schema, table)));
  }

  @Override
  public MetaResultSet getImportedKeys(
      ConnectionHandle ch,
      String catalog,
      String schema,
      String table) {
    return JetMetaResultSets.importedKeys(ch, metadata.importedKeys(TableRef.of(catalog, schema, table)));
  }

  @Override
  public MetaResultSet getExportedKeys(
      ConnectionHandle ch,
      String catalog,
      String schema,
      String table) {
    return JetMetaResultSets.exportedKeys(ch, metadata.exportedKeys(TableRef.of(catalog, schema, table)));
  }

  @Override
  public MetaResultSet getIndexInfo(
      ConnectionHandle ch,
      String catalog,
      String schema,
      String table,
      boolean unique,
      boolean approximate) {
    return JetMetaResultSets.indexInfo(
        ch, metadata.indexes(TableRef.of(catalog, schema, table), unique));
  }
}
```

## Metadata result builder requirements

- Use JDBC standard column names and types.
- Preserve JDBC ordinal semantics.
- Pattern matching must implement SQL metadata wildcards (`%`, `_`) and null behavior.
- Output deterministic ordering:
  1. catalog
  2. schema
  3. table
  4. ordinal/key sequence
  5. name
- Metadata rows should be generated from `VirtualCatalogMetadataService`, not Calcite introspection.

## Avatica server bootstrap sketch

```java
public final class JetAvaticaServer {
  private HttpServer server;

  public URI start(JetVirtualDbConfig cfg, VirtualCatalogMetadataService metadata) throws Exception {
    Properties props = new Properties();
    props.setProperty("lex", "JAVA");
    props.setProperty("caseSensitive", "false");

    JetAvaticaMeta meta = new JetAvaticaMeta(cfg.calciteJdbcUrl(), props, metadata);
    Service service = new LocalService(meta);

    this.server = new HttpServer.Builder()
        .withPort(cfg.port())
        .withHandler(service, Driver.Serialization.PROTOBUF)
        .build();

    server.start();
    return URI.create("http://localhost:" + server.getPort());
  }

  public void stop() {
    if (server != null) server.stop();
  }
}
```

## DBeaver / JDBC client checklist

| Check | Expected result |
|---|---|
| connect with Avatica remote URL | connection succeeds |
| list catalogs | one virtual catalog/context shown |
| list schemas | `RAW_*`, `L1_*`, `L2_*` shown |
| list tables | raw PFs and projections shown |
| inspect columns | names/types/nullability/remarks correct |
| inspect PK | overlay PK visible |
| inspect FK | relationship visible in client graph |
| inspect indexes | LF/IX metadata visible |
| run `SELECT * ... FETCH FIRST 10 ROWS ONLY` | rows returned |
| run filtered projection query | pushdown logs show filters/projects where supported |
| reconnect after metadata refresh | old connections are handled or invalidated deterministically |

## Failure policy

- Metadata generation failure should not corrupt execution state.
- Unknown PK/FK/index metadata returns empty rows, not fabricated rows.
- Unsupported metadata method returns empty valid result shape, not protocol exception.
- Execution failures must include virtual table identity and native source identity in diagnostics.
