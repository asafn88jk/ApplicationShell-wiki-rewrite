# Architecture Decisions to Lock

| # | Decision | Locked answer |
|---:|---|---|
| 1 | Direct CodeMirror integration vs React wrapper | Direct integration behind `JetCodeMirrorHost`; do not depend on a third-party React wrapper. |
| 2 | Package boundary | Generic host in `ui/editor-platform/core`; feature profiles under `ui/editor-platform/profiles/*`. |
| 3 | SQL language | Use stock `@codemirror/lang-sql`; no grammar fork in Phase 1. |
| 4 | SQL completion DTO | Lock `SqlAuthoringContext` with schemas, relations, columns, functions, relationships, warnings, semantic labels, version. |
| 5 | SQL validation | Backend-authoritative, client-assisted only. |
| 6 | Diagnostics mapping | Backend returns CodeMirror-compatible offsets or explicit offset encoding. |
| 7 | Calcite metadata | Enters editor through backend context and validation services, not scraped frontend state. |
| 8 | Normalized HTML model | Hybrid split surface: rendered preview + CodeMirror normalized source/projection editor. |
| 9 | Protected ranges | Enforced by decorations plus transaction filters. |
| 10 | Entity annotations | Attach by backend-provided ranges and decorations; do not mutate document text. |
| 11 | Bidi metadata | Store direction/decode metadata separately from Unicode text; render via policy extensions. |
| 12 | First DSL parser | Use Lezer immediately for projection mapping DSL. |
| 13 | First DSL | Projection mapping DSL. |
| 14 | Collaboration | No Phase 1 production collaboration; default future adapter Yjs; keep `@codemirror/collab` adapter. |
| 15 | Gauge | Start with lightweight Lezer grammar. |
| 16 | TS/Java source | Constrained read-only/source patch editing; LSP required for serious semantics. |
| 17 | Theme | CodeMirror theme over centralized JETv3 CSS variables. |
| 18 | Performance limits | Define budgets in `15_performance_budget.md`; degrade gracefully. |
| 19 | Backend endpoints | SQL validate/complete, normalized HTML validate, entity context, future collab/LSP. |
| 20 | Proof spikes | Generic host, SQL context, bidi, normalized HTML, DSL, collaboration. |
