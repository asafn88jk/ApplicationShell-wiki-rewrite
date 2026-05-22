---
id: leumitdb-shell-contribution-ui-descriptions
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/shell-frame.md
  - ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md
  - ApplicationShell/SemanticShell/05-frontend/shell-components.md
  - ApplicationShell/SemanticShell/05-frontend/components/editor-area.md
  - ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar.md
  - ApplicationShell/LeumitDB/04-contracts/node-classes.md
  - ApplicationShell/LeumitDB/04-contracts/surface-bindings.md
  - ApplicationShell/LeumitDB/04-contracts/ui-bindings.md
testingDeps:
  - SemanticShell shell components implemented
  - LeumitDB frontend running
  - LeumitDB backend API running
  - no-mock E2E fixture data available
---

# Shell Contribution UI Descriptions

This spec gives concrete UI descriptions for LeumitDB shell contributions. It is a companion to the activity layout specs and contract packs.

Design goal: dense IDE-like workbench. The shell is not a dashboard. EditorArea is the main work surface. ExplorerPane is a tree of CRUD-able domain objects. SecondarySideBar is the active editor variant's inspector.

LeumitDB consumes [[ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract|Workbench Visual Contract]] for split-pane sizing, theme tokens, typography, compact control dimensions, icon names, selector conventions, and visual acceptance checks. Product UI descriptions below add domain-specific controls only.

Test selector rule: scripted UI tests use shell `data-testid` slots plus stable `data-command-id`, `data-surface-id`, and UUID-backed `data-node-id`; they do not select by labels, icons, CSS classes, or layout. Command identity always lives in `data-command-id`.

Identity rule: persisted domain records use UUID identities and UUID references. SQL names, column names, labels, and types are display/import attributes. UI node/table/graph ids are projections over UUID-backed records. Runtime/compiled artifacts may denormalize generated names for Calcite, Avatica, JDBC metadata, runtime messages, and logs.

Negative rule: do not use SQL names as persisted ids, do not repeat names/types on saved relationship records, do not display an FK set as a user-facing object, and do not make metadata set membership own relationships.

## Shared shell frame

Desktop targets: `1440 x 960` and `1920 x 1080`.

Sizing follows the Workbench Visual Contract:

```text
TopBar: 48px compact, 56px regular
ActivityBar: 48px wide
ExplorerPane: clamp(240px, 20%, 340px), resizable
EditorArea: fills remaining width, minimum 480px
SecondarySideBar: clamp(300px, 25%, 420px), resizable, closable
Panel: bottom, 40px collapsed, 280px expanded
OverlayHost: modal layer above all panes
```

Frame arrangement:

```text
┌──────────────────────────────────────────────────────────────────────────────┐
│ TopBar                                                                       │
├──────┬──────────────────────────┬──────────────────────────────┬────────────┤
│      │                          │                              │            │
│ 48px │ ExplorerPane 292px       │ EditorArea flexible          │ Secondary  │
│ rail │                          │                              │ 360px      │
│      │                          │                              │            │
├──────┴──────────────────────────┴──────────────────────────────┴────────────┤
│ Panel collapsed 40px: Output | Operation Logs                               │
└──────────────────────────────────────────────────────────────────────────────┘
```

TopBar content, left to right:

```text
LeumitDB
breadcrumb for current activity and selected node
active connection chip: Connected: PROD-AS400 · LEUMITAPP · TLS
active app user chip: avuser
command status dot
settings button
```

ActivityBar entries, top to bottom:

```text
Connections
Metadata Catalog
Virtual Databases
Function Packs
Management
settings button pinned at bottom
```

Settings is not an ExplorerPane node.

## Product control completeness defaults

Every behavior-bearing LeumitDB control uses this row shape:

| Region | Control | Shell primitive | Icon | Label | Tooltip | Command/event id | States | State owner | Selector | Acceptance check |
|---|---|---|---|---|---|---|---|---|---|---|
| EditorArea command bar | Save | Button | `Save` | Save | Save current record | product command id | enabled, disabled with reason, loading, error | command runtime and active surface draft | `data-testid="shell.command.button" data-command-id="<command-id>"` | disabled reason is inspectable; success updates owning surface |

Default disabled reasons:

- missing active connection;
- missing selection;
- validation errors;
- command already running;
- insufficient permission;
- unsupported surface binding.

Visual acceptance at 1440px and 1920px:

- no overlapping controls;
- no clipped primary command labels unless an icon-only fallback with tooltip is specified;
- no dead empty panels;
- no debug labels;
- table columns remain readable or truncate with tooltip;
- SecondarySideBar can close;
- Panel can collapse and expand without hiding primary action controls.

## Contribution: Connections activity

### Frame state

```text
ActivityBar selected: Connections
ExplorerPane selected node: PROD-AS400
EditorArea binding: connectionProfile.form
SecondarySideBar: none for profile editing in current scope
```

### ExplorerPane

Header:

```text
Connections
```

The header is intentionally clean. New profile is available from the root/context menu and from the empty/root editor surface, not as a permanent header button. No refresh button is shown because connection profiles are saved user records, not refreshable IBM i metadata.

Tree rows:

```text
● PROD-AS400
○ DEV-AS400
● QA-AS400
```

Row rendering:

```text
left status dot only: green connected, red failed test/connect, gray saved but not connected
primary text only: profile name
no secondary host/schema/TLS text
no right status badge
```

Clean tree rule: explorer rows identify the CRUD-able item only. Operational details such as host, default schema, TLS, test state, active state, and last result belong in the editor surface, not in the tree.

Context menu for a profile row:

```text
Test connection
Connect
Disconnect
Rename
Delete
```

Control table:

