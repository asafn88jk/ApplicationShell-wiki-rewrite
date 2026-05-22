# Executive Summary

## Decision

Adopt **CodeMirror 6 as the reusable browser editor substrate for JETv3** and build it as a platform package inside `apps/web`, not as isolated SQL-editor code.

The core product shape is:

```text
JetCodeMirrorHost
  -> EditorProfileRegistry
    -> sql-calcite profile
    -> html-normalized profile
    -> text-generic profile
    -> future gauge-spec profile
    -> future jet-dsl profile
    -> future repo-source profile
```

## Why this path

The current JETv3 repo already has CodeMirror 6 dependencies and a SQL-specific editor wrapper. The correct move is to **generalize**, not replace.

The Deep Research report found:

- `apps/web` is the active runtime.
- CodeMirror packages are already present in `apps/web/package.json`.
- `CodeMirrorEditor.tsx` already uses useful CodeMirror concepts such as compartments, diagnostics, read-only reconfiguration, shortcuts, and theme extension.
- SQL-specific wrappers and completion files already encode schema/context abstractions worth preserving.
- The repo’s query workbench docs already expect CodeMirror 6 for SQL/L2 authoring and backend-mapped diagnostics.
- Domain/document workbench plans expect normalized HTML evidence previews and stable anchors.

## Immediate recommendation

Build Phase 1 around three profiles:

1. **`sql-calcite`**
   - Uses `@codemirror/lang-sql`.
   - Uses local alias/schema completions for speed.
   - Uses backend Calcite/Jena service for authoritative semantic completions, validation, resolved objects, diagnostics, and hover/provenance.

2. **`html-normalized`**
   - Uses `@codemirror/lang-html`.
   - Edits normalized HTML fragments or documents as controlled text.
   - Renders semantic anchors/provenance with decorations.
   - Keeps source/normalized/projection truth in backend artifacts.

3. **`text-generic`**
   - Common fallback for raw text, notes, snippets, and future profiles.
   - Exercises theme, diagnostics, bidi, search, fold, panels, and lifecycle.

## Lifecycle fix

The most important technical refactor is to create the `EditorView` once and update it through transactions and `Compartment.reconfigure`. Recreating the view when `value` or diagnostics change is acceptable for a prototype but wrong for the platform foundation.

## Bidi/Hebrew rule

JETv3 must separate:

```text
raw IBM i bytes
declared/effective CCSID
Unicode decoded value
logical text order
visual direction/rendering
editor decorations/isolation
```

The editor must receive Unicode logical text plus metadata. It must never mutate stored values merely to “fix” display direction.

## Collaboration recommendation

Use an adapter boundary:

- Default future adapter: **Yjs / y-codemirror.next** for collaborative editing, awareness, offline-capable flows.
- Secondary adapter: **`@codemirror/collab`** for central-authority, versioned server flows.

Phase 1 remains single-user draft/save. Collaboration begins only after document/session authority and permissions exist.

## Implementation motto

CodeMirror owns **editing mechanics**.  
Backend services own **truth, validation, projection semantics, provenance, persistence, and execution**.
