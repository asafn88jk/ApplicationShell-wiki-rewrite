# Shell Regions

## Purpose

Define shell regions and their responsibilities.

## Regions

```text
Top Bar             global context, command entry, compact status
Activity Bar        workbench mode switcher when needed
Explorer Pane       hierarchical CRUD-able item tree
Editor Area         editor surface for selected explorer node
Secondary Side Bar  details for secondary selection inside editor
Panel               output, results, logs, diagnostics, progress
Overlay Host        dialogs, toasts, context menus
```

## Core Rule

Explorer is the center of gravity. Editor area follows selected explorer node.

## Surface Rule

Approved editor surface types live inside Editor Area.

Graph is an editor surface type, not an activity and not an explorer node.

## Related

- [[ApplicationShell/05-frontend/shell-components.md]]
- [[ApplicationShell/05-frontend/explorer-centered-model.md]]
- [[ApplicationShell/05-frontend/pane-rules.md]]