| Region | Control | Shell primitive | Icon | Label | Tooltip | Command/event id | States | State owner | Selector | Acceptance check |
|---|---|---|---|---|---|---|---|---|---|---|
| ActivityBar | Connections | IconButton | `Cable` | none | Connections | `activateActivity.connections` | selected, unselected, focus | shell store active activity | `data-testid="shell.activity.button" data-activity-id="connections"` | Activates Connections and updates ExplorerPane |
| ExplorerPane context menu | Test connection | MenuItem | `Activity` | Test connection | Test selected profile | `leumitdb.connections.testConnection` | disabled when no profile selected, loading in OperationDialog | command runtime | `data-testid="shell.command.button" data-command-id="leumitdb.connections.testConnection"` | Opens OperationDialog and never logs password |
| ExplorerPane context menu | Connect | MenuItem | `Plug` | Connect | Connect selected profile | `leumitdb.connections.connect` | disabled when already active or no profile selected | command runtime and backend session state | `data-testid="shell.command.button" data-command-id="leumitdb.connections.connect"` | Active connection chip updates on success |
| ExplorerPane context menu | Disconnect | MenuItem | `Unplug` | Disconnect | Disconnect active profile | `leumitdb.connections.disconnect` | disabled when profile is not active | command runtime and backend session state | `data-testid="shell.command.button" data-command-id="leumitdb.connections.disconnect"` | Runtime section shows disconnected state |

### EditorArea: `connectionProfile.form`

Header:

```text
PROD-AS400
Connection profile · active runtime connection · last connected 2026-05-18 21:36
```

Command bar:

```text
[Save]
[Test connection]
[Connect disabled: already active]
[Disconnect]
[Delete]
```

Command bar controls:

| Region | Control | Shell primitive | Icon | Label | Tooltip | Command/event id | States | State owner | Selector | Acceptance check |
|---|---|---|---|---|---|---|---|---|---|---|
| EditorArea command bar | Save | Button | `Save` | Save | Save profile changes | `leumitdb.connections.saveProfile` | disabled when draft is clean or invalid, loading while saving | surface draft and command runtime | `data-testid="shell.command.button" data-command-id="leumitdb.connections.saveProfile"` | Inline validation clears after successful save |
| EditorArea command bar | Test connection | Button | `Activity` | Test connection | Test IBM i connection without activating | `leumitdb.connections.testConnection` | disabled when required fields invalid, loading in OperationDialog | form validation and command runtime | `data-testid="shell.command.button" data-command-id="leumitdb.connections.testConnection"` | Runtime section records last test result |
| EditorArea command bar | Connect | Button | `Plug` | Connect | Activate this profile | `leumitdb.connections.connect` | disabled when already active, invalid, or command running | backend session state and command runtime | `data-testid="shell.command.button" data-command-id="leumitdb.connections.connect"` | TopBar active connection chip updates |
| EditorArea command bar | Disconnect | Button | `Unplug` | Disconnect | End active runtime connection | `leumitdb.connections.disconnect` | disabled when not active | backend session state and command runtime | `data-testid="shell.command.button" data-command-id="leumitdb.connections.disconnect"` | Runtime section shows disconnected state |
| EditorArea command bar | Delete | Button | `Trash2` | Delete | Delete profile | `leumitdb.connections.deleteProfile` | disabled when command running, confirms before destructive action | command runtime | `data-testid="shell.command.button" data-command-id="leumitdb.connections.deleteProfile"` | Confirm dialog appears before deletion |

Form layout: two-column form with section dividers.

```text
Profile
  Name*                [PROD-AS400]
  Host*                [prod-as400.local]
  Default schema*      [CLAIMS]
  TLS enabled          [checked]

IBM i credentials
  Username*            [LEUMITAPP]
  Password*            [••••••••••] [Change]
  Password status      stored encrypted

Runtime
  Active status        Connected
  JDBC port            9471 derived from TLS enabled
  Last test            Success · 324 ms · 2026-05-18 21:36
```

Blocking issue placements:

```text
Name missing -> inline message under Name
Host missing -> inline message under Host
Default schema missing -> inline message under Default schema
Username missing -> inline message under Username
Password missing -> inline message under Password
Test failure -> OperationDialog terminal state and status block in Runtime section
```

### SecondarySideBar for `connectionProfile.form`

No SecondarySideBar is shown for connection profile editing in current scope.

Field help and inline field messages stay inline inside `connectionProfile.form`. Connection test/connect/disconnect details use OperationDialog while running and the Runtime section after completion.

### OverlayHost: connection operation dialog

OperationDialog for test/connect/disconnect:

```text
Title: Connecting to PROD-AS400
Subtitle: prod-as400.local · CLAIMS · TLS
Progress: indeterminate while opening socket, then phase list
Log area: monospace, append-only
Close button: disabled while running, enabled after terminal state
Cancel button: available only when backend operation supports cancel
```

## Contribution: Metadata Catalog activity

### Frame state

```text
ActivityBar selected: Metadata Catalog
ExplorerPane selected node: Claims L0
EditorArea binding: metadataSet.editorSet
Default variant: metadataSet.graph
Alternate variants: metadataSet.objectsTable
SecondarySideBar: variant-specific inspector
```

### ExplorerPane

Header:

```text
Metadata Catalog
```

The header is intentionally clean. New set, import, and refresh commands live in the selected node context menu or editor command bar.

Tree rows:

```text
▾ Global Metadata Set
▾ Claims L0
  ▾ Schema: claims
    🔵 LDBFIX.CUSTPF
    🟠 LDBFIX.CUSTCITY
    🟠 LDBFIX.ORDCUSTJ
    🔵 LDBFIX.SQL_ORDER
    🟠 LDBFIX.ACTIVE_CUSTOMER_VIEW
  ▾ Schema: reference
    🔵 LDBFIX.SQL_CUSTOMER
```

Row rendering:

