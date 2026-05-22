# SQL over Calcite Editor Design

## Profile name

`sql-calcite`

## Required language layer

Use `@codemirror/lang-sql`.

Do not fork the grammar in Phase 1. Add custom completions, snippets, diagnostics, hovers, and backend validation around the stock language support.

## SQL context DTO

See `sketches/completion_context_dto.ts`.

Minimum backend-provided context:

```ts
type SqlAuthoringContext = {
  contextId: string
  namingMode: "sql" | "system"
  defaultSchema?: string
  libraryList: string[]
  schemas: SqlSchema[]
  relations: SqlRelation[]
  columns: SqlColumn[]
  functions: SqlFunction[]
  relationships: SqlRelationshipHint[]
  warnings: SqlContextWarning[]
  semanticLabels?: EntitySemanticLabel[]
  version: string
}
```

## Completion strategy

Use hybrid completion:

1. Immediate local completions:
   - SQL keywords.
   - Current alias columns.
   - Local schema namespace.
   - snippets.

2. Debounced backend completions:
   - Calcite-resolved identifiers.
   - functions/operators.
   - relationship/join hints.
   - L1/L2 projections.
   - Jena/entity semantic labels.
   - warnings for LF/member/CCSID/system-vs-SQL naming.

3. Merge:
   - key: `kind + label + apply`.
   - preserve local low-latency results.
   - enrich matching results with backend `info`, `sourceRef`, provenance, and warnings.
   - section order:
     1. alias/current statement;
     2. current schema;
     3. Calcite resolved;
     4. L1/L2 projection;
     5. relationship/join hints;
     6. entity/Jena;
     7. functions/operators;
     8. snippets;
     9. keywords.

## Validation strategy

Backend authoritative.

Client may do light lexical hints, but canonical diagnostics come from backend:

```text
POST /api/ibmi/calcite/contexts/{contextId}/sql/validate
```

Request:

```json
{
  "documentVersion": 17,
  "sql": "select ...",
  "cursorOffset": 42,
  "mode": "CALCITE_VALIDATE",
  "readOnlyPolicy": "SELECT_ONLY"
}
```

Response:

```json
{
  "documentVersion": 17,
  "valid": false,
  "diagnostics": [
    {
      "severity": "error",
      "from": 12,
      "to": 19,
      "message": "Unknown relation ASAFN881.CUSTOMERS",
      "source": "calcite",
      "code": "UNKNOWN_RELATION"
    }
  ],
  "resolvedObjects": [],
  "warnings": []
}
```

## Diagnostics mapping

Map backend diagnostics to `@codemirror/lint` diagnostics:

| Backend | CodeMirror |
|---|---|
| `severity: error` | `severity: "error"` |
| `severity: warning` | `severity: "warning"` |
| `severity: info` | `severity: "info"` |
| `from`/`to` byte offsets | CodeMirror document offsets; backend must use UTF-16 offsets or explicitly declare offset encoding |
| `sourceRef` | diagnostic action `open provenance` |
| `quickFix` | diagnostic actions |

Block implementation if backend offset encoding is undefined.

## Execution UX

Toolbar actions:

- Validate.
- Run preview.
- Save query.
- Explain/plan.
- Format.
- Open resolved object.
- Open relationship graph.

Execution rule:

- Validate is always available when backend context exists.
- Run is available only when backend capability says enabled.
- Mutating SQL is blocked unless an explicit future write mode is implemented.

## Provenance hovers

Hover over relation/field/function should show:

- SQL-facing name.
- Native IBM i name when available.
- Source layer: L0/L1/L2/META.
- SourceRef/provenance link.
- CCSID/decode warning if field text may be unsafe.
- Relationship/key hints.

## Required tests

- Completion consumes fixed `SqlAuthoringContext`.
- Alias extraction ranks alias columns above global fields.
- Backend semantic completions merge without duplicates.
- Diagnostics map exact offsets.
- Stale backend responses are ignored.
- System naming vs SQL naming changes completions.
- Hebrew string literal renders without value mutation.
- Run disabled unless capability permits.
