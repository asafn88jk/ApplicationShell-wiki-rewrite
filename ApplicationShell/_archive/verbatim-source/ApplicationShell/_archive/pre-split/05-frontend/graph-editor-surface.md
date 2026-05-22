# Graph Editor Surface

## Purpose

Render and edit graph-shaped data for a selected explorer node.

Graph is an editor surface type. It is not an activity and not an explorer node.

## Use For

- relationship editing;
- dependency visualization;
- model structure editing;
- node/edge inspection.

## Secondary Selection

Supported secondary selections may include:

- graph node;
- graph edge;
- graph handle;
- graph canvas selection.

Secondary selection drives secondary side bar.

## Commands

Graph gestures create command requests or local draft changes.

Examples:

- add node;
- connect nodes;
- delete edge;
- move item;
- open details.

## Rules

- Graph data comes from selected explorer node.
- Graph toolbar uses declared command ids.
- Context menus use declared command ids.
- Read-only graph elements must not pretend to be editable.
- Layout/viewport state may be local UI state.
- Model changes go through commands.
