# Shell Components

## Purpose

Define reusable shell components before product surfaces.

## Shell Frame

```text
AppShell
  TopBar
  ActivityBar
  ExplorerPane
  EditorArea
  SecondarySideBar
  Panel
  OverlayHost
```

## Component Roles

| Component | Role |
|---|---|
| `AppShell` | root layout and providers |
| `TopBar` | app title, global command entry, compact status |
| `ActivityBar` | switch workbench mode when needed |
| `ExplorerPane` | hierarchical CRUD-able item tree |
| `EditorArea` | editor surface for primary selection |
| `SecondarySideBar` | details for secondary selection inside editor |
| `Panel` | output, diagnostics, logs, results, progress |
| `OverlayHost` | dialogs, menus, toasts, settings modal |

## Rules

- Explorer drives primary selection.
- Editor area follows primary selection.
- Secondary side bar follows secondary selection.
- Shell layout components do not know product domain types.
- Product surfaces fill slots. They do not create outer shell layout.
- Reusable controls live in [[ApplicationShell/05-frontend/ui-primitives.md]].

## Related

- [[ApplicationShell/05-frontend/workbench-runtime.md]]
- [[ApplicationShell/05-frontend/ui-primitives.md]]
- [[ApplicationShell/05-frontend/explorer-centered-model.md]]
- [[ApplicationShell/05-frontend/pane-rules.md]]
- [[ApplicationShell/05-frontend/settings-modal.md]]
- [[ApplicationShell/05-frontend/theme-system.md]]
