---
id: leumitdb-virtual-database-tree
status: draft
kind: frontend
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# Virtual Database Tree

Activity id: `virtualDatabases.activity`.

## Tree shape

```text
ownership group
  virtualDatabase
    L1 Mappings
      l1Object
    Augmented Schemas
      vdbSchemaNamespace
        l2Object
        l3SavedQuery
```

Ownership grouping is a shell grouping row, not a domain node class. Groups are:

```text
My VDBs
Visible VDBs
```

`L1 Mappings` and `Augmented Schemas` are also grouping rows. They are not product domain nodes and do not have their own editor surfaces.

Connections and settings do not appear in this tree.

Private VDBs owned by other regular users are not returned by the backend. Public VDBs owned by other users appear read-only under `Visible VDBs`.

Virtual database authoring uses the global metadata set.

## Layer rules

| Layer | Tree node | Authoring input | Published through Avatica |
|---|---|---|---|
| L1 | `l1Object` | global L0 metadata object from Metadata Catalog | no |
| L2 | `l2Object` | L1/L2 Calcite objects | yes, after compile/publish |
| L3 | `l3SavedQuery` | L2/L3 Calcite objects | yes, after compile/publish |

L1 maps IBM i/L0 metadata into initial Calcite objects. L1 is available to the UI for preview and as authoring input, but it is not an Avatica schema.

L2 and L3 are Calcite-to-Calcite authoring. Schema namespaces are one-level containers for combined L2/L3 organization and published schema names.

## Editor surface sets

```text
virtualDatabase -> virtualDatabase.form -> form-details
l1Object -> l1Object.editorSet
  default: l1Object.fieldsTable -> table
  variants:
    Fields -> l1Object.fieldsTable -> table
    Preview SQL -> l1Object.previewSql -> code/read-only
vdbSchemaNamespace -> vdbSchemaNamespace.editorSet
  default: vdbSchemaNamespace.objectsTable -> table
  variants:
    Objects -> vdbSchemaNamespace.objectsTable -> table
    Fields -> vdbSchemaNamespace.fieldsTable -> table
    Graph -> vdbSchemaNamespace.graph -> graph
l2Object -> l2Object.editorSet
  default: l2Object.fieldsTable -> table
  variants:
    Fields -> l2Object.fieldsTable -> table
    Graph -> l2Object.graph -> graph
    SQL -> l2Object.sql -> code
    Preview -> l2Object.preview -> table
l3SavedQuery -> l3SavedQuery.editorSet
  default: l3SavedQuery.sql -> code
  variants:
    SQL -> l3SavedQuery.sql -> code
    Preview -> l3SavedQuery.preview -> table
relationships -> edited inside graph/table inspectors, not tree nodes
field mappings -> edited inside field table variants, not tree nodes
```

Variant changes replace both EditorArea content and SecondarySideBar content.

## L1 Object Editor Set

Selecting `l1Object` opens `l1Object.editorSet` on default variant `l1Object.fieldsTable`.

| Variant | Use | Main controls |
|---|---|---|
| `l1Object.fieldsTable` | map source columns to exposed L1 fields | filter, sort, include/exclude, rename exposed field, transform, Preview 200, Discover ranges |
| `l1Object.previewSql` | read generated SQL/rendered projection | read-only code view, copy SQL, Preview 200 |

Enum/range discovery is available only for selected non-text fields. Discovery results render in Panel tab `Field Ranges`.

## Schema Namespace Editor Set

Selecting `vdbSchemaNamespace` opens `vdbSchemaNamespace.editorSet` on default variant `vdbSchemaNamespace.objectsTable`.

| Variant | Use | Main controls |
|---|---|---|
| `vdbSchemaNamespace.objectsTable` | L2/L3 objects in the published namespace | filter, sort, create L2 object, create L3 saved query, delete selected, Preview selected 200 |
| `vdbSchemaNamespace.fieldsTable` | wide field-level review across L2/L3 objects | field filter, object filter, layer filter, type filter, open owning object |
| `vdbSchemaNamespace.graph` | graph presentation and join/relationship review for L2/L3 | pan/zoom/fit, layout, select object node, select edge, reveal object |

