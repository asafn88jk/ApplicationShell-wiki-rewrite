---
id: resource-leumitdb-l0-import-fixture-pack
status: draft
kind: resource
owner: LeumitDB
resourceLevel: leaf
resourceType: fixture-pack
curationMode: synthesis
resourceScope: spec-local
sourceKind: vault-material
sourcePath: materials/jetv3-qsys2-sql-visible-l0-import-pack/tests/import-classification-test-cases.md
relatedSpecs:
- ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md
targetImplFiles: []
targetTestFiles:
- ApplicationShell/backend/src/test/java/com/leumitdb/catalog/l0/L0MetadataImportFixtureTest.java
- ApplicationShell/backend/src/test/resources/ibmi-metadata/l0-fixture-expected-results.json
implementationDeps: []
testingDeps:
- reachable IBM i test server/profile for no-mock execution
---

# L0 Import Fixture Pack

## Fixture classification

This is a runtime fixture pack for no-mock IBM i metadata import. It requires a real IBM i test server/profile and an explicitly approved fixture library such as `LDBFIX`. It is not a contract example and must not be replaced by mocked catalog rows. Readiness and skip policy are tracked in [[ApplicationShell/plans/verification/no-mock-fixture-readiness-2026-05-19]].

## Purpose

Define fixture objects and expected outcomes for PF, LF, JLF, IX/access-path provider, SQL table, and SQL view imports.

The fixture schema/library is `LDBFIX`. Tests should parameterize the library name, but expected rows use `LDBFIX` for deterministic snapshots.

## What to keep

- Fixture object types cover PF, LF, JLF, IX/access-path provider, SQL table, SQL view, and formal FK.
- Expected results are deterministic and credential-free.
- Setup scripts must be idempotent.

## Fixture object inventory

| Object | Kind | Why it exists |
|---|---|---|
| `LDBFIX.CUSTPF` | DDS physical file | PF/base relation branch, DDS key evidence, base for LF/JLF/IX |
| `LDBFIX.ORDPF` | DDS physical file | second base for join LF |
| `LDBFIX.CUSTCITY` | DDS non-join logical file | LF/derived relation branch over one base; ordered key tuple candidate |
| `LDBFIX.ORDCUSTJ` | DDS join logical file | JLF/derived relation branch with multiple bases |
| `LDBFIX.CUSTIX1` | SQL-created IX/access-path provider over DDS PF | direct access-path provider branch |
| `LDBFIX.SQL_CUSTOMER` | SQL table | SQL-native table branch, LOB/DECFLOAT/BOOLEAN types, formal PK |
| `LDBFIX.SQL_ORDER` | SQL table | formal FK to `SQL_CUSTOMER` |
| `LDBFIX.SQL_CUSTOMER_STATUS_IX` | SQL index | SQL table access path and prefix checks |
| `LDBFIX.ACTIVE_CUSTOMER_VIEW` | SQL view | SQL view/derived branch with dependency |

## Setup prerequisites

- A test IBM i user with permission to create and drop objects in `LDBFIX`.
- JT400 profile configured through the LeumitDB connection profile flow.
- `LDBFIX` is not used for production data.
- Fixture setup scripts must be idempotent: drop objects if they exist, then recreate them.

## SQL setup packet

Use this packet for SQL-native objects and SQL-created indexes. Adjust `create schema` to local IBM i policy if the schema/library already exists.

```sql
create schema LDBFIX;

create table LDBFIX.SQL_CUSTOMER (
    CUSTOMER_ID integer not null,
    CUSTOMER_NAME varchar(80) not null,
    STATUS char(1) not null,
    NOTES clob(1M),
    CREDIT_SCORE decfloat(16),
    ACTIVE boolean,
    constraint PK_SQL_CUSTOMER primary key (CUSTOMER_ID)
);

create table LDBFIX.SQL_ORDER (
    ORDER_ID integer not null,
    CUSTOMER_ID integer not null,
    ORDER_TOTAL decimal(11, 2) not null,
    constraint PK_SQL_ORDER primary key (ORDER_ID),
    constraint FK_SQL_ORDER_CUSTOMER foreign key (CUSTOMER_ID)
        references LDBFIX.SQL_CUSTOMER (CUSTOMER_ID)
);

create index LDBFIX.SQL_CUSTOMER_STATUS_IX
    on LDBFIX.SQL_CUSTOMER (STATUS asc, CUSTOMER_ID asc);

create view LDBFIX.ACTIVE_CUSTOMER_VIEW as
    select CUSTOMER_ID, CUSTOMER_NAME, STATUS
    from LDBFIX.SQL_CUSTOMER
    where ACTIVE = true;

```

## DDS fixture source packet

Place these source members in a temporary source physical file such as `LDBFIX/QDDSSRC`, then compile with `CRTPF`/`CRTLF`.

### `CUSTPF` physical file

