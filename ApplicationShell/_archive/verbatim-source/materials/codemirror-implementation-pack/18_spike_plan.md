# Spike Plan

## Spike 1 — Generic CodeMirror shell

Goal: prove mount-once host, profile registry, theme, diagnostics, read-only, and toolbar.

Files:

```text
apps/web/src/ui/editor-platform/core/*
apps/web/src/ui/editor-platform/profiles/text-generic/*
```

Proof:

- unit tests for reconfiguration;
- React mount/unmount test;
- visual smoke.

## Spike 2 — SQL over Calcite context

Goal: lift current SQL editor into `sql-calcite` profile.

Proof:

- local completion fixture;
- backend semantic completion mock;
- validation diagnostics mock;
- run/validate/save toolbar actions.

## Spike 3 — Hebrew/bidi fixture

Goal: prove value-preserving rendering.

Fixtures:

- mixed Hebrew/Latin/numbers;
- SQL literal;
- HTML node;
- forced LTR/RTL;
- bidi isolate decorations.

Proof:

- value never changes on direction toggle;
- diagnostics offsets remain correct.

## Spike 4 — Normalized HTML projection

Goal: prove split preview/editor with anchors.

Proof:

- anchor decorations;
- protected generated range;
- sanitizer diagnostic;
- projection patch payload.

## Spike 5 — Lezer DSL prototype

Goal: minimal projection mapping DSL.

Proof:

- grammar builds;
- syntax highlighting;
- folding;
- parse errors;
- AST-to-contract snapshot.

## Spike 6 — Collaboration feasibility

Goal: compare adapter paths.

Proof:

- Yjs two-client edit propagation;
- awareness cursors;
- `@codemirror/collab` central authority mock;
- recommendation update.

## Spike 7 — LSP feasibility

Goal: repo-source boundary proof.

Proof:

- read-only TS/Java source viewer;
- mock LSP hover/completion;
- sanitized hover;
- patch proposal diff.
