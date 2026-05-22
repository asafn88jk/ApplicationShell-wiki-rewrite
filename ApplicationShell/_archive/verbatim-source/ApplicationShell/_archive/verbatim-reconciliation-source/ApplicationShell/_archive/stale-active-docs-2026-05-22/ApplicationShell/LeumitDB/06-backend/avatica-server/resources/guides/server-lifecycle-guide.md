---
id: resource-leumitdb-avatica-server-lifecycle-guide
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: implementation-guide
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourceResources:
- ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/avatica-runtime-design.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md
targetImplFiles:
- ApplicationShell/backend/src/main/java/com/leumitdb/avatica/**
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/avatica/**
implementationDeps: []
testingDeps: []
---
# Avatica Server Lifecycle Guide

## Purpose

Guide implementation of [[ApplicationShell/LeumitDB/06-backend/avatica-server/spec]] from local curated resources.

## Inputs

- [[ApplicationShell/LeumitDB/06-backend/resources/source-packs/calcite-avatica-pack/avatica-runtime-design]]

## Combined rule/model

```text
Spring Boot process
  -> embedded Avatica endpoint
  -> published virtual database path
  -> connectionProfileName selects per-user IBM i profile
  -> Avatica login uses LeumitDB username/password
```

## Implementation notes

- Do not reintroduce on-demand sidecar timeout lifecycle.
- Server lifecycle belongs to the LeumitDB backend process.
- Avatica exposes published virtual databases only.

## Testing notes

- Verify URL/profile selection and auth failure paths.
- Verify unpublished drafts are not visible through Avatica.

## Use in specs

- [[ApplicationShell/LeumitDB/06-backend/avatica-server/spec]]

## Open gaps

- Fill exact code and fixture data during the implementation packet pass.

## Lane E cold packet additions

- Use `org.apache.calcite.avatica.remote.Driver` on the client side.
- Use `HttpServer.Builder`, `HandlerFactory`, `LocalService`, and a LeumitDB-authenticating handler wrapper on the backend side.
- `avatica_user` and `avatica_password` authenticate the LeumitDB user; prefer JDBC properties/tool fields over all-in-one URLs, and resolve IBM i credentials only from the selected profile after authentication.
- See [[ApplicationShell/LeumitDB/06-backend/avatica-server/resources/fixtures/jdbc-url-login-examples]] for URL/property examples.