## L2 Object Editor Set

Selecting `l2Object` opens `l2Object.editorSet` on default variant `l2Object.fieldsTable`.

| Variant | Use | Main controls |
|---|---|---|
| `l2Object.fieldsTable` | primary editor for wide augmented objects | add field, delete field, edit expression, include/exclude, Preview 200 |
| `l2Object.graph` | join/projection authoring over L1/L2 inputs | add input, create join edge, set cardinality, layout, Preview 200 |
| `l2Object.sql` | SQL-backed definition when object is authored by SQL | Save, Format SQL, Compile, Preview 200 |
| `l2Object.preview` | last preview result table | refresh Preview 200, copy cells/rows |

## L3 Saved Query Editor Set

Selecting `l3SavedQuery` opens `l3SavedQuery.editorSet` on default variant `l3SavedQuery.sql`.

| Variant | Use | Main controls |
|---|---|---|
| `l3SavedQuery.sql` | saved SQL query authoring | Save, Format SQL, Compile, Preview 200 |
| `l3SavedQuery.preview` | last preview result table | refresh Preview 200, copy cells/rows |

## Preview and range output

`Preview 200` uses the active runtime connection and writes results to Panel tab `Preview Results`. The cap is fixed at 200 rows.

Field enum/range discovery uses the active runtime connection and writes results to Panel tab `Field Ranges`. It is disabled for text fields.

## Permission behavior

- Owner/admin can edit, compile, publish, delete, and save state.
- Non-owner public VDB users can view, use through Avatica, and clone.
- Read-only public VDB surfaces disable edit/publish/delete command controls.

## Commands

```text
createVirtualDatabase
updateVirtualDatabase
deleteVirtualDatabase
cloneVirtualDatabase
createL1Mapping
saveL1Mapping
deleteL1Mapping
discoverL1FieldRanges
previewVirtualDatabaseObject200
createSchemaNamespace
updateSchemaNamespace
deleteSchemaNamespace
createL2Object
saveL2Object
deleteL2Object
createL3SavedQuery
saveL3SavedQuery
deleteL3SavedQuery
compileVirtualDatabase
publishVirtualDatabase
startHandoff
cancelHandoff
saveState
restoreState
```

## Purpose

Define the UI behavior for Virtual Database Tree.

## Owner

- LeumitDB owns this spec.
- Implementations may delegate internal work, but behavior must remain behind the contracts named here.

## State

- Component state: local open/hover/draft/resize details.
- Shell store: active activity, primary/secondary selection, layout, panel, overlay state when applicable.
- Server state cache: loaded resources and command results.
- Backend saved data: changed only through command runtime or typed backend API.

## Contracts

- This spec is the contract/model for its scope.

## UI behavior

- Render through SemanticShell shell components and UI primitives.
- Product/contribution code configures declared regions, bindings, commands, and adapters; it does not create a second shell.
- Blocking work uses OverlayHost/OperationDialog. Non-blocking output uses Panel or toast.

## Failure behavior