```text
     A          R CUSTREC
     A            CUSTNO         9S 0       COLHDG('CUSTOMER' 'NUMBER')
     A            CUSTNAME      40A         COLHDG('CUSTOMER' 'NAME')
     A            CITY          30A         COLHDG('CITY')
     A            STATUS         1A         COLHDG('STATUS')
     A          K CUSTNO
```

Compile:

```text
CRTPF FILE(LDBFIX/CUSTPF) SRCFILE(LDBFIX/QDDSSRC) SRCMBR(CUSTPF)
```

### `ORDPF` physical file

```text
     A          R ORDREC
     A            ORDNO          9S 0       COLHDG('ORDER' 'NUMBER')
     A            CUSTNO         9S 0       COLHDG('CUSTOMER' 'NUMBER')
     A            ORDTOTAL      11S 2       COLHDG('ORDER' 'TOTAL')
     A          K ORDNO
```

Compile:

```text
CRTPF FILE(LDBFIX/ORDPF) SRCFILE(LDBFIX/QDDSSRC) SRCMBR(ORDPF)
```

### `CUSTCITY` non-join LF

```text
     A          R CUSTREC                    PFILE(CUSTPF)
     A            CUSTNO
     A            CUSTNAME
     A            CITY
     A            STATUS
     A          K CITY
     A          K CUSTNO
```

Compile:

```text
CRTLF FILE(LDBFIX/CUSTCITY) SRCFILE(LDBFIX/QDDSSRC) SRCMBR(CUSTCITY)
```


### `ORDCUSTJ` join LF

```text
     A          R ORDJCUST                   JFILE(ORDPF CUSTPF)
     A          J                           JOIN(ORDPF CUSTPF)
     A                                      JFLD(CUSTNO CUSTNO)
     A            ORDNO                     JREF(ORDPF)
     A            CUSTNO                    JREF(ORDPF)
     A            ORDTOTAL                  JREF(ORDPF)
     A            CUSTNAME                  JREF(CUSTPF)
     A            CITY                      JREF(CUSTPF)
     A          K CUSTNO
     A          K ORDNO
```

Compile:

```text
CRTLF FILE(LDBFIX/ORDCUSTJ) SRCFILE(LDBFIX/QDDSSRC) SRCMBR(ORDCUSTJ)
```



### `CUSTIX1` IX/access-path provider over `CUSTPF`

Create this SQL index after `CUSTPF` exists:

```sql
create index LDBFIX.CUSTIX1
    on LDBFIX.CUSTPF (CITY asc, CUSTNO asc);
```

## Expected import outcomes

| Input | Expected result |
|---|---|
| `LDBFIX.CUSTPF` | `L0Relation(BASE, sourceKind=DDS_PF)`, columns `CUSTNO,CUSTNAME,CITY,STATUS`, global membership |
| `LDBFIX.CUSTCITY` | `L0Relation(DERIVED, sourceKind=DDS_LF)`, dependency to `CUSTPF`, recursive import of `CUSTPF`, access path candidate `(CITY,CUSTNO)` attached to `CUSTPF` only if key evidence is complete |
| `LDBFIX.ORDCUSTJ` | `L0Relation(DERIVED, sourceKind=DDS_JLF)`, dependencies to `ORDPF` and `CUSTPF`, no access path attached to one base |
| `LDBFIX.CUSTIX1` | input pointer to base `CUSTPF` plus `L0AccessPath(provider=CUSTIX1, tuple=(CITY,CUSTNO))`; no `L0Relation` for `CUSTIX1` |
| `LDBFIX.SQL_CUSTOMER` | `L0Relation(BASE, sourceKind=SQL_TABLE)`, PK constraint, `CLOB`, `DECFLOAT`, `BOOLEAN` type caveat coverage, access path `SQL_CUSTOMER_STATUS_IX` |
| `LDBFIX.SQL_ORDER` | `L0Relation(BASE, sourceKind=SQL_TABLE)`, PK + FK to `SQL_CUSTOMER` from formal catalog constraints |
| `LDBFIX.ACTIVE_CUSTOMER_VIEW` | `L0Relation(DERIVED, sourceKind=SQL_VIEW)`, dependency to `SQL_CUSTOMER`, no synthetic FK on the view |

## Fixture-backed assertions

- Importing `CUSTPF` into two named sets creates one `l0_relation` and two named set membership references.
- Direct `CUSTIX1` import creates no relation row for `CUSTIX1`.
- Tuple `(CITY,CUSTNO)` has usable prefixes `(CITY)` and `(CITY,CUSTNO)` only.
- `UNIQUE(A,B)` fixtures, when added later, must assert tuple-level uniqueness only.
- `SQL_ORDER` FK exists only because `SYSCST`/`SYSKEYCST`/`SYSREFCST` expose it.
- `ACTIVE_CUSTOMER_VIEW` dependencies do not copy base table constraints to the view.

## Machine-readable expected results

See [[ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-fixture-expected-results.json|l0-fixture-expected-results.json]].
