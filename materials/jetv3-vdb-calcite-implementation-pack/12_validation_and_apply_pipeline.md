# Validation and Apply Pipeline

## Validation pipeline

```text
parse
  -> permission
  -> dependency
  -> L0 signature
  -> function availability
  -> type inference
  -> access-path metadata
  -> temporary runtime build
  -> draft query execution
  -> validation report
```

## Parse validation

- DDL parses.
- Statement order is legal.
- Schema names are legal.
- Object names are unique inside schema.
- Comments attach to existing objects.

## Permission validation

- User can modify VDB draft.
- User can use referenced L0 versions.
- User can use referenced function-pack versions.
- Admin-only function-pack edits are blocked for non-admins.
- Admin-only default L0 edits are blocked for non-admins.

## Dependency validation

- All L0 version pins exist.
- All source binding slots exist.
- All L1/L2/L3 references resolve.
- View dependency graph has no cycles.

## L0 signature validation

- Required libraries resolve against selected connection.
- Required objects exist.
- Fields exist.
- Types match pinned L0 version.
- Nullability matches.
- Record format checks pass when available.
- Required access paths exist.

## Function validation

- Function-pack versions exist.
- Function names resolve.
- Argument types match.
- Return types match dependent view expressions.
- Function-pack jars load in runtime classloader.

## Temporary runtime build

1. Create isolated Calcite runtime.
2. Register function-pack classloaders.
3. Replay DDL in deterministic order.
4. Bind source slots to selected user connection UUIDs.
5. Validate row types and plans.
6. Destroy runtime after validation.

## Apply pipeline

1. Re-run full validation.
2. Build candidate runtime.
3. Run smoke tests.
4. Persist new active VDB version.
5. Atomically swap running runtime pointer.
6. Pin new Avatica sessions to the new runtime.
7. Drain old runtime sessions.

## Apply block conditions

- Invalid DDL.
- Missing L0 dependency.
- Missing function-pack dependency.
- Source binding unresolved.
- L0 compatibility failure.
- View type inference failure.
- Smoke query failure.
