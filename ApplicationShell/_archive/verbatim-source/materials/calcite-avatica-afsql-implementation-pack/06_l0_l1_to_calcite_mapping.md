# L0/L1 to Calcite Mapping

## Compiler inputs

```text
L0MetadataSnapshot
  - native libraries/files/members/record formats/fields
  - native DDS field metadata
  - QSYS2 supplementary catalog facts
  - JT400 conversion hints

L1ProjectionDefinition
  - semantic projection name
  - source object refs
  - field mappings/transforms/unpacks/compositions
  - visibility and source-ref policy

RelationshipOverlay
  - PK/UK/FK relationship intent
  - provenance/confidence/enforcement

AccessPathOverlay
  - PF/LF/IX key, order, uniqueness, select/omit shape
```

## Compiler output

```text
VirtualCatalog
  VirtualSchema[]
    VirtualTable[]
      VirtualColumn[]
      VirtualKey[]
      VirtualReference[]
      VirtualIndex[]
      VirtualFunction[]
```

Calcite runtime consumes the same output.

## Mapping matrix

| Source concept | Virtual DTO | Calcite construct |
|---|---|---|
| virtual context | `VirtualCatalogId` | root schema/catalog connection property |
| L1 area | `VirtualSchemaMetadata` | `Schema` registered under `SchemaPlus` |
| L1 projection | `VirtualTableMetadata` | `Table` |
| visible output field | `VirtualColumnMetadata` | `RelDataTypeField` |
| hidden source ref field | `VirtualColumnMetadata(visible=false)` | optional hidden `RelDataTypeField` only if SQL-visible diagnostics enabled |
| field transform | `FieldExpression` | row materialization expression or `RexNode` later |
| primary/unique key | `VirtualKeyMetadata` | `Statistic.getKeys`, Avatica `getPrimaryKeys` |
| FK | `VirtualReferenceMetadata` | `Statistic.getReferentialConstraints`, Avatica FK metadata |
| LF/IX key order | `VirtualIndexMetadata` | `RelCollation`, Avatica `getIndexInfo` |
| scalar transform function | `VirtualFunctionMetadata` | Calcite function/operator registration |

## Programmatic SchemaFactory sketch

```java
public final class JetSchemaFactory implements SchemaFactory {
  @Override
  public Schema create(SchemaPlus parentSchema, String name, Map<String, Object> operand) {
    String contextId = requireString(operand, "contextId");
    String schemaName = requireString(operand, "schemaName");

    VirtualCatalogMetadataService metadata =
        JetRuntimeServices.get(VirtualCatalogMetadataService.class);

    VirtualSchemaMetadata schema = metadata.loadSchema(contextId, schemaName);
    return new JetSchema(schema, metadata);
  }

  private static String requireString(Map<String, Object> operand, String key) {
    Object value = operand.get(key);
    if (!(value instanceof String s) || s.isBlank()) {
      throw new IllegalArgumentException("Missing operand: " + key);
    }
    return s;
  }
}
```

## Custom Schema sketch

```java
public final class JetSchema extends AbstractSchema {
  private final VirtualSchemaMetadata schema;
  private final VirtualCatalogMetadataService metadata;

  public JetSchema(VirtualSchemaMetadata schema, VirtualCatalogMetadataService metadata) {
    this.schema = schema;
    this.metadata = metadata;
  }

  @Override
  protected Map<String, Table> getTableMap() {
    return metadata.tables(schema.id()).stream()
        .collect(Collectors.toUnmodifiableMap(
            VirtualTableMetadata::sqlName,
            table -> new JetTable(table, metadata)));
  }

  @Override
  protected Multimap<String, Function> getFunctionMultimap() {
    ImmutableMultimap.Builder<String, Function> b = ImmutableMultimap.builder();
    for (VirtualFunctionMetadata fn : metadata.functions(schema.id())) {
      b.put(fn.sqlName(), JetFunctionAdapters.toCalciteFunction(fn));
    }
    return b.build();
  }
}
```

## Custom table sketch

