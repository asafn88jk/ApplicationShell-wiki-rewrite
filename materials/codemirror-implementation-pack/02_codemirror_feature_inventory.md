# CodeMirror Feature Inventory Mapped to JETv3

| # | Feature | CodeMirror package/API | JETv3 use | Initial use | Future use | Risks | Tests |
|---:|---|---|---|---|---|---|---|
| 1 | Immutable editor state | `@codemirror/state`, `EditorState`, transactions | Stable editor host; predictable updates | SQL/HTML draft state | Collaboration, LSP, DSLs | React mutable state fighting CM state | Transaction/update tests |
| 2 | View lifecycle | `@codemirror/view`, `EditorView` | DOM rendering and command dispatch | Host component | All profiles | Recreating view on props | Mount-once test |
| 3 | Compartments | `Compartment.reconfigure` | Dynamic language/theme/read-only/profile swap | SQL profile switching | Gauge/DSL/repo source | Extension drift | Reconfigure without selection loss |
| 4 | Extensions | `Extension`, precedence | Uniform plugin composition | Shared host | All profiles | Feature-local ad hoc extensions | Extension order tests |
| 5 | Keymaps/commands | `@codemirror/commands`, `keymap.of` | Run/validate/save/search/fold commands | SQL toolbar shortcuts | Command palette integration | Shortcut conflicts | Keyboard tests |
| 6 | Selections/multi-cursor | `EditorState.allowMultipleSelections`, selection APIs | Serious editor ergonomics | SQL | DSL/repo editing | Command bugs with bidi | Selection fixture tests |
| 7 | History | `history`, `undo`, `redo` | Draft confidence | SQL/HTML | Collab-aware undo | Bad grouping | Undo granularity tests |
| 8 | Syntax highlighting | `HighlightStyle`, language packages | Readability | SQL/HTML | Gauge/DSL/TS/Java | Theme drift | Highlight snapshot tests |
| 9 | LanguageData | `languageDataAt`, facets | Profile-provided behavior | Completion/comment config | DSL metadata | Hidden config coupling | Profile tests |
| 10 | Autocomplete | `@codemirror/autocomplete` | Schema/entity/snippet completion | SQL over Calcite | KG-aware DSLs | Slow/noisy results | Ranking and latency tests |
| 11 | Snippets | `snippetCompletion` | Approved templates | SQL joins/templates | Gauge steps, DSL patterns | Encourages invalid patterns | Apply tests |
| 12 | Lint/diagnostics | `@codemirror/lint`, `setDiagnostics` | Backend validation display | SQL validation | SHACL/DSL/LSP | Offset drift | Diagnostic mapping tests |
| 13 | Hover/tooltips | `hoverTooltip`, `showTooltip` | Provenance/entity info | SQL metadata hover | Entity/link/code hover | Unsafe HTML | Sanitized DOM tests |
| 14 | Gutters | `lineNumbers`, `gutter`, markers | Diagnostics, anchors, folds | SQL lint gutter | HTML evidence anchors | Visual clutter | Gutter ordering tests |
| 15 | Line numbers | `lineNumbers()` | Baseline code UX | SQL | All editors | Density mismatch | Visual snapshot |
| 16 | Folding | `foldGutter`, fold services | Structure navigation | SQL subqueries, HTML tags | Gauge scenarios, DSL blocks | Parser gaps | Fold fixtures |
| 17 | Bracket matching | `bracketMatching`, `closeBrackets` | Authoring ergonomics | SQL/HTML | DSL/TS/Java | Wrong language config | Bracket tests |
| 18 | Search/replace | `@codemirror/search` | Required editor baseline | SQL/HTML | All profiles | Workbench focus conflicts | Search panel tests |
| 19 | Decorations | `Decoration`, `StateField`, `ViewPlugin` | Semantic overlays | SQL warnings, HTML anchors | Entity links, protected ranges | Expensive decoration sets | Remap/performance tests |
| 20 | Widgets | `WidgetType` | Inline chips/badges | SQL provenance chips | Entity anchors, collab cursors | DOM churn | Widget lifecycle tests |
| 21 | Panels | `showPanel` | Search/lint/profile panels | SQL diagnostics | Review/collab panels | Shell layout conflict | Panel positioning tests |
| 22 | Read-only | `EditorState.readOnly`, `EditorView.editable` | Safe preview/read-only state | SQL validate-only | Source browser | False sense of protection | Input blocked tests |
| 23 | Protected ranges | Change filters + decorations | Generated/projection-only regions | HTML normalized docs | DSL generated clauses | Incomplete enforcement | Edit rejection tests |
| 24 | Merge/diff | `@codemirror/merge`, `MergeView` | Review changes | HTML projection diff | Patch editor | Overloading editor with VCS | Diff chunk tests |
| 25 | Collaboration | `@codemirror/collab`; Yjs binding | Future shared authoring | None in Phase 1 | Multi-user specs/docs | Premature authority model | Protocol spike tests |
| 26 | Bidi/RTL | `direction`, `perLineTextDirection`, `bidiIsolatedRanges` | Hebrew correctness | SQL literals, HTML docs | All text profiles | Cursor/punctuation confusion | Hebrew fixtures |
| 27 | Accessibility | ARIA attrs, `EditorView.announce`, keyboard support | Professional UX | All profiles | All profiles | Theme/tooltip a11y gaps | Axe/screen-reader smoke |
| 28 | Theming | `EditorView.theme`, `baseTheme` | Centralized workbench style | SQL/HTML | All profiles | Feature-local CSS | Token snapshot tests |
| 29 | Serialization | Editor text + metadata outside CM | Save drafts cleanly | SQL queries | DSL/docs/collab | Saving editor internals as truth | Save payload tests |
| 30 | Large docs | Viewport rendering, incremental parse | Big SQL/HTML | SQL/HTML | Repo source | Expensive decorations | 1 MB/5 MB stress tests |
| 31 | React integration | Mount-once host ref; dispatch bridge | Fit `apps/web` | SQL/HTML | All profiles | React prop churn | Unmount/remount leak tests |
| 32 | Testing | State tests, DOM tests, E2E | Guard platform behavior | Phase 1 | All profiles | Too much E2E reliance | Unit + E2E matrix |
| 33 | LSP bridge | `@codemirror/lsp-client` or custom WS adapter | Future repo-context editing | None | TS/Java/source browsing | Security and scope creep | Mock LSP tests |
