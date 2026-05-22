---
id: leumitdb-current-activity-model
status: structured
kind: index
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout.md
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout.md
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout.md
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout.md
testingDeps:
  - ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md
---

# LeumitDB Current Activity Model

## Purpose

Reader index for the current LeumitDB activity model.

This note is not a replacement for the activity layout specs. It states the current navigation and editor assumptions so readers do not infer extra activities or hidden tree nodes.

## Shared Shell Rules

- ActivityBar selects one activity.
- ExplorerPane shows that activity's hierarchical CRUD tree.
- EditorArea opens the editor for the selected tree node.
- A node type may expose editor variants, such as form, table, graph, code, or preview.
- Changing the editor variant changes the editor surface and its SecondaryEditor.
- SecondaryEditor is contextual to the current editor variant and secondary selection.
- Panel holds command output, progress, logs, previews, and query results.
- OverlayHost is for modal settings or blocking operation windows.
- Settings are not explorer nodes.

## Connections Activity

Primary layout: [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]].

Tree responsibility:

- connection profile folders when needed for organization;
- connection profile nodes.

Editor responsibility:

- profile form fields: name, host, default schema, TLS enabled, IBM i username, IBM i password;
- profile commands: save, test, connect, disconnect, delete;
- connect sets the active runtime connection for the logged-in user session;
- failed test/connect details appear in Panel or blocking operation window, depending on command duration.

Not here:

- metadata import controls;
- catalog object editing;
- VDB authoring.

## Metadata Catalog Activity

Primary layout: [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]].

Tree responsibility:

- global metadata set;
- named metadata sets for organization;
- optional one-level UI schema namespaces under a set;
- imported table/view objects as references into the global metadata pool.

Editor responsibility:

- metadata set editor contains input SQL names as set properties, not tree nodes;
- table editor shows columns, key tuples, and contextual relationship controls;
- graph editor is for area presentation and arrangement;
- table editor is required for wide records and filtering;
- import and refresh use the active runtime connection.

Relationship rule:

- L0 relationships are global over the metadata pool;
- they are shown only in contextual object editors, not as a displayed relationship set.

Not here:

- connection credential editing;
- VDB L1/L2/L3 authoring.

## Virtual Databases Activity

Primary layout: [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]].

Tree responsibility:

- virtual database nodes;
- schema namespace folders for organization;
- L1 mapping nodes;
- L2 augmented objects;
- L3 saved queries.

Editor responsibility:

- L1 maps global L0 metadata into Calcite-facing structures;
- L1 is usable in UI but not exposed through Avatica;
- L2 and L3 are already Calcite-side authoring objects;
- table editors are required for wide mappings and filtering;
- graph editors are for area arrangement and presentation;
- preview execution writes result tables to Panel and is capped at 200 rows;
- field range discovery uses Panel and applies only to non-text fields.

Not here:

- raw IBM i connection profile credentials;
- global metadata import source editing.

## Function Packs Activity

Primary layout: [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]].

Tree responsibility:

- function pack folders;
- function pack nodes;
- function source file nodes when a pack has multiple sources.

Editor responsibility:

- CodeMirror 6 code surface;
- reusable shell code editor base;
- LeumitDB contributes function-pack-specific validation and backend commands;
- Java authoring support is reusable for future products, not hardwired into LeumitDB UI primitives.

## Management Activity

Primary layout: [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]].

Tree responsibility:

- Runtime group with server instance and Avatica/JDBC connection details;
- Saved state group with saved-state restore/delete surfaces.

Editor responsibility:

- server status;
- published VDB list;
- JDBC URL examples that reference connection profile names;
- saved state and restore controls where specified.

Not here:

- authoring metadata or VDB structures;
- profile password editing beyond references to existing connection profiles;
- user management. User Management is first-class SemanticShell TopBar/OverlayHost UI, not a LeumitDB activity or explorer node.


## Complete UI component specification — 2026-05-20

Component applicability: support spec / not a rendered component.

Applicability: N/A for direct rendered UI component specification.

### Component identity

| Item | Value |
|---|---|
| Component name | N/A — support specification |
| Component type | `support spec` |
| Atomic Design level | system |
| Owner/status | LeumitDB / follows this note frontmatter |
| Reason | This note is an index and navigation model summary. It defines assumptions for activities and editor responsibilities but does not render a component by itself. |
| Consuming rendered component specs | See list below. |

Consuming rendered component specs:

- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/management-screens]]

### Reachability and shell placement

N/A: this support note has no route, ActivityBar entry, ExplorerPane node, EditorArea surface id, SecondarySideBar behavior, Panel behavior, OverlayHost behavior, session prerequisite, role visibility, unauthenticated behavior, or unauthorized behavior of its own. The consuming rendered component specs listed above own those details.

### Wireframe

N/A: this support note does not render visible UI. Wireframes are required in the consuming rendered component specs.

### Visual anatomy

N/A: this support note does not define visible slots, labels, icons, toolbar groups, validation regions, progress regions, or status regions. Those are owned by consuming rendered component specs.

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no behavior-bearing controls. | N/A | N/A | N/A | N/A | N/A |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered table, tree, or list. | N/A |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API |
|---|---|---|---|---|---|---|
| N/A | N/A | N/A | N/A | N/A | This support note introduces no rendered overlay, menu, or popover. | N/A |

### State ownership

N/A for direct rendered state. Any local component state, shell store state, server cache state, backend-saved state, operation/progress state, generated DTO state, or third-party runtime state is owned by the consuming rendered component specs and their implementations. This note may name support assumptions only.

### Command/API map

N/A for direct user or lifecycle actions. This support note may reference command ids or contracts, but consuming rendered component specs must map every visible action to a command/API.

### Validation and security

N/A for direct runtime validation. SHACL/Jena applicability is N/A here unless a consuming semantic model component explicitly invokes it. Permission, CSRF/session, error-code mapping, and no-secret logging requirements must be proven in the consuming rendered component specs.

### Accessibility

N/A for direct ARIA, keyboard, focus, contrast, or reduced-motion behavior because no UI is rendered here. Consuming rendered component specs must define accessibility requirements.

### Design tokens and styling

N/A for direct styling because no UI is rendered here. Consuming rendered component specs must use SemanticShell primitives/tokens and define spacing, typography, color, border/radius/elevation, density, focus, error, and responsive behavior.

### Generated files and dependency links

No generated target is consumed by this index note. Any generated dependency belongs to the concrete activity/component spec that consumes the model.

### Acceptance criteria

- [ ] This note remains support-only and does not authorize standalone visible controls, routes, forms, dialogs, menus, tables, or panels.
- [ ] Every implementation packet that uses this note also cites at least one consuming rendered component spec with a complete UI component specification.
- [ ] Any generated dependency or contract dependency referenced here is linked through the owning generated-files manifest or consuming component manifest.

### Verification steps

Review that the activity list here matches the concrete activity-layout specs and E2E screen model; no UI controls are added in this index.
