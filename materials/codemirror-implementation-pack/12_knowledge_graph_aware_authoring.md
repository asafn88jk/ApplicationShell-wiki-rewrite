# Knowledge-Graph-Aware Authoring

## Goal

Go beyond autocomplete.

CodeMirror should consume JETv3 semantic context to improve authoring while keeping Jena/backend services authoritative.

## Capabilities

| Capability | Editor mechanism | Backend source |
|---|---|---|
| Entity-aware completions | autocomplete sections | Entity/Jena context service |
| Relation-aware join hints | SQL completion/info | Jena relationships + Calcite context |
| Hover provenance | `hoverTooltip` | Provenance API |
| Inline warnings | diagnostics/decorations | SHACL/validation |
| Entity linking | decorations/widgets | Entity anchors |
| Open in graph | command action | Graph workbench route |
| Promote discovered relation | command action | Backend proposal API |
| Impact preview | panel/hover | Impact analysis endpoint |
| Semantic rename proposal | command | Backend refactor/proposal API |

## DTO

```ts
type EntityAuthoringContext = {
  contextId: string
  graphRevision: string
  entities: EntityCompletion[]
  relations: RelationCompletion[]
  labels: SemanticLabel[]
  warnings: SemanticWarning[]
}
```

## Ranking policy

Do not mix entity suggestions indistinguishably with SQL schema items.

Use sections:

1. SQL aliases/current columns.
2. Calcite objects.
3. Relationship hints.
4. Entity/Jena suggestions.
5. Snippets.

Entity suggestions may rank higher only inside comments, labels, normalized HTML anchors, DSL strings, or explicit semantic slots.

## Invalidation

Invalidate context on:

- selected Calcite context changes;
- Jena graph revision changes;
- document source revision changes;
- entity workbench save;
- L1/L2 projection save;
- backend validation warning that context is stale.

## Authority rule

The editor can propose semantic links. Backend confirms and persists them.

```text
editor range -> proposal -> backend validate -> review -> persist
```

## Tests

- entity suggestions are sectioned separately;
- stale graph revision causes refresh;
- hover provenance opens correct object;
- semantic warning maps to range;
- promote relation command emits proposal payload only.