- Missing registration shows a clear empty/unsupported state instead of crashing.
- Disabled commands show the reason where useful.
- Blocking backend failures appear in the owning editor-top banner or OperationDialog.
- Preview and field range failures appear in the owning editor-top banner and Panel output.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.
- E2E check: L1 is usable in UI but not exposed in Avatica.
- E2E check: Preview 200 never renders more than 200 result rows.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-097`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-04 — Command/API contract map | satisfied | See `IR-04` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.virtual.database.tree.open` | Virtual Database Tree | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.virtual.database.tree.open` | `data-testid="leumitdb.virtual.database.tree.open"; aria-label="Open Virtual Database Tree"` |
| `leumitdb.virtual.database.tree.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.virtual.database.tree.refresh` | `data-testid="leumitdb.virtual.database.tree.refresh"` |
| `leumitdb.virtual.database.tree.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.virtual.database.tree.filter.local` | `data-testid="leumitdb.virtual.database.tree.search"` |
| `leumitdb.virtual.database.tree.list` | Virtual Database Tree list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.virtual.database.tree.select` | `data-testid="leumitdb.virtual.database.tree.list"; role="tree" or role="table"` |
| `leumitdb.virtual.database.tree.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.virtual.database.tree.apply` | `data-testid="leumitdb.virtual.database.tree.primary"` |
| `leumitdb.virtual.database.tree.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.virtual.database.tree.select` | `data-testid="leumitdb.virtual.database.tree.details"` |
| `leumitdb.virtual.database.tree.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.virtual.database.tree.cancel` | `data-testid="leumitdb.virtual.database.tree.cancel"` |
| `leumitdb.virtual.database.tree.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.virtual.database.tree.submit` | `data-testid="leumitdb.virtual.database.tree.submit"` |
| `leumitdb.virtual.database.tree.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.virtual.database.tree.error"; role="alert"` |
| `leumitdb.virtual.database.tree.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.virtual.database.tree.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.virtual.database.tree.open` | ActivityBar/Explorer/menu selection | `VirtualDatabaseTreeContribution.open` | `local shell selection` | `none` | `VirtualDatabaseTreeViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.virtual.database.tree.refresh` | Refresh button or initial load | `VirtualDatabaseTreeApi.refresh` | `GET /api/leumitdb/virtual-database-tree` | `query params from filter state` | `VirtualDatabaseTreeView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.virtual.database.tree.validate` | Field blur, form submit, or explicit validate command | `VirtualDatabaseTreeApi.validate` | `POST /api/leumitdb/virtual-database-tree/validate or backend validation service` | `VirtualDatabaseTreeRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.virtual.database.tree.apply` | Primary action / Apply / Save / Compile | `VirtualDatabaseTreeApi.apply` | `POST /api/leumitdb/virtual-database-tree` | `VirtualDatabaseTreeRequest` | `VirtualDatabaseTreeResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.virtual.database.tree.cancel` | Cancel button or Escape | `VirtualDatabaseTreeDialog.cancel` | `local UI-only` | `none` | `VirtualDatabaseTreeViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/virtual-database-tree.md` plus row `IRT-097` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-097`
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
| GF-IRT-097-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |

## Complete UI component specification — 2026-05-20

### Component identity

| Field | Value |
|---|---|
| Component name | `VirtualDatabaseTree` |
| Component type | `tree` |
| Atomic Design level | organism |
| Owner | LeumitDB |
| Status | draft; implementation is blocked if node manifests drift from this table |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/components/explorer-pane]], [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]], [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | No standalone route; rendered inside ExplorerPane for `virtualDatabases.activity`. |
| ActivityBar | `virtualDatabases.activity` labelled `Virtual Databases`. |
| ExplorerPane | Owns the tree shape below and emits primary selection. |
| EditorArea | Selection resolves `virtualDatabase.form, l1Object.editorSet, vdbSchemaNamespace.editorSet, l2Object.editorSet, l3SavedQuery.editorSet`. |
| SecondarySideBar | Receives secondary selections from resolved editor surfaces, not from duplicate tree state. |
| Panel | Receives non-blocking command output from selected node commands. |
| OverlayHost/toast | Receives command confirmations and OperationDialog for long operations declared by selected nodes. |
| Session prerequisite | Authenticated LeumitDB session. |
| Permissions | Owner/admin/read-only predicates decide visible nodes and command enablement. |
| Unauthenticated behavior | Login state; tree is not mounted. |
| Unauthorized behavior | Hidden nodes or forbidden EditorArea state with no destructive actions. |

### Wireframe

```text
ExplorerPane: Virtual Databases
┌──────────────────────────────┐
│ My VDBs
│   virtualDatabase
│     L1 Mappings
│       l1Object
│     Augmented Schemas
│       vdbSchemaNamespace
│         l2Object
│         l3SavedQuery
│ Visible VDBs
│   virtualDatabase
│                              │
│ Empty/loading/error area     │
└──────────────────────────────┘
Selection -> EditorArea; context commands -> ContextMenuHost; blocking commands -> OverlayHost
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| Tree header | Activity tree title | `Virtual Databases` | loading, ready, error |
| Group rows | Non-domain grouping rows when declared | group label, folder icon | expanded, collapsed, selected only when commandless selection is allowed |
| Domain rows | Product nodes from manifest | node label and icon | selected, read-only, dirty indicator from editor when surfaced |
| Context menu trigger | Row right-click or keyboard | Node actions | enabled, disabled with reason |
| Empty/error area | Empty or alert message | safe explanatory text | empty, loading, load failure, forbidden |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `virtualDatabaseTree.open` | Virtual Databases | activity button | activity icon | ActivityBar | Activates Virtual Databases and loads its explorer. | Authenticated and activity visible. | Hidden when role predicate denies activity. | `virtualDatabaseTree.open` | Enter/Space | `data-testid="activity.virtualDatabases.activity"; aria-label="Virtual Databases"` |
| `virtualDatabaseTree.selectNode` | Select node | tree row | node icon | ExplorerPane | Selects primary node and resolves binding virtualDatabase.form, l1Object.editorSet, vdbSchemaNamespace.editorSet, l2Object.editorSet, l3SavedQuery.editorSet. | Tree data loaded and node is visible. | Loading, empty, or forbidden. | `virtualDatabaseTree.select` | Enter/Arrow keys | `data-testid="virtualDatabaseTree.selectNode"; role="treeitem"` |
| `virtualDatabaseTree.contextMenu` | Node actions | context menu | more | ExplorerPane row | Opens declared commands: VDB create/update/delete/clone, L1/L2/L3 save/delete, preview, discover ranges, compile, publish, save/restore state. | Selected node supports commands. | Read-only node or unauthorized. | `virtualDatabaseTree.contextMenu` | Shift+F10 | `data-testid="virtualDatabaseTree.contextMenu"` |
| `virtualDatabaseTree.empty` | Empty tree state | empty state | info | ExplorerPane | Explains that no Virtual Databases nodes are available. | Loaded tree has no rows. | N/A display state. | `N/A display state` | N/A | `data-testid="virtualDatabaseTree.empty"` |
| `virtualDatabaseTree.error` | Tree load error | alert | alert | ExplorerPane | Shows safe load/permission failure and retry guidance. | Tree load fails. | Hidden otherwise. | `N/A display state` | N/A | `data-testid="virtualDatabaseTree.error"; role="alert"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| `virtualDatabaseTree.tree` | group | My VDBs, Visible VDBs, L1 Mappings, Augmented Schemas | folder | visibility/ownership/layer grouping | group label | fixed group order | expand/collapse | No VDBs visible |
| `virtualDatabaseTree.tree` | virtualDatabase | Virtual database | database | vdb id/name/status | name plus status in editor | owner then name | select opens form | No virtual databases |
| `virtualDatabaseTree.tree` | l1Object | L1 mapping | table/view | l1 id/display/source | source icon plus name | inside L1 group | select opens fields table | No L1 mappings |
| `virtualDatabaseTree.tree` | vdbSchemaNamespace | Schema namespace | folder | namespace id/name | name | inside augmented schemas | select opens namespace editor set | No namespaces |
| `virtualDatabaseTree.tree` | l2Object | L2 object | table/view | object id/name/kind | kind icon plus name | inside namespace | select opens L2 editor set | No L2 objects |
| `virtualDatabaseTree.tree` | l3SavedQuery | L3 saved query | query | query id/name | query icon plus name | inside namespace | select opens SQL editor | No saved queries |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| `virtualDatabaseTree.nodeContextMenu` | Right click, Shift+F10, or row action button | Node actions | VDB create/update/delete/clone, L1/L2/L3 save/delete, preview, discover ranges, compile, publish, save/restore state | First enabled item | Escape closes and restores focus to node | `virtualDatabaseTree.contextMenu` | N/A: context menu is non-destructive until a specific command confirmation opens. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| `virtualDatabaseTree.activeSelection` | SemanticShell shell store | Activity or explorer selection | User selects tree row, table row, graph item, or editor field | Session state; reset on activity change or object deletion | Shell integration test |
| `virtualDatabaseTree.serverData` | Server state cache | Initial load or refresh command | Command/API success replaces cache | Invalidated by logout, explicit refresh, save, delete, compile, publish, import, or restore as applicable | API/component integration test |
| `virtualDatabaseTree.draft` | Component or host-local state | Selected object data or empty create model | Field edit, table edit, graph edit, code edit, dialog input | Discarded on cancel or persisted only through declared command/API | Component test |
| `virtualDatabaseTree.operation` | Operation/progress state | Command start | Operation events and terminal result | Cleared after terminal success/failure and evidence is routed to Panel when configured | OperationDialog test |
| `virtualDatabaseTree.generatedDto` | Generated contract DTO state | Contract codegen output or handwritten fallback declared by packet | Updated only by contract/codegen change | Repository artifact; no runtime mutation | Contract-pack validator |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Open VirtualDatabaseTree | `virtualDatabaseTree.open` | Contribution activity or tree selection handler | Local shell selection | `none` | `VirtualDatabaseTreeViewState` | Selects activity/node and resolves declared surface binding | Forbidden or empty state without shell crash |
| Refresh VirtualDatabaseTree | `virtualDatabaseTree.refresh` | Activity or surface refresh handler | Typed LeumitDB frontend API or command runtime service | Filter/selection query DTO | `VirtualDatabaseTreeView` | Replaces server cache and clears stale marker | Keeps previous data marked stale and shows Panel/EditorArea error |
| Validate VirtualDatabaseTree | `virtualDatabaseTree.validate` | Field blur, command preflight, or explicit validate handler | Backend validation service when persistence or semantic validation is required | `VirtualDatabaseTreeCommandInput` | `ValidationIssue[]` | Enables action or renders field/summary issues | Blocks unsafe command and focuses first issue |
| Apply primary change | `virtualDatabaseTree.apply` | CommandBar or host submit handler | Declared backend command/API for selected object | `VirtualDatabaseTreeCommandInput` | `VirtualDatabaseTreeCommandResult` | Persists data, refreshes affected surfaces, routes result to Panel when configured | No partial UI commit; typed error remains visible |
| Cancel local edit | `virtualDatabaseTree.cancel` | Escape key, Cancel button, or host discard handler | Local UI-only | `none` | `VirtualDatabaseTreeViewState` | Discards unsaved draft and restores focus to trigger | N/A: local cancel cannot fail |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Required fields, selection prerequisites, dirty-state checks, disabled reasons, and destructive confirmation text are enforced before dispatch. |
| Backend validation | yes | Backend command/API remains authoritative for persistence, ownership, uniqueness, runtime availability, compile, publish, import, restore, and delete rules as applicable. |
| Product-rule validation | yes | LeumitDB permission and domain rules decide visible nodes, editable fields, and allowed commands. |
| Permission/security | yes | Browser calls use the authenticated LeumitDB session; unauthorized nodes are hidden or render a forbidden state with no destructive controls. |
| CSRF/session | yes | Same-origin session and CSRF policy from the LeumitDB frontend API applies to mutating calls. |
| SHACL/Jena | conditional | Applies to VDB validate/compile/publish semantic model rules; SHACL/Jena reports must map to field/table/graph/code issue display. |
| No-secret logging | yes | IBM i passwords, LeumitDB passwords, JDBC password values, session identifiers, and CSRF tokens are never rendered in Panel, OperationDialog, logs, telemetry, or copy text. |

### Accessibility

| Requirement | Specification |
|---|---|
| Role/ARIA | Activity buttons use `aria-label`; trees use `role="tree"`; tables use `role="table"` or semantic table; alerts use `role="alert"`; dialogs use labelled dialog primitives. |
| Keyboard navigation | Tab order follows ActivityBar, ExplorerPane, EditorArea command bar, primary host content, SecondarySideBar, Panel, and OverlayHost when present. |
| Focus order/restore | Opening a surface moves focus to the surface heading or first enabled control; closing overlays restores focus to the trigger. |
| Screen reader text | Icon-only controls expose labels and disabled reasons; status changes use polite live regions except blocking errors. |
| Contrast/tokens | Uses SemanticShell theme tokens from [[ApplicationShell/SemanticShell/05-frontend/theme-system]] and LeumitDB theme usage from [[ApplicationShell/LeumitDB/05-frontend/theme-usage]]. |
| Reduced motion | Loading, progress, graph pan, and overlay transitions honor reduced-motion settings by removing non-essential animation. |
| Disabled explanation | Disabled controls expose reason text in tooltip, inline help, or adjacent validation summary. |

### Design tokens and styling

| Styling area | Specification |
|---|---|
| Spacing | Shell density tokens: compact tree rows, standard form gaps, command-bar spacing, Panel padding. |
| Typography | Shell title, section label, table header, body text, monospace code/JDBC URL tokens. |
| Color | Theme foreground/background, selected, hover, focus, warning, destructive, success, and muted tokens only. |
| Border/radius/elevation | Shell panel border, surface card radius, overlay elevation, focus ring tokens. |
| Icon size | Activity and tree icons use shell icon sizing; row action icons remain compact and labelled. |
| Density | Activity trees use compact density; authoring tables use dense table rows; forms use standard density. |
| States | Hover, focus-visible, selected, read-only, dirty, loading, error, forbidden, and empty states must be tokenized. |
| Responsive behavior | Narrow layouts preserve ActivityBar and stack or collapse sidebars according to SemanticShell pane rules. |
| Primitive source | SemanticShell UI primitive wrappers; no direct product-local raw primitive import unless a packet explicitly authorizes it. |

### Generated files and dependency links

| Dependency | Link | Change impact |
|---|---|---|
| Generated files manifest | See `## Required generated files manifest — 2026-05-20` in this note | Generated target, source manifest, and consuming packet must update together. |
| UI binding contract | [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] | Control ids, command placement, labels, and selectors change together. |
| Surface binding contract | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]] | Surface ids, host kind, secondary selection, and command context change together. |
| SemanticShell host rules | [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]] | Host props, state ownership, and validation display change together. |

