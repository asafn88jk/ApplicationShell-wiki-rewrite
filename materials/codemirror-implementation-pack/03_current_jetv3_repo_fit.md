# Current JETv3 Repo Fit

## Fit summary

The pack should target `apps/web` as the active frontend runtime.

Evidence from the completed research report:

- `apps/web/package.json` already includes CodeMirror 6 packages.
- The current shared editor component is `apps/web/src/ui/editor/CodeMirrorEditor.tsx`.
- SQL-specific UI exists under `apps/web/src/features/ibmi/calcite/editors/sql/`.
- SQL completion files already model schemas, relations, columns, functions, snippets, aliases, and ranking.
- The query workbench guide already describes CodeMirror 6, context-aware completion, and backend diagnostics.
- Domain workbench planning already requires normalized HTML previews and stable evidence anchors.
- Hebrew/CCSID policy already requires separation between decoded Unicode and visual direction.

## Preserve existing assets

Do not delete the current SQL editor implementation. Refactor it.

Current concepts to preserve:

- Diagnostics panel.
- Toolbar actions for run/validate/save.
- Completion context.
- SQL namespace mapping.
- Keyboard commands.
- Editor theme tokens.
- Read-only mode.
- Diagnostic severity mapping.

## Repair/refactor targets

| Existing shape | Required platform shape |
|---|---|
| SQL-only `language` prop | `EditorProfile` registry |
| Component-local editor assembly | Generic `JetCodeMirrorHost` |
| SQL-specific completion source | Profile-provided completion sources |
| Direct diagnostics prop updates | `DiagnosticsBridge` with versioned document mapping |
| Local theme extension | `EditorThemeBridge` over workbench CSS variables |
| Current view lifecycle tied too closely to props | Mount once, update via transactions and compartments |
| SQL-only toolbar wiring | Profile toolbar action contract |

## Do not do

- Do not introduce Theia into active runtime.
- Do not create a separate Monaco stack.
- Do not let CodeMirror state become canonical storage.
- Do not infer backend truth from editor text except as a draft submitted to backend validation.
- Do not scrape rendered HTML or editor DOM to construct semantic facts.
