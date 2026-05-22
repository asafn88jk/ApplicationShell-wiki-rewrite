# Import Classification Test Cases

## 1. SQL table with one SQL index `(A, B, C)`

Input: `LIB.T1`

Expected:
- `L0Relation(kind = BASE)`
- columns imported from SQL-visible metadata
- one `L0AccessPath`
- usable prefixes: `(A)`, `(A, B)`, `(A, B, C)`

## 2. DDS PF visible through SQL with related IX

Input: `LIB.CUSTPF`

Expected:
- `L0Relation(kind = BASE)`
- IX imported as `L0AccessPath`
- no relation object for IX

## 3. IX imported directly

Input: `LIB.CUSTIX1`

Expected:
- classifier result `ACCESS_PATH_PROVIDER`
- base relation imported or updated
- ordered tuple attached as `L0AccessPath`
- no `L0Relation` for the index

## 4. SQL view imported directly

Input: `LIB.ACTIVE_CUSTOMER_VIEW`

Expected:
- `L0Relation(kind = DERIVED)`
- columns imported
- dependency edge imported when QSYS2 exposes it
- no access-path creation for the view itself

## 5. DDS non-join LF imported directly

Input: `LIB.CUSTOMER_BY_CITY`

Expected:
- `L0Relation(kind = DERIVED)`
- base relation imported with recursion guard
- dependency edge added
- key tuple harvested as access-path candidate only when enough catalog evidence exists
- no query target substitution

## 6. DDS join LF imported directly

Input: `LIB.ORDER_CUSTOMER_JOIN`

Expected:
- `L0Relation(kind = DERIVED)`
- multiple base relation dependencies
- no access-path attachment to one base relation
- no query target substitution

## 7. Prefix failure

Access path: `(A, B, C)`

Predicate columns: `(B, C)`

Expected:
- not a prefix match
- diagnostic or advisor text: leading column `A` is missing

## 8. Unique tuple is not per-field unique

Access path: `UNIQUE(A, B)`

Expected:
- `unique = true` on access path
- no column-level uniqueness assigned to `A`
- no column-level uniqueness assigned to `B`

## 9. Ambiguous related LF

Input: base relation with related LF lacking enough QSYS2 detail.

Expected:
- no semantic DTO pollution
- diagnostic emitted
- import succeeds

## 10. Recursion guard

Input: derived relation dependency graph revisits an imported relation.

Expected:
- second visit skipped
- diagnostic `IMPORT_RECURSION_GUARD`
- no infinite import loop

## 11. DB2-native table with CLOB

Input: SQL table with `CLOB` column.

Expected:
- `L0Relation(kind = BASE)`
- column `sourceSqlTypeName = CLOB`
- column `largeObject = true`
- Calcite-facing type selected by `CalciteTypeMapper`
- no DDS metadata required

## 12. SQL-native FK relationship

Input: SQL tables with formal FK constraint.

Expected:
- parent and child relations imported as `BASE`
- FK imported as `L0Constraint(kind = FOREIGN_KEY)`
- no inference from names or access paths

## 13. SQL view over constrained tables

Input: SQL view over tables with FKs.

Expected:
- view imported as `DERIVED`
- dependency edges imported
- base-table FKs remain attached to base tables
- no synthetic FK attached to the view
