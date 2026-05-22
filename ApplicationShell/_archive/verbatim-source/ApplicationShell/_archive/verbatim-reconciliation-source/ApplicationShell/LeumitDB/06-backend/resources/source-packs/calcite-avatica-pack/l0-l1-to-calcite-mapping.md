---
id: resource-leumitdb-calcite-l0-l1-mapping
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: material-adaptation
curationMode: mapping
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/calcite-avatica-afsql-implementation-pack/06_l0_l1_to_calcite_mapping.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# L0/L1 to Calcite Mapping

## Purpose

Curate how imported metadata becomes Calcite schemas and tables.

## What to keep

- SchemaFactory builds schemas from a virtual database/context operand.
- Schema returns table maps for compiled RAW/L1/L2 namespaces.
- Table row types come from L0/L1 column metadata through RelDataTypeFactory.
- Statistic exposes row count, keys, references, and collations when available.
- ProjectableFilterableTable is the first scan surface for source-backed virtual tables.

## What to drop

- Sidecar-only lifecycle assumptions.
- Assuming L1 exists before L0 global metadata is imported.

## Adapted spec shape

```java
final class LeumitDbSchemaFactory implements SchemaFactory {
  public Schema create(SchemaPlus parent, String name, Map<String, Object> operands) {
    return new LeumitDbSchema(contextId(operands), name);
  }
}
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