```text
icon: table/view only
primary text: SQL name or schema namespace name
no right-side count/status/source-type columns
```

Rules:

```text
input SQL names do not render as tree nodes
IX/index/access path objects do not render as tree nodes
Schema grouping is one level deep
same object can appear in multiple sets as the same global object
connections do not render in this tree
```

Context menu:

```text
metadataSet: Rename, Add input SQL name, Import metadata, Refresh metadata, New namespace, Delete
schemaNamespace: Rename, Delete, Move selected objects here
importedTable: Refresh metadata, Assign namespace, Add relationship, Reveal in graph
importedView: Refresh metadata, Assign namespace, Reveal in graph
```

### `metadataSet.editorSet` shared header

Header:

```text
Claims L0
Tables: 12 · Views: 6 · Last refresh 2026-05-18 21:42
```

Do not repeat the active connection here; TopBar owns the active connection chip.

Blocking issue banner, when present:

```text
Cannot import metadata
No active connection selected. Connect a profile in Connections first.
```

Command bar:

```text
[Add input SQL name]
[Import metadata]
[Refresh metadata]
[New namespace]
[Reveal in graph]
[Add relationship]
```

Command bar controls:

| Region | Control | Shell primitive | Icon | Label | Tooltip | Command/event id | States | State owner | Selector | Acceptance check |
|---|---|---|---|---|---|---|---|---|---|---|
| EditorArea command bar | Add input SQL name | Button | `Plus` | Add input SQL name | Add SQL object name to import list | `leumitdb.metadata.addInputSqlName` | disabled when no metadata set selected | surface draft | `data-testid="shell.command.button" data-command-id="leumitdb.metadata.addInputSqlName"` | Input SQL name appears in editor properties, not ExplorerPane |
| EditorArea command bar | Import metadata | Button | `Download` | Import metadata | Import metadata for input SQL names | `importMetadata` | disabled when no active connection or no input names | command runtime and active connection | `data-testid="shell.command.button" data-command-id="leumitdb.metadata.importMetadata"` | OperationDialog shows progress and graph refreshes |
| EditorArea command bar | Refresh metadata | Button | `RefreshCw` | Refresh metadata | Refresh imported object metadata | `refreshMetadata` | disabled when no active connection or no imported objects | command runtime and active connection | `data-testid="shell.command.button" data-command-id="leumitdb.metadata.refreshMetadata"` | Objects table and graph update after success |
| EditorArea command bar | New namespace | Button | `FolderPlus` | New namespace | Create schema namespace grouping | `createSchemaNamespace` | disabled when no metadata set selected | surface draft | `data-testid="shell.command.button" data-command-id="leumitdb.metadata.newNamespace"` | Namespace row and graph group are created |
| EditorArea command bar | Reveal in graph | Button | `Maximize` | Reveal in graph | Reveal selected object in graph | `N/A shell variant action: revealInGraph` | disabled when selection has no graph node | shell selection | `data-testid="shell.command.button" data-command-id="leumitdb.metadata.revealInGraph"` | Variant switches to graph and focuses node |
| EditorArea command bar | Add relationship | Button | `GitBranchPlus` | Add relationship | Create relationship from selected object | `leumitdb.metadata.addRelationship` | disabled when selected object cannot own relationship | shell selection and validation | `data-testid="shell.command.button" data-command-id="leumitdb.metadata.addRelationship"` | Relationship editor opens with selected source |

Variant switcher:

```text
Graph | Objects
```

Changing the variant keeps the selected ExplorerPane node and replaces both EditorArea content and SecondarySideBar content.

### Variant: `metadataSet.graph`

Purpose: presentation, spatial grouping, relationship overview, quick edge creation.

Graph toolbar uses icons with tooltips:

```text
select, pan, fit, zoom out, zoom in, new namespace, arrange selected schema grouping
```

Graph toolbar controls:

| Region | Control | Shell primitive | Icon | Label | Tooltip | Command/event id | States | State owner | Selector | Acceptance check |
|---|---|---|---|---|---|---|---|---|---|---|
| Graph toolbar | Select | IconButton | `MousePointer2` | none | Select graph items | `none` | selected/unselected | graph runtime state | `data-testid="shell.graph.toolbar.select"` | Selection mode changes graph gesture behavior |
| Graph toolbar | Pan | IconButton | `Hand` | none | Pan canvas | `none` | selected/unselected | graph runtime state | `data-testid="shell.graph.toolbar.pan"` | Pan mode changes graph gesture behavior |
| Graph toolbar | Fit view | IconButton | `Maximize` | none | Fit graph to view | `semanticShell.graph.fitView` | disabled when graph is empty | graph runtime state | `data-testid="shell.command.button" data-command-id="semanticShell.graph.fitView"` | Graph viewport contains visible nodes |
| Graph toolbar | Zoom out | IconButton | `ZoomOut` | none | Zoom out | `semanticShell.graph.zoomOut` | disabled at min zoom | graph runtime state | `data-testid="shell.command.button" data-command-id="semanticShell.graph.zoomOut"` | Viewport zoom decreases |
| Graph toolbar | Zoom in | IconButton | `ZoomIn` | none | Zoom in | `semanticShell.graph.zoomIn` | disabled at max zoom | graph runtime state | `data-testid="shell.command.button" data-command-id="semanticShell.graph.zoomIn"` | Viewport zoom increases |
| Graph toolbar | New namespace | IconButton | `FolderPlus` | none | New namespace | `createSchemaNamespace` | disabled when no metadata set selected | shell selection | `data-testid="shell.command.button" data-command-id="leumitdb.metadata.newNamespace"` | Namespace group is created |
| Graph toolbar | Arrange selected schema | IconButton | `LayoutGrid` | none | Arrange selected schema | `BLOCKED: declare arrangeSchema command or graph layout change` | disabled when no schema group selected | graph selection | `data-testid="shell.command.button" data-command-id="leumitdb.metadata.arrangeSchema"` | Selected schema group layout updates |

