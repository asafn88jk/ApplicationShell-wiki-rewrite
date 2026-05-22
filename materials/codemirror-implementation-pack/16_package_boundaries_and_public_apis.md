# Package Boundaries and Public APIs

## Frontend package layout

```text
apps/web/src/ui/editor-platform/
  core/
  profiles/
    sql-calcite/
    html-normalized/
    text-generic/
    gauge-spec/
    jet-dsl/
    repo-source/
  adapters/
  testing/
```

## Backend endpoint groups

```text
/api/editor/context/*
/api/ibmi/calcite/contexts/{contextId}/sql/*
/api/entities/documents/{documentId}/normalized-html/*
/api/entities/context/*
/api/automation/gauge/*
/api/repo/*
/api/editor/collab/*
```

## Public frontend APIs

```ts
export interface JetEditorProps {
  profileId: string
  documentId?: string
  value: string
  readOnly?: boolean
  context: EditorContextDescriptor
  onChange?: (change: EditorChange) => void
  onSave?: (payload: EditorSavePayload) => Promise<void>
}
```

```ts
export interface EditorProfile {
  id: string
  displayName: string
  language: Extension
  baseExtensions(ctx: ProfileContext): Extension[]
  toolbarActions?(ctx: ProfileContext): EditorAction[]
  completionSources?(ctx: ProfileContext): CompletionSource[]
  diagnostics?(ctx: ProfileContext): Extension[]
  hovers?(ctx: ProfileContext): Extension[]
  bidi?(ctx: ProfileContext): Extension[]
}
```

## Imports allowed

Core editor platform may import:

- `@codemirror/state`
- `@codemirror/view`
- `@codemirror/commands`
- `@codemirror/search`
- `@codemirror/language`
- `@codemirror/autocomplete`
- `@codemirror/lint`
- shared UI tokens/components outside editor internals.

Profiles may import their language package and feature adapters.

## Imports forbidden

Core editor platform must not import:

- IBM i feature code;
- Calcite feature code;
- entities/document workbench internals;
- Gauge internals;
- repo source API directly.

Feature profiles may depend on their adapter interface, not directly on unrelated workbench state.

## Backend authority

Frontend profile packages define UI contracts only. Backend DTOs are generated or shared through explicit API schema/types, not copied ad hoc.
