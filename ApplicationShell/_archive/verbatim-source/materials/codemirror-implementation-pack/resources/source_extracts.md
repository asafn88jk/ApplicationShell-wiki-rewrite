# Source Extracts — Short Paraphrased Notes

## CodeMirror core

- CodeMirror 6 is extension-oriented: behavior is composed through extensions, facets, state fields, view plugins, keymaps, and language support.
- `EditorState` is immutable; changes are represented as transactions.
- `EditorView` owns DOM rendering and dispatches transactions.
- `Compartment` allows dynamic reconfiguration without reconstructing the whole editor.
- The lint package supports diagnostics and lint gutters.
- The autocomplete package supports custom sources, sections, boosts, detail/info, and apply behavior.
- The bidi example demonstrates direction handling and isolation ranges for mixed-direction text.

## Lezer

- Lezer is designed for incremental parsing.
- Lezer grammars can attach props for highlighting, indentation, folding, and other language behavior.
- Mixed parsing supports nested languages.

## SQL

- `@codemirror/lang-sql` provides SQL language support, dialects, and schema-based completion.
- JETv3 should not fork the SQL grammar in Phase 1; extend through completions, hovers, snippets, diagnostics, and backend validation.

## HTML

- `@codemirror/lang-html` supports HTML syntax and nested JS/CSS behavior.
- JETv3 normalized document semantics must remain backend-owned; CodeMirror decorations should represent anchors and semantic ranges.

## Collaboration

- `@codemirror/collab` models central-authority synchronized changes and versions.
- Yjs supplies CRDT collaboration, awareness/presence, offline provider patterns, and CodeMirror 6 binding support.

## Gauge

- Gauge spec files are Markdown-like but have structured semantics: spec headings, scenarios, steps, tags, parameters, concepts, and tables.
- That structure justifies a future Lezer grammar.

## JETv3 repo evidence

- The active runtime is `apps/web`.
- CodeMirror 6 packages already exist.
- SQL editor and SQL completion code already exist and should be generalized.
- Query workbench planning already describes CodeMirror, completion namespaces, backend validation, and diagnostics.
- Domain workbench planning requires normalized HTML evidence previews and anchors.
- Hebrew/CCSID guidance requires logical Unicode text and separate visual direction handling.
