# DSL Authoring and Lezer Strategy

## Recommendation

Use **Lezer-first** for JETv3 DSLs.

Do not start with ad hoc regex tokenizers for durable DSLs. Use Lezer grammar packages so syntax tree, folding, indentation, highlighting, selection, autocomplete, and diagnostics all share one parse foundation.

## First DSL to implement

Implement a minimal **projection mapping DSL** first.

Reason:

- It is directly connected to Calcite/L1/L2 projection authoring.
- It can demonstrate field mapping, transforms, relationship overlays, and provenance.
- It is small enough to test.
- It avoids overloading SQL with non-SQL semantics.

## Minimal grammar concept

```text
projection CustomerView from ASAFN881.CUSTOMERS {
  field id = CUSTOMER_ID
  field displayName = trim(NAME)
  field birthDate = dateParts(BIRTH_YEAR, BIRTH_MONTH, BIRTH_DAY)

  relation orders -> ASAFN881.ORDERS
    on CUSTOMER_ID = ORDERS.CUSTOMER_ID
}
```

## Lezer package responsibilities

A `jet-dsl` language package provides:

- grammar;
- parser build;
- highlight tags;
- indentation;
- fold props;
- syntax-aware selection;
- parse tree helpers;
- completion source over AST + backend context;
- lint mapper from parse/backend validation;
- fixtures.

## Backend validation

The parser validates syntax only. Backend validates:

- referenced source objects;
- field existence;
- transform availability;
- type compatibility;
- provenance/write authority;
- relationship legality;
- SHACL/Jena consistency where applicable.

## JSON/YAML vs DSL

Use JSON/YAML for machine-stable persisted contracts. Use DSL where human authoring/readability is the product requirement.

Rule:

```text
Persist canonical contract as versioned JSON.
Allow DSL as source authoring surface only when backend can compile it deterministically to that contract.
```

## Mixed language

Use Lezer mixed parsing for embedded SQL or expressions later:

```text
field active = sql<boolean>("STATUS = 'A'")
```

Do not implement mixed language in first spike unless required.

## Versioning

All DSL documents must carry:

```text
dslId
dslVersion
contractTargetVersion
compilerVersion
```

Saved DSL without version metadata is invalid.

## Tests

- Parse valid projection.
- Parse invalid transform.
- Fold projection blocks.
- Highlight fields/keywords/strings.
- Completion after `field`.
- Completion inside source object refs.
- Backend diagnostic mapping.
- Compiler output snapshot to canonical JSON.
