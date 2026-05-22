# Explorer-Centered Model

## Purpose

Define the main workbench model.

## Model

Explorer is the center of gravity.

```text
Explorer tree node
→ primary selection
→ editor surface for that node class
→ optional secondary selection inside editor
→ secondary side bar for secondary selection
```

## Explorer

Explorer is always a hierarchical tree of CRUD-able items.

Explorer is not:

- settings;
- jobs;
- diagnostics;
- mixed dashboard;
- random navigation list.

## Primary Selection

Primary selection is the selected explorer node.

It determines:

- editor surface;
- primary command set;
- explorer context menu;
- editor toolbar commands.

## Editor Surface

Editor surface renders selected node.

Approved surface types include:

- graph editor surface;
- code editor surface;
- table editor surface;
- form/details editor surface.

A graph is an editor surface type. It is not an activity and not an explorer node.

## Secondary Selection

Secondary selection is selected item inside the editor surface.

Examples:

- graph node, edge, or handle;
- code range or diagnostic;
- table row or cell;
- form field or validation issue.

Secondary selection drives the secondary side bar.

Changing primary selection clears secondary selection.

## Commands

Each node class has contextual commands.

The same primary command ids appear in:

- explorer node right-click menu;
- upper editor toolbar.

Right-click is shortcut. Toolbar is visible path.
See [[ApplicationShell/05-frontend/editor-surfaces.md]].
