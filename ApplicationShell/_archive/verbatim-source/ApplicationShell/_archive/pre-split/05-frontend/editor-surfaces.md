# Editor Surfaces

## Purpose

Define editor surface types used inside Editor Area.

Editor surface is chosen by selected explorer node class.

```text
Explorer node
→ node class
→ editor surface type
→ secondary selection kinds
→ secondary side bar
```

## Surface Types

Initial approved surface types:

- graph editor surface;
- code editor surface;
- table editor surface;
- form/details editor surface.

Surface type is not activity type.

## Common Surface Contract

Every editor surface declares:

- surface type;
- node kinds it supports;
- data loader;
- primary toolbar command ids;
- secondary selection kinds;
- validation target mappings;
- empty state;
- unsupported state.

## Common Rules

- Editor follows primary selection.
- Editor never keeps stale node content after primary selection changes.
- Editor toolbar shows primary node commands.
- Editor may produce secondary selection.
- Editor does not create its own outer shell.
- Editor does not directly change saved data; it calls commands.
- Editor can keep local draft state for unsaved field edits.