Add input SQL name, import metadata, and refresh metadata remain in the metadata set command bar or context menu, not in the graph toolbar.

Canvas content:

```text
Schema grouping node: claims
  table node: LDBFIX.CUSTPF
  view node: LDBFIX.CUSTCITY
  view node: LDBFIX.ORDCUSTJ
  table node: LDBFIX.SQL_ORDER

Schema grouping node: reference
  table node: LDBFIX.SQL_CUSTOMER
  view node: LDBFIX.ACTIVE_CUSTOMER_VIEW

relationship edges between table/view nodes
```

Graph node label format:

```text
primary: SQL name, for example LDBFIX.CUSTPF
icon/color: table or view
no source-type text
no badges
```

Graph edge label format:

```text
no default edge label
selected edge opens Relationship Inspector
```

SecondarySideBar for graph:

```text
schema namespace selected -> schema grouping name and arrange command
metadata object node selected -> Object Inspector
relationship edge selected -> Relationship Inspector
background selected -> metadata set properties and input SQL names
```

Object Inspector fields:

```text
SQL name
Kind: table/view
Description
Columns preview: key fields first, then first ordered columns up to 12, then "...n more"
Key tuples summary
Relationships involving this object
Commands: Reveal in graph, Assign namespace, Add relationship, Refresh metadata
```

### Variant: `metadataSet.objectsTable`

Purpose: dense object search and inspection, especially wide records where graph is not enough.

Filter row:

```text
Search SQL name or description: [ CUST ]
Kind: [All tables/views]
Namespace: [claims]
Column search: [ CITY ]
```

Main table columns:

```text
□
icon + SQL name
Description
Namespace
row menu
```

Rows:

```text
□ 🔵 LDBFIX.CUSTPF                 Customer physical file              claims     ⋯
□ 🟠 LDBFIX.CUSTCITY               Customer by city logical view       claims     ⋯
□ 🟠 LDBFIX.ORDCUSTJ               Order/customer join view            claims     ⋯
□ 🔵 LDBFIX.SQL_CUSTOMER           Customer table                      reference  ⋯
□ 🔵 LDBFIX.SQL_ORDER              Order table                         claims     ⋯
□ 🟠 LDBFIX.ACTIVE_CUSTOMER_VIEW   Active customers view               reference  ⋯
```

Selected row example:

```text
selected row: LDBFIX.CUSTPF
selected cell: SQL name
row background: subtle active blue
```

Footer:

```text
6 shown · 1 selected · Enter inspects · Shift+F10 opens row commands
```

Row context menu:

```text
Reveal in graph
Assign namespace
Add relationship
Refresh metadata
Copy SQL name
```

SecondarySideBar for selected `LDBFIX.CUSTPF`:

```text
Object Inspector
LDBFIX.CUSTPF
Table · claims

Summary
  SQL name: LDBFIX.CUSTPF
  Description: Customer physical file
  Kind: Table
  Global object id: 8f456b7a-b0a1-4a79-a2fb-8c2f2e90b101
  Member of sets: Global Metadata Set, Claims L0

Columns preview
  key: CUSTNO
  1 | CUSTNO   | DECIMAL(9,0) | native: A 9,0
  2 | CUSTNAME | CHAR(40)     | native: A 40
  3 | CITY     | CHAR(30)     | native: A 30
  4 | STATUS   | CHAR(1)      | native: A 1

Key tuples
  CUSTIX1: CITY, CUSTNO
  Unique: no

Relationships
  none

Commands
  [Reveal in graph]
  [Assign namespace]
  [Add relationship]
  [Refresh metadata]
```

### Form: `importedTable.form`

Header example:

```text
LDBFIX.SQL_CUSTOMER
Imported table · reference
```

Blocking issue banner, when present:

```text
Cannot save relationship
Target column was deleted. Pick another target column.
```

Sections:

```text
Summary
  SQL name, kind, description, imported from input SQL name, imported at, last refreshed, member of sets, namespace

Columns table
  #, Column, SQL-visible type, Nullable, Description, Key marker

Key tuples table
  Provider, Tuple, Usable prefixes, Unique

Relationships table
  Source column(s), Target table, Target column(s), Cardinality, row menu
```

Columns table example:

```text
# | Column      | SQL-visible type | Nullable | Description       | Key
1 | CUSTOMER_ID | INTEGER          | no       | Customer id       | PK
2 | NAME        | VARCHAR(80)      | yes      | Customer name     |
3 | STATUS      | CHAR(1)          | yes      | Customer status   |
```

For non-SQL-native imported objects, native/old type notation may appear as a small second line inside the SQL-visible type cell:

```text
CUSTNO      DECIMAL(9,0)
            native: A 9,0
```

Key tuples example:

```text
PK_SQL_CUSTOMER: CUSTOMER_ID
CUSTIX1: CITY, CUSTNO
  usable prefixes: CITY; CITY, CUSTNO
  unique: no
```

Relationships example:

```text
Source column(s)        Target table              Target column(s)       Cardinality
CUSTOMER_ID             LDBFIX.SQL_CUSTOMER       CUSTOMER_ID            many-to-one
MEMBER_ID, PLAN_ID      BILLING.MEMBERS           MEMBER_ID, PLAN_ID     many-to-one
```

Relationship editor inside `importedTable.form`:

```text
Relationship section header
  [Add relationship]
  [Delete selected]

Selected relationship detail
  Source columns       [CUSTOMER_ID]
  Target table search  [SQL_CUSTOMER]
  Target columns       [CUSTOMER_ID]
  Cardinality          [many-to-one]

Column mappings
  CUSTOMER_ID -> CUSTOMER_ID

Buttons
  [Add mapping]
  [Remove mapping]
  [Save relationship]
```

