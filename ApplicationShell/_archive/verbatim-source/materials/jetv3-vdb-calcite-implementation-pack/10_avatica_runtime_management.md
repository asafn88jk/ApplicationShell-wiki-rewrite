# Avatica Runtime Management

## Running VDB model

```text
RunningVirtualDb
  vdbId
  versionNumber
  runtimeState
  calciteDataSource
  rootSchema
  avaticaPath
  startedAt
  sourceBindingPolicy
  activeSessions
```

## Runtime states

```text
STOPPED
STARTING
RUNNING
DEGRADED
FAILED
STOPPING
```

## Endpoint

Use path-based routing.

```text
https://jetv3.example/avatica/vdb/{vdbId}
```

## JDBC string

```text
jdbc:avatica:remote:
url=https://jetv3.example/avatica/vdb/sales-vdb;
serialization=protobuf;
authentication=BASIC
```

## Source connection selection

Pass source bindings through JDBC properties after user authentication.

```properties
user=asaf
password=<JETv3 token or password>
jetv3.source.SALES_SOURCE=ab3e9c16-0c1d-4d9f-ae63-5cc9f2de1001
```

The Avatica routing service resolves the UUID and verifies ownership.

## Session opening

1. Authenticate JETv3 user.
2. Verify user can use VDB.
3. Resolve active VDB version.
4. Resolve source binding slots.
5. Verify connection UUID ownership.
6. Validate or reuse compatibility cache.
7. Open Avatica session pinned to runtime version and connection UUIDs.

## Apply behavior

1. Build candidate runtime.
2. Run smoke tests.
3. Swap active runtime pointer.
4. New sessions bind to new active version.
5. Existing sessions remain on old version until close/timeout.
6. Retire old runtime after session drain.

## Runtime health checks

```sql
SELECT 1
```

```sql
SELECT *
FROM INFORMATION_SCHEMA.SCHEMATA
```

```sql
SELECT *
FROM L1_SALES.ORDER_HEADER
FETCH FIRST 1 ROW ONLY
```
