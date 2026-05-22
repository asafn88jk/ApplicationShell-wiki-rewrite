---
id: platform.frontend-shell
kind: platform-spec
status: draft
dependsOn:
  - platform.app-shell
  - platform.contract-kernel
  - platform.command-runtime
compatibleWith:
  - platform.app-shell@0.1
owns:
  - frontend/app/**
  - frontend/shell/**
  - frontend/controls/**
  - frontend/generated/**
  - ApplicationShell/SemanticShell/05-frontend/frontend-shell/**
doesNotOwn:
  - contributions/**
  - backend/modules/**
reviewedAt: 2026-05-14
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec]]"
---

# Frontend Shell

## Purpose

Define the generic workbench shell regions, state model, approved surface types, renderer constraints, and shell-owned settings.

## Non-Goals

- It does not define feature-local layouts.
- It does not allow direct backend mutation from surfaces.
- It does not allow contribution-owned theme systems.
- It does not make custom renderers the default UI path.

## Owned Paths

```text
frontend/app/**
frontend/shell/**
frontend/controls/**
frontend/generated/**
ApplicationShell/SemanticShell/05-frontend/frontend-shell/**
```

## Dependencies

Allowed dependencies include React Query, generated contract bindings, approved controls, and `shadcn/resizable` for shell resizing. Contributions fill assigned shell regions through contracts.

## Contracts

The shell consumes contracts for activities, regions, surfaces, commands, graph renderers, editor language modules, table editors, modals, settings, completion providers, and events.

## Shell Regions

```text
Top Bar             global context, command center, compact status indicators
Activity Bar        narrow left rail with activity icons
Primary Side Bar    active activity navigation/view
Editor Area         main work surface
Secondary Side Bar  contextual inspector, optional
Panel               diagnostics, logs, results, preview, jobs
Overlay Host        modals, toasts, context menus
```

No dedicated status bar in v1. Compact status belongs on the right side of the Top Bar.

The shell owns layout and resizing. Contributions fill assigned regions; they do not create outer split layouts.

## One-Way Context Model

```text
Activity Bar -> activeActivity
Primary Side Bar -> activeSelection / activeEditorSurface
Editor Area -> activeSelection / draftState / commandCandidate / requestedPanel
Secondary Side Bar -> details for current editor + selection only
Panel -> output for active task/result/diagnostics/jobs
Top Bar -> global commands/search/status
```

Secondary Side Bar visibility:

```text
visible =
  userPinnedOpen
  OR hasInspectorFor(activeActivity, activeEditorSurface, activeSelection)
```

It hides when nothing matches and the user has not pinned it. It may auto-open on matching selection unless the user collapsed it for that activity.

## Hard UI Rules

- One surface has one responsibility.
- One explorer pane presents one hierarchy. It must not mix unrelated trees such as SQL schemas, connection profiles, jobs, diagnostics, sidecars, and runtime health into the same navigation tree.
- No feature-local shell layout.
- No workbench card grids or nested cards.
- No stale editor content. The Editor Area must match the active selection or show a declared empty/unsupported-selection state.
- No undeclared commands/buttons.
- No direct API calls from surfaces.
- No backend mutation except through declared commands.
- No local theme tokens.
- No custom toaster pipeline.
- No independent inspector navigation state.

## State

- React Query for server state.
- Shell store for active activity, selection, layout, and side-bar preferences.
- URL state for shareable activity/surface/selection.
- Local draft state inside generated surfaces for ephemeral edits.
- Backend-persisted working state for authored contracts and substantial model edits.
- Backend writes only through commands.

State labels must stay proportional to the user model. Do not introduce extra lifecycle ceremonies unless the domain contract requires those states as user-facing behavior. Passive technical metadata is allowed; extra lifecycle folders and approval concepts are not.

## Workbench Interaction Language

Operational workbenches use predictable panes rather than card-based page composition.

Allowed primary interaction structures:

- explorer tree
- table/list
- code editor
- graph canvas
- inspector
- panel
- dialog
- command menu
- toolbar
- context menu

Cards are allowed only for repeated item summaries, dialogs, or genuinely framed tools. They are not allowed as the main workbench layout, nested inside other cards, or as a substitute for panes, lists, tables, trees, editors, inspectors, or panels.

### Object Commands

Every object action is a declared command. Commands declare:

- command id
- target object types
- allowed invocation sources
- required selection shape
- disabled-state reason
- confirmation requirement when applicable
- result target, such as editor, inspector, panel, dialog, toast, or selection refresh

The shell may render the same object command in multiple places. A command available from a context menu must also have a predictable visible entry point when it is important for routine use.

### Context Menus And Toolbars

Right click is a shortcut, not the only path.

Context menus are allowed for selected objects, editor selections, graph nodes/edges, table rows/cells, and panel rows. Matching visible icon buttons must appear in the upper part of the relevant pane or editor surface for routine commands.

Examples:

- Explorer object command: context menu plus explorer header/object-row toolbar when selected.
- Editor command: context menu plus editor top toolbar icon.
- Table row command: context menu plus table toolbar or row action cell.
- Graph node command: context menu plus graph toolbar or selected-node toolbar.

Commands that are destructive, rarely used, or unsafe may live behind an overflow menu, but still require declared command metadata and disabled-state handling.

### Editor Area

The Editor Area is selection-following.

Allowed states:

- no active selection: declared empty state
- selected object has primary editor: render that editor
- selected object has read-only details only: render declared read-only editor/details surface
- selected object is unsupported by the current activity: render declared unsupported-selection state

The Editor Area must not keep showing a previously selected object after the active selection changes.

### Inspector

The Secondary Side Bar inspector is selection-scoped. It shows details, fields, diagnostics, references, dependencies, and contextual commands for the current editor and active selection only.

Inspector context is resolved from the active selection path:

- object context when an object is selected and no child focus exists
- child context when a field, column, edge, editor range, table row, or other declared child target is focused

Child context must identify its parent object. Clearing child focus returns the inspector to object context. Selecting a different object clears stale child context.

The inspector must not contain an independent navigation tree, job list, connection list, or runtime health hierarchy.

### Panel

The Panel is for transient or task-oriented output:

- diagnostics
- validation results
- query results
- preview output
- logs
- progress and jobs
- health details

Panels are not primary navigation, not object editors, and not a place to mix unrelated hierarchies. Panel rows may include declared commands that target their associated object or task.

## Approved Surface Types

### Graph Surface

The graph surface is renderer-neutral. React Flow/Graphtool is the default adapter, not the metamodel.

Defines graph type, projection id, renderer id, node/edge/handle types, supported modes, gesture-to-command mappings, diagnostics target mapping, context menu and toolbar commands, and inspector bindings.

```text
gesture
  -> command candidate
  -> generated local hint
  -> backend verdict
  -> reproject
```

Frontend hints are interaction hints only. Backend/Jena gives the real verdict.

### Code Editor Surface

Generic CodeMirror-backed editor. SQL is a language module, not the surface type.

Defines language module, document target, validate/run/save/format commands, completion providers, diagnostics source, result panel target, editor toolbar commands, context menu commands, and empty/unsupported-selection states.

The reusable CodeMirror host and editor profile registry are defined by [[ApplicationShell/SemanticShell/05-frontend/editor-platform/spec|Editor Platform]].

### Table Editor Surface

Structured row/cell editor for model authoring.

Defines parent model, row model, row source path, columns, cell types, completion/picker providers, validate/preview/apply commands, and row/cell diagnostics.

Supported cell types:

```text
text
number
checkbox
select
autocomplete
picker
expression
code
readonly
status
command
```

### Custom Renderer

Allowed only when standard surfaces cannot express the need. It receives constrained props: data, selection, dimensions, command dispatcher, diagnostics. It cannot directly fetch, mutate backend state, define theme, create shell layout, or open arbitrary modals.

Custom renderer boundary:

- Allowed props: declared data source results, selection, dimensions, diagnostics, shell context, and command dispatcher.
- Allowed imports: React, approved controls, generated contract types, and declared renderer-local helpers.
- Forbidden imports: raw fetch clients, feature-local theme files, shell layout internals, direct stores outside the approved shell context, and arbitrary modal/toast hosts.
- Data access goes through generated data providers.
- Backend writes go through command dispatch.
- Renderer-specific helper code must stay inside the renderer package unless reused by multiple renderers.

## Shell Settings

Add a core Shell Settings dialog to centralize appearance and layout preferences.

Initial settings:

- Theme: system, light, dark
- Density: compact, comfortable
- Primary Side Bar default width
- Secondary Side Bar default width and auto-open behavior
- Panel default height
- Reduced motion

Settings are shell-owned. Contributions cannot add arbitrary CSS settings. Contribution settings must declare schema and section. Settings affect tokens, density, layout preferences, or registered provider behavior.

## Backend Contribution

None directly. Backend writes go through command contracts and command runtime.

## Frontend Contribution

The shell renders platform layout, region hosts, overlays, settings, approved controls, generated surfaces, and custom renderer hosts.

## Validation And Testing

Required tests:

- shell renders registered regions without module-specific layout
- direct fetches from generated/custom surfaces are lint failures
- undeclared command buttons are lint failures
- graph gestures require declared command mappings
- editor surfaces require validate/save behavior
- table editor columns require value paths
- custom renderers cannot import forbidden modules

## Generated Docs

Generate docs for shell regions, approved surface types, settings sections, renderer constraints, and selector/test-id catalog.

## Compatibility

Targets `platform.app-shell@0.1`.
## Greenfield JETv3 Integration Notes

- See [[ApplicationShell/SemanticShell/03-architecture/graph-projection-runtime]] for the current ApplicationShell greenfield integration boundary.