### Acceptance criteria

- [ ] Component is reachable exactly through the specified shell entry and no detached shell frame is introduced.
- [ ] Every control in the controls manifest exists with matching label, icon, enabled state, disabled reason, command/API, keyboard path, and selector.
- [ ] Every table, tree, or list node/column in the manifest exists and uses the declared source fields and selection behavior.
- [ ] Every dialog, menu, popover, OperationDialog, and destructive confirmation follows the overlay manifest.
- [ ] Loading, empty, success, disabled, forbidden, stale, and error states render in the declared shell region.
- [ ] Commands and APIs match the command/API map and do not use undeclared endpoints or local-only shortcuts for backend changes.
- [ ] Validation and security rules block unsafe actions and display safe messages without secrets.
- [ ] Accessibility rules pass component-level keyboard, focus, ARIA, and screen-reader review.
- [ ] Generated-file and dependency impacts are updated when upstream contracts change.
- [ ] Visual layout matches the wireframe and design-system requirements.

### Verification steps

1. Inspect the rendered shell surface against the wireframe, anatomy, and controls manifest.
2. Run `python3 ApplicationShell/tools/validate-ui-component-specs.py --max-errors 200`.
3. Run contract/generated-file validators required by the implementation packet.
4. Verify success and failure paths for every command/API listed above with declared fixtures.
5. Record pass/fail evidence in the packet `verification.md` and incidents in `telemetry.md`.