Validation runs on save attempt. There is no separate Validate button in this editor.

Command bar:

```text
[Refresh metadata]
[Assign namespace]
[Add relationship]
[Reveal in set]
```

### Form: `importedView.form`

Header example:

```text
LDBFIX.ACTIVE_CUSTOMER_VIEW
Imported view · reference
```

Sections mirror table details where applicable:

```text
Summary
  SQL name, kind, description, imported from input SQL name, imported at, last refreshed, member of sets, namespace

Columns table
  #, Column, SQL-visible type, Nullable, Description

Dependencies table
  Dependency table/view, dependency kind, import status

Key tuples table
  shown only when imported metadata provides usable key tuples

Relationships table
  shown only for relationships involving this view
```

Command bar:

```text
[Refresh metadata]
[Assign namespace]
[Reveal in set]
```

## Contribution: Virtual Databases activity

### Frame state

```text
ActivityBar selected: Virtual Databases
ExplorerPane selected node: l2Object CLAIMS_ENRICHED
EditorArea binding: l2Object.editorSet
Default variant: l2Object.fieldsTable
Alternate variants: l2Object.graph, l2Object.sql, l2Object.preview
SecondarySideBar: variant-specific inspector
Panel: Preview Results or Field Ranges when explicitly opened
```

### ExplorerPane

Header:

```text
Virtual Databases
```

Tree rows:

```text
▾ My VDBs
  ▾ claims-prod
    ▾ L1 Mappings
      🔵 CLAIMS
      🔵 MEMBERS
    ▾ Augmented Schemas
      ▾ BILLING
        🟣 CLAIMS_ENRICHED
        🟠 CLAIM_SUMMARY
```

Row rendering:

```text
primary text only
icon/color carries L1/L2/L3 and table/view/query kind
no right-side status/count/type columns
```

Rules:

```text
connections do not render in this tree
settings do not render in this tree
global metadata set is consumed through commands and pickers
L1 is visible for UI authoring but not exposed through Avatica
L2/L3 live under one-level schema namespaces
relationships and mappings are edited from editor surfaces, not tree nodes
```

Context menu:

```text
virtualDatabase: Rename, Compile, Publish, Save state, Delete
l1Object: Open fields, Preview 200, Discover ranges, Delete mapping
vdbSchemaNamespace: Rename, New L2 object, New L3 saved query, Delete
l2Object: Open fields, Open graph, Open SQL, Preview 200, Delete
l3SavedQuery: Open SQL, Preview 200, Delete
```

Deleting a virtual database requires login re-authentication before dispatching the delete command.

### `virtualDatabase.form`

Header:

```text
claims-prod
Virtual database · not published
```

Blocking issue banner, when present:

```text
Cannot publish
Compile failed. Open the current editor issue and save again.
```

Command bar:

```text
[Compile]
[Publish]
[Save state]
[Restore state]
```

Sections:

```text
Identity
  Name*                 [claims-prod]
  Description           [Claims model for reporting]

L1 mappings (UI only)
  Object, Source L0 SQL name, Fields, Range-ready fields
  CLAIMS, LDBFIX.SQL_CLAIM, 125, 8
  MEMBERS, LDBFIX.SQL_MEMBER, 81, 4

Augmented schemas (published after compile/publish)
  Schema namespace, L2 objects, L3 saved queries
  BILLING, 1, 1

Compile
  Last compile          2026-05-18 21:57
  Output model          claims-prod.model.json

Publish
  Avatica URL preview   disabled until publish
```

### `l1Object.editorSet` shared header

Header:

```text
CLAIMS
L1 mapping · source L0 object LDBFIX.SQL_CLAIM · not exposed in Avatica
```

Command bar:

```text
[Save mapping]
[Preview 200]
[Discover ranges]
[Delete mapping]
```

Variant switcher:

```text
Fields | Preview SQL
```

### Variant: `l1Object.fieldsTable`

Purpose: initial Calcite mapping over IBM i/L0 metadata. This is the main surface for wide records.

Filter row:

```text
Search field: [ MEMBER ]
Included: [All]
Type: [All]
Range status: [All]
```

Main table columns:

```text
□
Source column
Exposed field
SQL-visible type
IBM i notation
Nullable
Key tuple
Included
Transform
Enum/range status
row menu
```

Rows:

```text
□ CLM_ID       claim_id        DECIMAL(9,0)   (P 9,0)    no   PK(1)   yes  direct        ready       ⋯
□ MEMBER_ID    member_id       DECIMAL(9,0)   (P 9,0)    no   FK(1)   yes  direct        discovered  ⋯
□ PLAN_ID      plan_id         CHAR(4)        (A 4)      no   FK(2)   yes  direct        disabled    ⋯
□ FULLNM       full_name       VARCHAR(80)    (A 80)     yes  -       yes  trim(FULLNM)  disabled    ⋯
```

Editable cells:

```text
Exposed field
Included
Transform
```

Selected row example:

```text
selected row: CLAIMS / MEMBER_ID
selected cell: Exposed field
```

SecondarySideBar for selected `MEMBER_ID`:

```text
Field Inspector
MEMBER_ID → member_id

Source
  L0 object: LDBFIX.SQL_CLAIM
  SQL-visible type: DECIMAL(9,0)
  IBM i notation: (P 9,0)
  Nullable: no
  Key tuple: FK(1)

Mapping
  Exposed field: [member_id]
  Included: [checked]
  Transform: [direct]

Enum/range
  Status: discovered
  Distinct count: 12
  Min: 100001
  Max: 992231
  Sample values: 100001, 100212, 100444

Commands
  [Preview 200]
  [Discover range for selected field]
```

Text fields keep the enum/range area disabled:

```text
Text fields are not eligible for enum/range discovery.
```

