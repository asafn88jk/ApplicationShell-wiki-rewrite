# Pane Rules

## Purpose

Keep shell layout predictable.

## Rules

- One pane, one responsibility.
- Explorer shows one CRUD-able hierarchy.
- Editor area shows selected explorer node editor.
- Secondary side bar shows secondary selection details.
- Panel is for output, results, logs, diagnostics, and progress.
- Top bar is global app context and global commands.
- Activity bar switches workbench mode if more than one mode exists.

## Forbidden

- Explorer mixing object tree with settings, diagnostics, jobs, or runtime status.
- Feature creating its own outer shell.
- Editor area split into unrelated mini-apps.
- Cards as main workbench layout.
- Nested card grids.
- Secondary side bar with independent navigation tree.
- Panel used as primary object editor.
- Commands shown in UI but missing from command registry.
- Backend mutation directly from renderer code.
