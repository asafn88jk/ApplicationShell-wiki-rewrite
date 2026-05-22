---
id: resource-leumitdb-l0-access-path-collector
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: implementation-snippet
curationMode: code-snippet
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/jetv3-qsys2-sql-visible-l0-import-pack/code/java/L0AccessPathCollector.java
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# L0AccessPathCollector Java Skeleton

## Purpose

Curate collection of key tuples from indexes, LFs, JLFs, and SQL indexes.

## What to keep

- Collector attaches ordered key tuple data to a base relation.
- Provider kind/name and diagnostics are retained.
- Only sufficient evidence becomes a usable access path.

## What to drop

- Single-field key simplification.
- Promoting access path provider to a selectable relation.

## Adapted spec shape

```java
record AccessPathCandidate(
  String providerName,
  String providerKind,
  List<KeyPart> keyTuple,
  boolean unique
) {}
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
