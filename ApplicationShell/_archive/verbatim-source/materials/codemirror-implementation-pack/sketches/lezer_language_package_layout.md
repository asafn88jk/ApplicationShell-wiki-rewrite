# Lezer Language Package Layout

```text
packages/jetv3-projection-dsl/
  package.json
  src/
    parser.grammar
    parser.ts
    language.ts
    highlight.ts
    fold.ts
    indent.ts
    completion.ts
    diagnostics.ts
    compiler.ts
  test/
    fixtures/
      valid-basic.jetdsl
      invalid-transform.jetdsl
      relationship.jetdsl
    parser.test.ts
    compiler.test.ts
```

## Minimal grammar sketch

```lezer
@top Program { Projection* }

Projection {
  "projection" Identifier "from" QualifiedName Block
}

Block {
  "{" Statement* "}"
}

Statement {
  FieldMapping | RelationMapping
}

FieldMapping {
  "field" Identifier "=" Expression
}

RelationMapping {
  "relation" Identifier "->" QualifiedName "on" JoinExpression
}
```

## Required behavior

- Parser syntax tree powers highlight, fold, diagnostics, selection, and completion.
- Compiler output is canonical JSON contract.
- Backend validates all domain references.
- Grammar version is stored with documents.
```
