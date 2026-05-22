# UI Primitives

## Purpose

List reusable controls to mock in Excalidraw and later implement consistently.

## Initial Set

- Button
- IconButton
- Toolbar
- SplitPane
- TabBar
- Tree
- List
- Table
- InspectorSection
- PanelTab
- StatusBadge
- CommandMenu
- ContextMenu
- Dialog
- Toast
- EmptyState

## Mocking Rule

Each reusable primitive should get an Excalidraw mock before detailed implementation.

Mock should show:

- default state;
- selected/focused state when useful;
- disabled state when useful;
- compact form when used in dense shell areas.

## Design Rule

Keep primitives plain. Product-specific controls belong in product specs, not shell core.

## shadcn Direction

Use shadcn-style local wrappers backed by Radix where useful.

See [[ApplicationShell/05-frontend/shadcn-primitives.md]].
