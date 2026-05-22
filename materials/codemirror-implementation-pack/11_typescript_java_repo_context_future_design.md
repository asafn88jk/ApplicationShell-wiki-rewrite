# TypeScript / Java / Repo-Context Future Design

## Recommendation

Use CodeMirror for **constrained source browsing, patch proposal editing, and small source edits**, not as a full IDE replacement.

For serious repo context, add LSP later.

## TypeScript

Use:

- `@codemirror/lang-javascript` with TypeScript mode for syntax;
- future `@codemirror/lsp-client` or custom LSP bridge for semantic completion, hover, diagnostics, go-to-definition, rename.

## Java

Use:

- `@codemirror/lang-java` for syntax/highlight/indent;
- future LSP bridge for semantics.

## Phase 1 safe boundary

Allow:

- read-only source viewer;
- patch proposal editor;
- diff/merge view;
- copy path/symbol;
- open related workbench context;
- apply patch only through backend review endpoint.

Do not allow:

- direct repository writes;
- arbitrary filesystem browsing;
- secret-bearing file reads;
- hidden background build execution;
- browser-side git mutations.

## Backend endpoints

```text
GET /api/repo/files/{path}
POST /api/repo/patches/validate
POST /api/repo/patches/propose
GET /api/repo/lsp/session
```

## Security

- Workspace root fixed by backend.
- Server controls allowlist.
- No secrets in hover/completion payload.
- LSP HTML/Markdown rendered as sanitized DOM.
- Edits require explicit patch proposal flow.

## Tests

- read-only source loads.
- path traversal blocked.
- diff view represents patch accurately.
- Java/TS syntax loads.
- mock LSP hover/completion sanitized.
- patch cannot be applied without backend acceptance.
