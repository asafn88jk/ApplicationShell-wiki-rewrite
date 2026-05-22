---
id: resource-leumitdb-avatica-runtime-design
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: material-adaptation
curationMode: adapted-summary
resourceScope: shared
sourceKind: vault-material
sourcePath: materials/calcite-avatica-afsql-implementation-pack/10_avatica_sidecar_design.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md
- ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md
targetImplFiles: []
targetTestFiles: []
implementationDeps: []
testingDeps: []
---

# Avatica Runtime Design

## Purpose

Curate previous Avatica server ideas for the LeumitDB backend runtime.

## What to keep

- Avatica exposes Calcite-backed JDBC to external clients.
- Execution and JDBC metadata are separate paths.
- Custom metadata must answer tables, columns, primary keys, FKs, cross references, and index information.
- Client connects with Avatica user credentials and chooses a named connection profile in the JDBC URL.

## What to drop

- On-demand timeout sidecar lifecycle.
- Separate standalone JAR lifecycle as the LeumitDB runtime model.
- Assuming the Avatica server owns IBM i profile credentials globally.

## Adapted spec shape

```text
JDBC client
  jdbc:avatica:remote:url=http://host:port/avatica;serialization=protobuf;connectionProfileName=NAME
  user/password = LeumitDB Avatica login
LeumitDB backend
  resolves per-user connection profile
  opens JT400 JDBC to IBM i with stored IBM i username/password
  serves Calcite schema through Avatica
```

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md|ibmi-metadata-catalog]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md|calcite-schema-generation]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md|calcite-runtime]]

## Open gaps

- Exact code will be written in the implementation pass against the pinned package versions.
