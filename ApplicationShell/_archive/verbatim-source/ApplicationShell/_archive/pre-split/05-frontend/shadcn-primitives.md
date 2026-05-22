# shadcn Primitives

## Purpose

Define UI primitive direction.

ApplicationShell uses shadcn-style primitives backed by Radix where useful.

## Initial Primitive Groups

- button;
- dialog;
- dropdown menu;
- context menu;
- select;
- tabs;
- tooltip;
- checkbox;
- scroll area;
- separator;
- resizable/split panes if adopted.

## Rules

- Import package primitives only through local shell UI wrappers.
- Shared primitives live in one UI package/folder.
- Feature surfaces use shared primitives, not raw package imports unless allowed.
- Styling flows through central theme and shared variants.
- Keep primitives boring and composable.
