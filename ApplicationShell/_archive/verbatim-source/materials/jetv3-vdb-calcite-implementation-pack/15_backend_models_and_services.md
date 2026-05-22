# Backend Models and Services

## Entity model

```text
User
UserConnectionProfile
L0Catalog
L0CatalogVersion
VirtualDb
VirtualDbVersion
FunctionPack
FunctionPackVersion
RunningVirtualDb
AvaticaSessionBinding
ValidationReport
```

## Services

### UserConnectionProfileService

Owns connection CRUD, diagnostics, secret references, UUID resolution.

### L0CatalogService

Owns L0 import, clone, versioning, validation, publish, admin drop.

### VirtualDbAuthoringService

Owns VDB creation, draft edits, L0 version pins, function-pack pins, DDL artifact storage.

### FunctionPackService

Owns admin-only Java source editing, compile, manifest extraction, publish.

### CalciteRuntimeManager

Owns runtime build, DDL replay, source binding, function-pack classloaders, health checks, runtime swap.

### AvaticaRoutingService

Owns VDB path routing, authentication, source binding resolution, session pinning.

### ValidationService

Owns draft validation, L0 compatibility validation, function validation, dependency graph validation, query plan validation.

### DraftExecutionService

Owns preview runtime creation, draft query execution, result capture, plan capture, diagnostic capture.

## Service dependency rule

Authoring services persist definitions. Runtime manager builds disposable runtime objects from persisted definitions. Avatica never edits persisted definitions.