### Variant: `l1Object.previewSql`

Purpose: read generated projection SQL before preview or use by L2/L3.

Code area:

```sql
select
  CLM_ID as claim_id,
  MEMBER_ID as member_id,
  PLAN_ID as plan_id,
  trim(FULLNM) as full_name
from LDBFIX.SQL_CLAIM
```

Command bar:

```text
[Copy SQL]
[Preview 200]
```

### `vdbSchemaNamespace.editorSet` shared header

Header:

```text
Schema namespace BILLING
Augmented schema · L2/L3 · exposed after publish
```

Command bar:

```text
[New L2 object]
[New L3 saved query]
[Preview selected 200]
[Compile]
[Publish]
```

Variant switcher:

```text
Objects | Fields | Graph
```

### Variant: `vdbSchemaNamespace.objectsTable`

Purpose: object list and object-level CRUD for the combined L2/L3 namespace.

Filter row:

```text
Search object: [ CLAIM ]
Layer: [All]
Kind: [All]
```

Table columns:

```text
□
Name
Layer
Kind
Inputs
Output fields
Published name
row menu
```

Rows:

```text
□ CLAIMS_ENRICHED    L2  table/view    CLAIMS, MEMBERS     42  BILLING.CLAIMS_ENRICHED  ⋯
□ CLAIM_SUMMARY      L3  saved query    CLAIMS_ENRICHED     12  BILLING.CLAIM_SUMMARY    ⋯
```

Row context menu:

```text
Open fields
Open graph
Open SQL
Preview 200
Delete
```

SecondarySideBar for object row:

```text
Object Inspector
CLAIMS_ENRICHED
Layer: L2
Kind: table/view
Inputs: CLAIMS, MEMBERS
Published name: BILLING.CLAIMS_ENRICHED
Commands: Open fields, Open graph, Open SQL, Preview 200, Delete
```

### Variant: `vdbSchemaNamespace.fieldsTable`

Purpose: dense field review across all L2/L3 objects in a namespace.

Filter row:

```text
Search object/field: [ CLAIM ]
Layer: [All]
Object: [All]
Type: [All]
```

Main table columns:

```text
□
Object
Layer
Field order
Output field
Input object
Input field/expression
SQL-visible type
Nullable
row menu
```

Rows:

```text
□ CLAIMS_ENRICHED  L2  1  claim_id       CLAIMS      claim_id       DECIMAL(9,0)  no   ⋯
□ CLAIMS_ENRICHED  L2  2  member_id      CLAIMS      member_id      DECIMAL(9,0)  no   ⋯
□ CLAIM_SUMMARY    L3  1  member_id      query       member_id      DECIMAL(9,0)  no   ⋯
□ CLAIM_SUMMARY    L3  2  claim_count    query       count(*)       BIGINT        no   ⋯
```

SecondarySideBar:

```text
selected field -> object, layer, expression/input, SQL-visible type, open owning object
```

### Variant: `vdbSchemaNamespace.graph`

Purpose: graph presentation and join/relationship review for L2/L3 objects.

Graph toolbar:

```text
[Select]
[Pan]
[Fit]
[Layout]
[Reveal selected object]
[Open fields]
[Preview selected 200]
```

Graph content:

```text
node: CLAIMS_ENRICHED (L2)
node: CLAIM_SUMMARY (L3)
edge: CLAIM_SUMMARY uses CLAIMS_ENRICHED
```

SecondarySideBar:

```text
node selected -> Object Inspector
edge selected -> Join/usage detail
background selected -> Namespace summary
```

### `l2Object.editorSet` shared header

Header:

```text
CLAIMS_ENRICHED
L2 object · namespace BILLING · exposed after publish
```

Command bar:

```text
[Save]
[Preview 200]
[Compile]
[Delete]
```

Variant switcher:

```text
Fields | Graph | SQL | Preview
```

### Variant: `l2Object.fieldsTable`

Purpose: primary editor for wide augmented objects.

Filter row:

```text
Search field/expression: [ member ]
Included: [All]
Input: [All]
```

Table columns:

```text
□
Output field
Input object
Input field/expression
SQL-visible type
IBM i notation
Nullable
Included
Transform/expression
row menu
```

Rows:

```text
□ claim_id       CLAIMS   claim_id            DECIMAL(9,0)  (P 9,0)  no   yes  direct       ⋯
□ member_id      CLAIMS   member_id           DECIMAL(9,0)  (P 9,0)  no   yes  direct       ⋯
□ member_name    MEMBERS  full_name           VARCHAR(80)   (A 80)   yes  yes  direct       ⋯
□ claim_bucket   expr     case when ... end    VARCHAR(12)   -        yes  yes  expression   ⋯
```

Command bar:

```text
[Add field]
[Delete selected]
[Preview 200]
[Open graph]
[Open SQL]
```

SecondarySideBar:

```text
selected field -> expression editor, input field refs, SQL-visible type, blocking issue when present
```

### Variant: `l2Object.graph`

Purpose: join and projection authoring over L1/L2 inputs.

Graph toolbar:

```text
[Add input]
[Create join]
[Set cardinality]
[Fit]
[Layout]
[Preview 200]
```

Graph content:

```text
input node: CLAIMS (L1)
input node: MEMBERS (L1)
join edge: CLAIMS.member_id -> MEMBERS.member_id
output node: CLAIMS_ENRICHED
```

SecondarySideBar:

```text
input node -> input object fields and remove command
join edge -> columns, cardinality, blocking issue when types do not match
output node -> projected fields summary
```

### Variant: `l2Object.sql`

Purpose: SQL-backed definition when the L2 object is authored by SQL.

Code area:

```sql
select
  c.claim_id,
  c.member_id,
  m.full_name as member_name
from L1.CLAIMS c
left join L1.MEMBERS m on m.member_id = c.member_id
```

