# 05 — Import Flow Algorithm

## Input

```json
{
  "targetSqlName": { "schema": "LIB", "name": "FILE" },
  "includeRelatedAccessPaths": true,
  "includeRelatedDerivedRelations": false
}
```

## Classifier output

The target is classified into one of:

- `BASE_RELATION`
- `DERIVED_RELATION`
- `ACCESS_PATH_PROVIDER`
- `NON_IMPORTABLE`

## Algorithm

1. Resolve the target through QSYS2/JDBC.
2. Classify the target.
3. Execute the branch for the classifier result.
4. Use a visited set keyed by stable SQL/system identity.
5. Emit semantic objects and diagnostics.

## BASE_RELATION branch

1. Create or update `L0Relation(kind = BASE)`.
2. Import SQL-visible columns.
3. Import formal constraints.
4. Import SQL indexes as `L0AccessPath`.
5. Import related keyed access structures as `L0AccessPath` candidates when QSYS2 exposes enough ordered-key evidence.
6. Do not create an entity for IX.
7. Do not change the query target to an LF/view-like relation.

## DERIVED_RELATION branch

1. Create or update `L0Relation(kind = DERIVED)`.
2. Import SQL-visible columns.
3. Import dependency edges.
4. Import missing base relations through the same algorithm with recursion guard.
5. Collect access paths from base relations.
6. Do not treat the derived relation as an access path for one base relation.

## ACCESS_PATH_PROVIDER branch

1. Resolve the base relation.
2. Import or update the base relation.
3. Attach the ordered key tuple as `L0AccessPath`.
4. Do not create `L0Relation` for the provider.

## NON_IMPORTABLE branch

1. Create `L0Diagnostic`.
2. Do not create L0 semantic objects.

## Special cases

### SQL table

Classify as `BASE_RELATION`. Import DB2-native SQL types and constraints.

### DDS PF visible through SQL

Classify as `BASE_RELATION`. Import through SQL-visible metadata.

### SQL index / IX

Classify as `ACCESS_PATH_PROVIDER`. Attach key tuple to base relation.

### SQL view

Classify as `DERIVED_RELATION`. Import dependency edges.

### DDS non-join LF visible through SQL

Classify as `DERIVED_RELATION` when explicitly imported. Import its base relation and relation dependency. Harvest key tuple as an access-path candidate only when QSYS2 exposes enough evidence.

### DDS join LF visible through SQL

Classify as `DERIVED_RELATION`. Import base relations. Do not treat it as an access path.

### Related LF discovered while importing base relation

Do not create relation by default. Harvest access-path candidate only when classification is sufficient. Emit diagnostic when uncertain.
