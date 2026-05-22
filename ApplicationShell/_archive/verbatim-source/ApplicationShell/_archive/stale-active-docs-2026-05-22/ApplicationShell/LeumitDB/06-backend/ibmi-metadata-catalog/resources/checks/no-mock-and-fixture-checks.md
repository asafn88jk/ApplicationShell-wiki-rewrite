---
id: resource-leumitdb-ibmi-metadata-no-mock-fixture-checks
status: draft
kind: resource
owner: LeumitDB
resourceLevel: compilation
resourceType: verification-plan
curationMode: synthesis
resourceScope: spec-local
sourceKind: generated
sourceResources:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack.md
relatedSpecs:
targetImplFiles: []
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/catalog/l0/**
- ApplicationShell/backend/src/test/resources/ibmi-metadata/**
implementationDeps: []
testingDeps:
- reachable IBM i test server/profile for no-mock checks
- fixture library LDBFIX loaded
---

# No-Mock And Fixture-Backed Checks

## Purpose

Define the verification gates for L0 metadata import/refresh. These checks prevent declaring the metadata catalog complete based on conceptual tests only.

## Inputs

- [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack]]

## Test tiers

| Tier | Dependency | What it proves |
|---|---|---|
| Fixture-backed unit/integration | `l0-fixture-expected-results.json`, in-memory repository, row fixtures | Branch behavior, persistence invariants, tuple rules without a live IBM i |
| No-mock IBM i integration | real JT400 connection to fixture library | QSYS2/JDBC queries work on the target IBM i release |
| E2E command/API | running backend, logged-in user, active profile, fixture library | User-visible import/refresh path, active-connection boundary, operation logs |

## Fixture-backed checks

### `L0RelationClassifierFixtureTest`

Inputs from expected JSON:

- `LDBFIX.CUSTPF` -> `BASE_RELATION`, `sourceKind = DDS_PF`
- `LDBFIX.CUSTCITY` -> `DERIVED_RELATION`, one dependency
- `LDBFIX.ORDCUSTJ` -> `DERIVED_RELATION`, two dependencies
- `LDBFIX.CUSTIX1` -> `ACCESS_PATH_PROVIDER` or deterministic `DDS_IX_UNSUPPORTED` if fixture mode lacks key rows
- `LDBFIX.SQL_CUSTOMER` -> `BASE_RELATION`, `sourceKind = SQL_TABLE`
- `LDBFIX.ACTIVE_CUSTOMER_VIEW` -> `DERIVED_RELATION`, `sourceKind = SQL_VIEW`

Acceptance: every branch result matches expected JSON and all diagnostics are from the approved code list.

### `L0MetadataImportServiceFixtureTest`

Assertions:

- Importing `CUSTPF` writes one `l0_relation(BASE)` and expected columns.
- Importing `CUSTCITY` writes derived relation, dependency to `CUSTPF`, and recursively imports `CUSTPF` once.
- Importing `ORDCUSTJ` writes dependencies to `ORDPF` and `CUSTPF` and does not attach its key tuple to one base.
- Importing `CUSTIX1` creates/updates an access path on `CUSTPF` and creates no `l0_relation` for `CUSTIX1`.
- Importing `SQL_ORDER` stores FK only when formal constraint fixture rows are present.
- Importing `ACTIVE_CUSTOMER_VIEW` stores dependencies but no synthetic constraints on the view.

### `MetadataSetRepositoryFixtureTest`

Assertions:

- Same input `LDBFIX.CUSTPF` imported into two named sets creates one relation row.
- Named set deletion removes input/member/namespace rows only.
- Global set membership remains after named set deletion.
- Input SQL names persist as `metadata_set_input_sql_name`, not as relation rows.
- Virtual namespace assignment changes only `metadata_set_member_reference.namespace_id`.

### `AccessPathTupleRulesTest`

Assertions:

- Tuple `(CITY,CUSTNO)` has prefixes `(CITY)` and `(CITY,CUSTNO)` only.
- Predicate `(CUSTNO)` is not a prefix match.
- `UNIQUE(A,B)` sets `uniqueTuple = true` but does not mark column `A` or `B` unique.
- Expression key parts remain in order but are not usable for simple column predicates unless an unambiguous column name exists.

## No-mock IBM i integration prerequisites

A no-mock check may run only when all of these are true:

1. Backend has a LeumitDB test user.
2. Test user owns an IBM i connection profile with host/default schema/TLS/user/password configured through normal profile storage.
3. The profile can connect through JT400 using the current port rule (`8471` non-TLS, `9471` TLS).
4. `LDBFIX` fixture objects are created on that IBM i system.
5. Test runner has a way to opt in, for example `-Dleumitdb.ibmi.e2e=true` and environment variables for test user/profile names.
6. No test writes outside `LDBFIX` and the local LeumitDB test repository.

If any prerequisite is missing, no-mock tests must skip with a clear reason; they must not be reported as passing coverage for no-mock behavior.

## No-mock IBM i integration checks

### `Qsys2MetadataClientNoMockIT`

- Resolve `LDBFIX.CUSTPF` through `SYSFILES` and cross-check columns through `SYSCOLUMNS`.
- Resolve `LDBFIX.SQL_CUSTOMER` through `SYSTABLES` and `SYSCOLUMNS`; verify CLOB/DECFLOAT/BOOLEAN evidence.
- Resolve `LDBFIX.SQL_CUSTOMER_STATUS_IX` through `SYSINDEXES` and `SYSKEYS`; verify ordered tuple.
- Resolve formal FK for `LDBFIX.SQL_ORDER` through `SYSCST`, `SYSKEYCST`, and `SYSREFCST`.
- Resolve `LDBFIX.ACTIVE_CUSTOMER_VIEW` dependencies through `SYSVIEWDEP` when available; otherwise assert `VIEW_DEPENDENCY_UNAVAILABLE` diagnostic.

### `MetadataImportNoMockIT`

- With active profile set, import all fixture inputs into named set `FixtureImport`.
- Assert same persisted results as fixture JSON.
- Refresh the set and assert stable ids remain unchanged.
- Directly import `LDBFIX.CUSTIX1` and assert base relation/access path pointer.

## E2E command/API checks

### Active connection boundary

1. Login as test user.
2. Ensure no active runtime connection.
3. Call metadata import for `LDBFIX.CUSTPF`.
4. Expect typed error `MISSING_ACTIVE_RUNTIME_CONNECTION` and operation log entry.
5. Connect active profile through connection profile command.
6. Retry import.
7. Expect successful import result.

### No password leakage

Scan API responses, operation events, and diagnostics for forbidden strings:

```text
password
ibmiPasswordEncrypted
Authorization
Basic
jdbc:as400://.*;password
```

Acceptance: no plaintext IBM i password, encrypted IBM i password value, LeumitDB password hash, or authorization header appears.

### Named sets and virtual namespace E2E

1. Create named sets `Claims` and `Ops`.
2. Add input `LDBFIX.CUSTPF` to both.
3. Import both sets.
4. Assign `CUSTPF` in `Claims` to namespace `claims`.
5. Assert API returns one global relation id, two named set references, and one `Area(claims)` projection for the namespaced set.

## Required commands after backend scaffolding exists

```bash
cd ApplicationShell/backend
mvn test -Dtest='*FixtureTest'
mvn test -Dleumitdb.ibmi.e2e=true -Dtest='*NoMockIT'
mvn test -Dtest='*MetadataCatalogE2E*'
```

Do not mark no-mock complete unless the `*NoMockIT` command ran against a reachable IBM i fixture library and reported real pass output.