```java
public final class JetTable extends AbstractTable implements ProjectableFilterableTable {
  private final VirtualTableMetadata table;
  private final VirtualCatalogMetadataService metadata;

  public JetTable(VirtualTableMetadata table, VirtualCatalogMetadataService metadata) {
    this.table = table;
    this.metadata = metadata;
  }

  @Override
  public RelDataType getRowType(RelDataTypeFactory typeFactory) {
    RelDataTypeFactory.Builder b = typeFactory.builder();
    for (VirtualColumnMetadata c : table.visibleColumns()) {
      RelDataType sqlType = JetTypeMapper.toRelDataType(typeFactory, c);
      b.add(c.sqlName(), sqlType).nullable(c.nullable());
    }
    return b.build();
  }

  @Override
  public Statistic getStatistic() {
    return JetStatistics.from(table);
  }

  @Override
  public Enumerable<Object[]> scan(
      DataContext root,
      List<RexNode> filters,
      int[] projects) {
    JetQueryRequest request = JetCalcitePushdown.compile(table.id(), filters, projects);
    return JetEnumerables.from(metadata.queryRows(request));
  }
}
```

## Statistic sketch

```java
public final class JetStatistics {
  public static Statistic from(VirtualTableMetadata table) {
    List<ImmutableBitSet> uniqueKeys = table.keys().stream()
        .filter(k -> k.kind() == KeyKind.PRIMARY || k.kind() == KeyKind.UNIQUE)
        .map(k -> ImmutableBitSet.of(table.columnOrdinals(k.columnNames())))
        .toList();

    List<RelCollation> collations = table.indexes().stream()
        .map(idx -> RelCollations.of(idx.columns().stream()
            .map(c -> new RelFieldCollation(
                table.columnOrdinal(c.columnName()),
                c.descending()
                    ? RelFieldCollation.Direction.DESCENDING
                    : RelFieldCollation.Direction.ASCENDING))
            .toList()))
        .toList();

    List<RelReferentialConstraint> refs =
        JetReferentialConstraints.toCalcite(table.references());

    return new Statistic() {
      @Override public Double getRowCount() { return table.rowCountEstimate().orElse(null); }
      @Override public boolean isKey(ImmutableBitSet columns) { return uniqueKeys.contains(columns); }
      @Override public List<ImmutableBitSet> getKeys() { return uniqueKeys; }
      @Override public List<RelReferentialConstraint> getReferentialConstraints() { return refs; }
      @Override public List<RelCollation> getCollations() { return collations; }
      @Override public RelDistribution getDistribution() { return RelDistributions.ANY; }
    };
  }
}
```

## Type mapping skeleton

```java
public final class JetTypeMapper {
  public static RelDataType toRelDataType(RelDataTypeFactory f, VirtualColumnMetadata c) {
    return switch (c.sqlType().kind()) {
      case CHAR -> f.createSqlType(SqlTypeName.CHAR, c.sqlType().precision());
      case VARCHAR -> f.createSqlType(SqlTypeName.VARCHAR, c.sqlType().precision());
      case DECIMAL -> f.createSqlType(SqlTypeName.DECIMAL, c.sqlType().precision(), c.sqlType().scale());
      case INTEGER -> f.createSqlType(SqlTypeName.INTEGER);
      case BIGINT -> f.createSqlType(SqlTypeName.BIGINT);
      case BOOLEAN -> f.createSqlType(SqlTypeName.BOOLEAN);
      case DATE -> f.createSqlType(SqlTypeName.DATE);
      case TIME -> f.createSqlType(SqlTypeName.TIME);
      case TIMESTAMP -> f.createSqlType(SqlTypeName.TIMESTAMP);
      default -> throw new UnsupportedOperationException("Unsupported SQL type: " + c.sqlType());
    };
  }
}
```

## Model file vs programmatic construction

| Option | Verdict |
|---|---|
| static JSON/YAML model | useful for demos and reproducible fixtures only |
| generated JSON model | useful diagnostic artifact; not canonical |
| programmatic `SchemaFactory` | canonical runtime path |
| fully dynamic root schema registration | acceptable inside sidecar bootstrap; still use same `VirtualCatalog` compiler |

Recommended: **hybrid diagnostics**, canonical programmatic runtime.

```json
{
  "version": "1.0",
  "defaultSchema": "L1_CRM",
  "schemas": [{
    "name": "L1_CRM",
    "type": "custom",
    "factory": "com.jet.virtualdb.calcite.JetSchemaFactory",
    "operand": {
      "contextId": "JETCTX_SALES",
      "schemaName": "L1_CRM"
    }
  }]
}
```