Command bar:

```text
[Save]
[Format SQL]
[Compile]
[Preview 200]
```

Completion source: current L1/L2 model and published function packs.

### `l3SavedQuery.editorSet` shared header

Header:

```text
CLAIM_SUMMARY
L3 saved query · namespace BILLING · exposed after publish
```

Command bar:

```text
[Save]
[Preview 200]
[Compile]
[Delete]
```

Variant switcher:

```text
SQL | Preview
```

### Variant: `l3SavedQuery.sql`

Purpose: saved query authoring over L2/L3 objects.

Code area:

```sql
select
  member_id,
  count(*) as claim_count
from BILLING.CLAIMS_ENRICHED
group by member_id
```

Command bar:

```text
[Save]
[Format SQL]
[Compile]
[Preview 200]
```

Completion source: L2/L3 objects in the current virtual database and published function packs.

### Preview execution UI

Purpose: execute current L1/L2/L3 authoring result without publishing.

Rules:

```text
requires active runtime connection
always capped at 200 rows
results appear in Panel tab Preview Results
errors show editor-top blocking issue banner and Panel output
```

Panel tab:

```text
Preview Results
Preview capped at 200 rows · 173 returned

# | claim_id | member_id | member_name
1 | 100001   | 901       | Dana Cohen
2 | 100002   | 902       | Amir Levi
```

Preview uses the active runtime connection and never changes saved model state.

### Field enum/range discovery UI

Purpose: help L1 mappings discover enum/range candidates for non-text fields.

Rules:

```text
available only from l1Object.fieldsTable
requires one or more selected non-text fields
text fields are disabled
results appear in Panel tab Field Ranges
```

Panel tab:

```text
Field Ranges
Discovery complete · 3 fields · active profile PROD

Field      Type          Distinct  Min     Max     Sample values       Scanned rows/limit
MEMBER_ID  DECIMAL(9,0)  842       100001  992231  100001, 100212      10000/10000
PLAN_ID    INTEGER       12        1       12      1, 2, 3             10000/10000
```

## Contribution: Function Packs activity

### Frame state

```text
ActivityBar selected: Function Packs
ExplorerPane selected node: ClaimsFunctions.java
EditorArea binding: functionSource.code
SecondarySideBar: Java compile issue detail or exported function preview
```

Regular users do not see this activity. Published functions appear only through VDB SQL authoring support.

### ExplorerPane

Header:

```text
Function Packs
```

Tree rows:

```text
▾ claims-functions
  ClaimsFunctions.java
  ClaimDateFunctions.java
```

Row rendering:

```text
primary text only
icon carries function pack or Java source file kind
no status/count columns
```

Context menu:

```text
functionPack: Rename, Compile, Publish, Retire
functionSourceFile: Open source, Save
```

### `functionPack.form`

Header:

```text
claims-functions
Function pack · active version 3
```

Command bar:

```text
[Compile]
[Publish]
[Retire]
```

Sections:

```text
Identity
  Name*          [claims-functions]
  Display name   [Claims functions]

Published version
  Active version 3
  Published at   2026-05-19 18:40

Exported functions
  SQL name, args, return type, deterministic
```

Exported functions table example:

```text
SQL name          Args      Return type  Deterministic
LDB_CLAIM_YEAR    DATE      INTEGER      yes
LDB_PLAN_KEY      CHAR(4)   VARCHAR(12)  yes
```

### `functionSource.code`

Uses SemanticShell code editor host:

```text
languageId: java
completionProviderId: leumitdb.functionPack.java
issueProviderId: leumitdb.functionPack.java
commands: saveFunctionSource, compileFunctionPack
```

Header:

```text
ClaimsFunctions.java
Function source · claims-functions
```

Command bar:

```text
[Save]
[Compile]
```

Blocking issue banner, when present:

```text
Cannot publish function pack
Java compile failed. Fix the highlighted source issue and compile again.
```

Code area example:

```java
package functions;

public final class ClaimsFunctions {
  public static Integer claimYear(java.sql.Date claimDate) {
    return claimDate == null ? null : claimDate.toLocalDate().getYear();
  }
}
```

SecondarySideBar examples:

```text
selected code range -> compile issue detail
selected exported method -> SQL function preview
selected function row in form -> signature detail
```

Panel output is used for explicit compile result output only. There is no separate issue dashboard.

## Contribution: Management activity

### Frame state

```text
ActivityBar selected: Management
ExplorerPane selected node: Avatica server
EditorArea binding: serverInstance.form
SecondarySideBar: selected field detail or operation detail
```

### ExplorerPane

Header:

```text
Management
```

Tree rows:

```text
server Avatica server
saved state before-claims-change
saved state demo-clean
```

Runtime state and saved-state timestamps appear in the selected editor, not as tree status columns.

Context menu:

```text
serverInstance: Start server, Stop server, Activate compiled schema, Copy JDBC URL
savedState: Restore, Delete, Rename
```

### `serverInstance.form`

Header:

```text
Avatica server
Running · http://localhost:8765
```

Command bar:

```text
[Start disabled: already running]
[Stop]
[Activate compiled schema]
[Copy JDBC URL]
```

Sections:

```text
Server status
  Status: Running
  Host: localhost
  Port: 8765
  Started: 2026-05-18 21:58
  Active model: claims-prod

Published virtual database
  Virtual database: [claims-prod]
  Compiled model: claims-prod.model.json
  Compile status: OK

Avatica client login
  Username: [avuser]
  Password: [••••••••]

Connection profile for backend IBM i access
  Profile: [PROD-AS400]
  Active connection: Connected

JDBC URL preview
  jdbc:avatica:remote:url=http://localhost:8765;serialization=PROTOBUF;user=avuser;password=••••••••;connectionProfileName=PROD-AS400
  [Copy JDBC URL]

Last operation
  activateCompiledSchema succeeded · 2026-05-18 21:59
```

