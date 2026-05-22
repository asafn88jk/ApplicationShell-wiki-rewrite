# CodeMirror Implementation Pack for JETv3

## Purpose

This pack defines a reusable **CodeMirror 6 editor platform** for JETv3, starting with:

1. SQL authoring over a Calcite-authored virtual schema.
2. Normalized HTML projection authoring for the entities/documents workbench.

It also sets the extension path for Gauge specs, JETv3 DSLs, TypeScript/Java repo-context editing, collaboration, bidi/Hebrew, code folding, linting, diagnostics, and knowledge-graph-aware authoring.

## Top-level recommendation

Implement a generic **CodeMirror editor host + profile registry** in `apps/web`, then layer feature profiles over it:

- `sql-calcite`
- `html-normalized`
- `text-generic`
- future `gauge-spec`
- future `jet-dsl`
- future `repo-source`
- future `collab-yjs`

Do not introduce Monaco or Theia into the active runtime for this slice. CodeMirror 6 is already present in the `apps/web` dependency set and repo editor components already exist.

## Required architecture stance

- CodeMirror is an authoring surface, not canonical domain storage.
- Backend services own durable truth, validation, projection semantics, and persisted artifacts.
- The editor may hold draft state, decorations, diagnostics, selection, and command context.
- SQL completion consumes backend-authored Calcite/JET context, not scraped UI state.
- Normalized HTML semantics and entity anchors live in backend projection artifacts.
- Hebrew/CCSID/bidi policy is a platform concern, not a SQL-only concern.

## Pack contents

| File | Purpose |
|---|---|
| `01_executive_summary.md` | Main conclusions and immediate implementation direction |
| `02_codemirror_feature_inventory.md` | CodeMirror feature map to JETv3 use cases |
| `03_current_jetv3_repo_fit.md` | How the pack fits current repo state |
| `04_editor_platform_architecture.md` | Generic host/profile/backend-adapter architecture |
| `05_sql_over_calcite_editor_design.md` | SQL editor design over Calcite/JET metadata |
| `06_normalized_html_document_editor_design.md` | Normalized HTML/document projection editor design |
| `07_bidi_hebrew_rtl_design.md` | Bidi, Hebrew, CCSID, and RTL policy |
| `08_dsl_authoring_and_lezer_strategy.md` | DSL and Lezer grammar strategy |
| `09_collaborative_editing_strategy.md` | Collaboration model and adapter split |
| `10_gauge_spec_editor_future_design.md` | Gauge spec profile design |
| `11_typescript_java_repo_context_future_design.md` | TS/Java repo-context editing strategy |
| `12_knowledge_graph_aware_authoring.md` | Jena/entity-aware authoring beyond autocomplete |
| `13_theming_accessibility_and_ui_integration.md` | Theme, a11y, UI shell integration |
| `14_security_and_safety.md` | SQL/HTML/LSP/collab safety boundaries |
| `15_performance_budget.md` | Performance budget and stress tests |
| `16_package_boundaries_and_public_apis.md` | Package layout and public API sketches |
| `17_phase_plan.md` | Implementation phases |
| `18_spike_plan.md` | Risk-burn-down spikes |
| `19_test_matrix.md` | Required tests |
| `20_risks_unknowns_and_blockers.md` | Unknowns and block conditions |
| `21_architecture_decisions_to_lock.md` | Decisions to lock before Codex implementation |
| `resources/source_index.md` | Source index |
| `resources/source_extracts.md` | Short paraphrased extracts |
| `diagrams/*.mmd` | Mermaid diagrams |
| `fixtures/*` | Example fixtures |
| `sketches/*` | Pseudocode API sketches |


## Source basis

This pack was assembled from the completed Deep Research report plus the JETv3 prompt constraints. Primary sources used by that report include:

- CodeMirror docs and reference: https://codemirror.net/docs/ and https://codemirror.net/docs/ref/
- CodeMirror examples: autocomplete, bidi, collaboration, gutter, language package, large document, mixed language, read-only, tooltip.
- CodeMirror packages: `@codemirror/state`, `@codemirror/view`, `@codemirror/commands`, `@codemirror/language`, `@codemirror/autocomplete`, `@codemirror/lint`, `@codemirror/search`, `@codemirror/collab`, `@codemirror/merge`, `@codemirror/lang-sql`, `@codemirror/lang-html`, `@codemirror/lang-javascript`, `@codemirror/lang-java`.
- Lezer docs: https://lezer.codemirror.net/docs/guide/
- Yjs / y-codemirror.next docs: https://github.com/yjs/y-codemirror.next and https://docs.yjs.dev/
- Gauge specs docs: https://docs.gauge.org/writing-specifications.html
- Apache Calcite model/adapter/validator docs.
- Apache Jena / ARQ / TDB docs.
- JETv3 repo files cited by the report, especially `apps/web/package.json`, `apps/web/src/ui/editor/CodeMirrorEditor.tsx`, `SqlEditorCodeMirror.tsx`, SQL completion files, `docs/guides/query-workbench.md`, domain workbench manifest, and Hebrew/CCSID policy material.

