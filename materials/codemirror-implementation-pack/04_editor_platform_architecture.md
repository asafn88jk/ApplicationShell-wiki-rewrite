# Editor Platform Architecture

## Core shape

```text
apps/web/src/ui/editor-platform/
  core/
    JetCodeMirrorHost.tsx
    EditorProfile.ts
    EditorProfileRegistry.ts
    EditorCommand.ts
    DiagnosticsBridge.ts
    CompletionBridge.ts
    HoverBridge.ts
    BidiPolicy.ts
    ProtectedRanges.ts
    EditorTheme.ts
  profiles/
    text-generic/
    sql-calcite/
    html-normalized/
    gauge-spec/
    jet-dsl/
    repo-source/
  testing/
    editorHarness.ts
    fixtures/
```

## Core principle

The editor platform is a generic authoring shell. Product features contribute profiles. Profiles do not own backend truth.

## Host responsibilities

`JetCodeMirrorHost` owns:

- `EditorView` lifecycle.
- Mount once / destroy once.
- Dispatch bridge.
- Controlled/uncontrolled document behavior.
- Compartments for profile, theme, bidi, read-only, keymap, diagnostic/lint, and editor attributes.
- Basic extensions:
  - history;
  - search;
  - line numbers;
  - highlight active line;
  - bracket matching;
  - fold gutter;
  - lint gutter;
  - autocomplete;
  - theme;
  - keyboard map.
- Toolbar action bridge.
- Diagnostics panel bridge.
- Status surface: dirty, read-only, validation status, cursor position, language/profile.

## Profile responsibilities

Each `EditorProfile` contributes:

- `id`
- `displayName`
- `language`
- `baseExtensions(ctx)`
- `completionSources(ctx)`
- `lintExtensions(ctx)`
- `hoverExtensions(ctx)`
- `decorations(ctx)`
- `toolbarActions(ctx)`
- `panels(ctx)`
- `bidiPolicy(ctx)`
- `serialize(state)`
- `deserialize(payload)`
- `validateDraft(ctx, doc)`
- `saveDraft(ctx, doc)`

## Backend adapter responsibilities

Backend adapters translate JETv3 contracts into editor-friendly services:

- `SqlCalciteEditorService`
- `NormalizedDocumentProjectionService`
- `EntityContextService`
- `BidiPolicyService`
- `CollaborationSessionService`
- future `RepoWorkspaceLspService`

Adapters must be cancellation-aware and version-aware:

```text
request includes: documentVersion, cursorOffset, contextId
response includes: documentVersionEcho, diagnostics, resolvedObjects, warnings
stale responses are ignored
```

## Data authority boundaries

| Data | Authority |
|---|---|
| Editor text during typing | CodeMirror draft state |
| Saved SQL query | Backend query/workbench API |
| SQL validity | Backend Calcite validation |
| SQL completion context | Backend context DTO + local cache |
| Normalized HTML source/projection | Backend document projection API |
| Entity anchors/provenance | Backend entity/projection/Jena API |
| Collaboration document/session | Future backend collaboration authority |
| Raw IBM i bytes / CCSID | Backend text codec service |
| Visual direction in editor | Editor bidi policy from metadata |

## Required top-level React components

```tsx
<JetEditorWorkbenchPane>
  <JetEditorToolbar />
  <JetCodeMirrorHost />
  <JetEditorDiagnosticsPanel />
  <JetEditorStatusBar />
</JetEditorWorkbenchPane>
```

No cards. No dashboard styling. Compact panes, VS Code-like density.