SecondarySideBar for JDBC URL field:

```text
JDBC URL Detail
Connection profile name selects the per-user IBM i profile used by the backend.
Client username/password authenticate the Avatica user.
IBM i username/password are stored on the selected connection profile and are not embedded in the URL.
```

### `savedState.form`

Header example:

```text
before-claims-change
Saved state · 2026-05-18 20:31
```

Sections:

```text
Summary
  Name: before-claims-change
  Created: 2026-05-18 20:31
  Contains: virtual databases, schemas, field mappings, relationships

Restore target
  Target app user: avuser
  Overwrite current draft: [checked]

Preview
  virtual databases: claims-prod
  metadata sets referenced: Global Metadata Set, Claims L0
```

Command bar:

```text
[Restore]
[Delete]
```

Restore confirmation dialog:

```text
Title: Restore saved state?
Body: Current draft changes will be replaced for this user.
Buttons: [Cancel] [Restore]
```

## Common table behavior

Every table variant must provide:

```text
sticky header
sortable column headers
resizable columns
column visibility menu
filter row above table
row checkbox selection
keyboard row navigation
selected row state
selected cell state when a cell is active
row context menu affordance at far right
footer with shown count and selected count
```

Table density:

```text
row height: 32px default
header height: 36px
filter row height: 48px
font: compact UI font, monospace only for SQL names, field names, JDBC URL, and logs
```

## Common inspector behavior

SecondarySideBar content is determined by:

```text
active activity
primary ExplorerPane selection
active editor surface variant
secondary row/cell/node/edge/field selection
```

Variant switch behavior:

```text
keep primary selection
change active editor binding
clear secondary selection unless the binding declares a mapping
render the new variant's empty inspector or mapped target inspector
```

Inspector layout:

```text
header: object type and primary selected item
summary section
editable fields where allowed
related preview tables
command buttons
blocking issue banner only when a blocking issue exists
```

## Common blocking operation UI

OperationDialog arrangement:

```text
Title
Subtitle with selected object/profile
Progress bar or spinner
Phase list
Monospace log area
terminal status block
Close button disabled while running
```

Used by:

```text
testConnectionProfile
connectConnectionProfile
disconnectConnectionProfile
importMetadata
refreshMetadata
startAvaticaServer
stopAvaticaServer
activateCompiledSchema
compileFunctionPack
publishFunctionPack
retireFunctionPack
restoreState when long-running
```

Operation logs must hide secret values.

## Visual rules

```text
Use panes, tables, forms, code editors, and graph canvases.
Do not substitute cards for dense table editors.
One pane has one responsibility.
ExplorerPane contains CRUD-able domain nodes only.
Settings lives in OverlayHost, not in any activity tree.
Connections activity manages connection profiles and active runtime connection.
Metadata Catalog activity imports/refreshes L0 metadata using the active runtime connection.
Virtual Databases activity authors schemas, SQL objects, relationships, and mappings.
Function Packs activity lets admins author Java functions for VDB SQL.
Management activity exposes server runtime, JDBC URL preview, and saved states.
```

## Related specs

- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/table-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/code-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model]]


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
| Reason | This note is a visual catalog across many activities and variants. It is not one mounted component with one route/surface; concrete rendered specs must own individual reachability, controls, state, validation, and verification. |
| Consuming rendered component specs | See list below. |

Consuming rendered component specs:

- [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management]] for connection profile form details.
- [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]] for Avatica connection URL panel details.
- [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] for shell users administration details; [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]] for LeumitDB non-ownership and future access-matrix tab boundaries.
- [[ApplicationShell/LeumitDB/05-frontend/management-screens]] for Management activity layout details.
- Activity layout specs under [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]], [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]], [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]], [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]], and [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]].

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

[[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions#Required generated files manifest — 2026-05-20]] applies to this catalog only; concrete components own their generated dependencies.

### Acceptance criteria

- [ ] This note remains support-only and does not authorize standalone visible controls, routes, forms, dialogs, menus, tables, or panels.
- [ ] Every implementation packet that uses this note also cites at least one consuming rendered component spec with a complete UI component specification.
- [ ] Any generated dependency or contract dependency referenced here is linked through the owning generated-files manifest or consuming component manifest.

### Verification steps

Use this catalog as cross-check evidence only after each rendered component spec includes its own complete UI specification.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-093`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-093-001: Shell Contribution UI Descriptions has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-093-002: Missing items `IR-11` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-093-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-093-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md` plus row `IRT-093` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-093`
Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]

Generated-file boundary: this section is a per-spec manifest of required or explicitly non-applicable generated files. It does not claim generated files already exist. Current ApplicationShell codegen is a safety checker until a generator implementation writes committed artifacts and drift-checks them.

### Codegen dependency links

| Dependency | Link | Required use |
|---|---|---|
| Codegen root policy | [[ApplicationShell/codegen/README]] | Defines generated roots, edit policy, and current safety-stub status. |
| Codegen tool behavior | [[ApplicationShell/tools/codegen/README]] | Defines `codegen:check`, target validation, and generator limitations. |
| Direct generated dependency | N/A | This spec currently has no direct local contract/codegen dependency. A successor packet must add an explicit dependency link before generated files are required. |

### Source input dependency links

| Source input | Role | Coupled generated files | Verification |
|---|---|---|---|
| N/A | No direct codegen source inputs apply. | N/A | If generated files become required, add a direct contract/codegen dependency first. |

### Required generated files

| GF ID | Generated target path | Requirement status | Source manifest | Source contract/spec | Explicit dependency link | Generator command | Edit policy | Verification |
|---|---|---|---|---|---|---|---|---|
| GF-IRT-093-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
