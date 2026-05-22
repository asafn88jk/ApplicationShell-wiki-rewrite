# 07 — Access Paths, Key Tuples, and Calcite Notes

## Access path definition

An access path is an ordered key tuple attached to a base relation.

```text
(COUNTRY, CITY, CUSTOMER_ID)
```

It is not the same as three independent keyed fields.

## Prefix rules

For access path `(A, B, C)`:

- predicates on `(A)` match a prefix
- predicates on `(A, B)` match a prefix
- predicates on `(A, B, C)` match the full tuple
- predicates on `(B)` do not match a prefix
- predicates on `(B, C)` do not match a prefix
- predicates on `(A, C)` skip `B` and do not equal an `(A, C)` access path

## Practical failure example

Access path:

```text
(COUNTRY, CITY, CUSTOMER_ID)
```

Query:

```sql
WHERE CITY = ? AND CUSTOMER_ID = ?
```

Wrong model:

```json
{
  "CITY": { "keyed": true },
  "CUSTOMER_ID": { "keyed": true }
}
```

This claims the query has keyed access. The query skipped the leading key `COUNTRY`, so it is not a clean prefix lookup.

Correct model:

```json
{
  "keyTuple": ["COUNTRY", "CITY", "CUSTOMER_ID"],
  "usablePrefixes": [
    ["COUNTRY"],
    ["COUNTRY", "CITY"],
    ["COUNTRY", "CITY", "CUSTOMER_ID"]
  ]
}
```

## Uniqueness

Uniqueness is tuple-level.

`UNIQUE(A, B)` means the pair is unique. It does not mean `A` is unique, and it does not mean `B` is unique.

## Calcite mapping

`L0AccessPath` does not become a Calcite table by default. It feeds:

- UI explanation
- query advisor warnings
- future custom planner metadata
- future cost hints
- import validation

Calcite-generated SQL targets the intended SQL-visible relation. The Db2 for i optimizer remains responsible for selecting real access paths. Calcite adapter concepts are documented by Apache Calcite adapter documentation: https://calcite.apache.org/docs/adapter.html.
