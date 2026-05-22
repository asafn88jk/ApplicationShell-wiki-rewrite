---
id: leumitdb-metadata-catalog-tree
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/05-frontend/resources/activity-layouts/metadata-catalog-navigation.md
testingDeps: []
---

# Metadata Catalog Tree

Activity id: `metadataCatalog.activity`.

Tree shape:

```text
Catalog group
  metadataSet / L0 catalog
    schemaNamespace
      importedTable
      importedView
    importedTable
    importedView
```

Catalog grouping rows are shell grouping rows, not imported object nodes. Groups are:

```text
Default
My Drafts
Published Catalogs
```

## Editor surface sets

```text
metadataSet -> metadataSet.editorSet
  default: metadataSet.graph -> graph
  variants:
    Graph -> metadataSet.graph -> graph
    Objects -> metadataSet.objectsTable -> table
schemaNamespace -> schemaNamespace.form -> form-details
importedTable -> importedTable.form -> form-details
importedView -> importedView.form -> form-details
```

`schemaNamespace` is optional and one level deep.

The tree shows imported displayable SQL objects from the global metadata set, grouped by named metadata set membership and optional schema namespace.

Input SQL names are not tree nodes. They are properties of the metadata set and appear in metadata set editor variants and variant-specific secondary content.

Named metadata sets do not hold copies.

Schema namespaces do not hold copies and do not change imported object identity.

The tree does not contain connections.

Draft sets/catalog versions are visible only to owner/admin. Published L0 catalogs are visible/usable/clonable by authenticated users. Private metadata sets owned by another regular user are not listed.

The tree does not show indexes or IX objects as separate displayable nodes.

Metadata refresh uses the active runtime connection from Connections activity.

## Metadata Set Editor

Selecting `metadataSet` opens `metadataSet.editorSet` on default variant `metadataSet.graph`. The user may switch variants without changing tree selection.

`metadataSet.graph` shows:

- imported object nodes;
- schema grouping nodes;
- L0 relationship edges;
- schema-arrange layout;
- set-level inspector with input SQL names and refresh summary.

Input SQL names may include PFs, LFs, JLFs, IXs, SQL tables, SQL views, or SQL indexes.

`metadataSet.objectsTable` shows imported tables/views and supports filtering, sorting, column search, object-kind/status filters, namespace assignment, and reveal-in-graph behavior.

## Schema Namespace Node

Selecting `schemaNamespace` opens `schemaNamespace.form` with UI grouping details only.

Schema namespaces are displayed in graph projection as Schema grouping.

They are not backend schemas and not imported object copies.

## Imported Object Editor

Selecting `importedTable` or `importedView` opens imported object details.

Tables may show:

- columns;
- key tuples;
- - L0 relationships for the selected table. These relationships are stored once in the global L0 relationship pool and projected here.

Views may show:

- columns;
- dependencies;

Key tuples include SQL indexes and keyed access structures when imported, but they are details of table editor sections, not explorer nodes.

## Permission behavior

- Owner/admin can edit draft sets/catalogs.
- Published L0 catalogs are read-only for non-owners and can be cloned.
- Default L0 catalog is editable/publishable/deletable by admin only.
- Publishing L0 metadata must warn that included metadata facts become visible to authenticated users.

## Commands

```text
createMetadataSet
updateMetadataSet
deleteMetadataSet
cloneMetadataSet
addInputSqlName
removeInputSqlName
importMetadata
refreshMetadata
createSchemaNamespace
updateSchemaNamespace
deleteSchemaNamespace
assignToSchemaNamespace
createL0Relationship
updateL0Relationship
deleteL0Relationship
validateMetadataSet
```

## Purpose

Define the UI behavior for Metadata Catalog Tree.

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
- Backend/validation failures remain visible in the owning surface, Panel, or OperationDialog.
- Runtime exceptions are reported through shell error UI and do not corrupt saved data.

## Checks

- Covered by [[ApplicationShell/LeumitDB/08-quality/required-checks]].
- Component check: renders loading, empty, success, disabled, and failure states.
- E2E check: user action reaches declared command/result path without mocks.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-091`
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
| `leumitdb.metadata.catalog.tree.open` | Metadata Catalog Tree | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.metadata.catalog.tree.open` | `data-testid="leumitdb.metadata.catalog.tree.open"; aria-label="Open Metadata Catalog Tree"` |
| `leumitdb.metadata.catalog.tree.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.metadata.catalog.tree.refresh` | `data-testid="leumitdb.metadata.catalog.tree.refresh"` |
| `leumitdb.metadata.catalog.tree.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.metadata.catalog.tree.filter.local` | `data-testid="leumitdb.metadata.catalog.tree.search"` |
| `leumitdb.metadata.catalog.tree.list` | Metadata Catalog Tree list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.metadata.catalog.tree.select` | `data-testid="leumitdb.metadata.catalog.tree.list"; role="tree" or role="table"` |
| `leumitdb.metadata.catalog.tree.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.metadata.catalog.tree.apply` | `data-testid="leumitdb.metadata.catalog.tree.primary"` |
| `leumitdb.metadata.catalog.tree.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.metadata.catalog.tree.select` | `data-testid="leumitdb.metadata.catalog.tree.details"` |
| `leumitdb.metadata.catalog.tree.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.metadata.catalog.tree.cancel` | `data-testid="leumitdb.metadata.catalog.tree.cancel"` |
| `leumitdb.metadata.catalog.tree.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.metadata.catalog.tree.submit` | `data-testid="leumitdb.metadata.catalog.tree.submit"` |
| `leumitdb.metadata.catalog.tree.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.metadata.catalog.tree.error"; role="alert"` |
| `leumitdb.metadata.catalog.tree.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.metadata.catalog.tree.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-04 command/API contract map

| Command ID | Trigger | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| `leumitdb.metadata.catalog.tree.open` | ActivityBar/Explorer/menu selection | `MetadataCatalogTreeContribution.open` | `local shell selection` | `none` | `MetadataCatalogTreeViewState` | select activity/node and render surface | forbidden or empty state |
| `leumitdb.metadata.catalog.tree.refresh` | Refresh button or initial load | `MetadataCatalogTreeApi.refresh` | `GET /api/leumitdb/metadata-catalog-tree` | `query params from filter state` | `MetadataCatalogTreeView` | replace server state cache and clear stale marker | Panel error; retain previous data as stale |
| `leumitdb.metadata.catalog.tree.validate` | Field blur, form submit, or explicit validate command | `MetadataCatalogTreeApi.validate` | `POST /api/leumitdb/metadata-catalog-tree/validate or backend validation service` | `MetadataCatalogTreeRequest` | `ValidationIssue[]` | enable submit or show validation summary | inline field errors plus Panel summary |
| `leumitdb.metadata.catalog.tree.apply` | Primary action / Apply / Save / Compile | `MetadataCatalogTreeApi.apply` | `POST /api/leumitdb/metadata-catalog-tree` | `MetadataCatalogTreeRequest` | `MetadataCatalogTreeResponse` | persist result, refresh affected surfaces, route result to Panel when requested | no partial save; show typed error |
| `leumitdb.metadata.catalog.tree.cancel` | Cancel button or Escape | `MetadataCatalogTreeDialog.cancel` | `local UI-only` | `none` | `MetadataCatalogTreeViewState` | discard unsaved dialog draft and restore focus | N/A: local command cannot fail |

Session, permission, and CSRF behavior: browser calls use the server session cookie and same-origin CSRF policy adopted by the LeumitDB frontend API; SemanticShell local commands inherit the host product session. Permission failure returns or renders forbidden state without running destructive behavior.

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/metadata-catalog-tree.md` plus row `IRT-091` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-091`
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
| GF-IRT-091-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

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
| Component name | `MetadataCatalogTree` |
| Component type | `tree` |
| Atomic Design level | organism |
| Owner | LeumitDB |
| Status | draft; implementation is blocked if node manifests drift from this table |
| Consumed contracts/specs | [[ApplicationShell/SemanticShell/05-frontend/components/explorer-pane]], [[ApplicationShell/LeumitDB/04-contracts/surface-bindings]], [[ApplicationShell/LeumitDB/04-contracts/ui-bindings]] |
| Generated-files manifest | See `## Required generated files manifest — 2026-05-20` in this note. |

### Reachability and shell placement

| Surface/entry | Required specification |
|---|---|
| Route | No standalone route; rendered inside ExplorerPane for `metadataCatalog.activity`. |
| ActivityBar | `metadataCatalog.activity` labelled `Metadata Catalog`. |
| ExplorerPane | Owns the tree shape below and emits primary selection. |
| EditorArea | Selection resolves `metadataSet.editorSet, schemaNamespace.form, importedTable.form, importedView.form`. |
| SecondarySideBar | Receives secondary selections from resolved editor surfaces, not from duplicate tree state. |
| Panel | Receives non-blocking command output from selected node commands. |
| OverlayHost/toast | Receives command confirmations and OperationDialog for long operations declared by selected nodes. |
| Session prerequisite | Authenticated LeumitDB session. |
| Permissions | Owner/admin/read-only predicates decide visible nodes and command enablement. |
| Unauthenticated behavior | Login state; tree is not mounted. |
| Unauthorized behavior | Hidden nodes or forbidden EditorArea state with no destructive actions. |

### Wireframe

```text
ExplorerPane: Metadata Catalog
┌──────────────────────────────┐
│ Default
│ My Drafts
│ Published Catalogs
│   metadataSet
│     schemaNamespace
│       importedTable
│       importedView
│                              │
│ Empty/loading/error area     │
└──────────────────────────────┘
Selection -> EditorArea; context commands -> ContextMenuHost; blocking commands -> OverlayHost
```

### Visual anatomy

| Region/slot | Content | Labels/icons | States |
|---|---|---|---|
| Tree header | Activity tree title | `Metadata Catalog` | loading, ready, error |
| Group rows | Non-domain grouping rows when declared | group label, folder icon | expanded, collapsed, selected only when commandless selection is allowed |
| Domain rows | Product nodes from manifest | node label and icon | selected, read-only, dirty indicator from editor when surfaced |
| Context menu trigger | Row right-click or keyboard | Node actions | enabled, disabled with reason |
| Empty/error area | Empty or alert message | safe explanatory text | empty, loading, load failure, forbidden |

### Controls manifest

| Control ID | Label | Type | Icon | Location | Behavior | Enabled when | Disabled reason | Command or API | Keyboard | ARIA/test selector |
|---|---|---|---|---|---|---|---|---|---|---|
| `metadataCatalogTree.open` | Metadata Catalog | activity button | activity icon | ActivityBar | Activates Metadata Catalog and loads its explorer. | Authenticated and activity visible. | Hidden when role predicate denies activity. | `metadataCatalogTree.open` | Enter/Space | `data-testid="activity.metadataCatalog.activity"; aria-label="Metadata Catalog"` |
| `metadataCatalogTree.selectNode` | Select node | tree row | node icon | ExplorerPane | Selects primary node and resolves binding metadataSet.editorSet, schemaNamespace.form, importedTable.form, importedView.form. | Tree data loaded and node is visible. | Loading, empty, or forbidden. | `metadataCatalogTree.select` | Enter/Arrow keys | `data-testid="metadataCatalogTree.selectNode"; role="treeitem"` |
| `metadataCatalogTree.contextMenu` | Node actions | context menu | more | ExplorerPane row | Opens declared commands: create/update/delete/clone metadata set, import/refresh metadata, namespace and relationship commands. | Selected node supports commands. | Read-only node or unauthorized. | `metadataCatalogTree.contextMenu` | Shift+F10 | `data-testid="metadataCatalogTree.contextMenu"` |
| `metadataCatalogTree.empty` | Empty tree state | empty state | info | ExplorerPane | Explains that no Metadata Catalog nodes are available. | Loaded tree has no rows. | N/A display state. | `N/A display state` | N/A | `data-testid="metadataCatalogTree.empty"` |
| `metadataCatalogTree.error` | Tree load error | alert | alert | ExplorerPane | Shows safe load/permission failure and retry guidance. | Tree load fails. | Hidden otherwise. | `N/A display state` | N/A | `data-testid="metadataCatalogTree.error"; role="alert"` |

### Tables, trees, and lists manifest

| Table/list/tree ID | Column or node | Label | Icon | Source field | Formatter | Sort/filter | Width/density | Selection/action | Empty value/state |
|---|---|---|---|---|---|---|---|---|---|
| `metadataCatalogTree.tree` | group | Default, My Drafts, Published Catalogs | folder | publication and ownership grouping | group label | fixed group order | expand/collapse | No catalogs visible |
| `metadataCatalogTree.tree` | metadataSet | Metadata set / L0 catalog | database | set id/name/status | name plus status badge | by group then name | select opens editor set | No metadata sets |
| `metadataCatalogTree.tree` | schemaNamespace | Schema namespace | folder | namespace id/name | name | inside metadata set | select opens form | No namespaces |
| `metadataCatalogTree.tree` | importedTable | Imported table | table | object id/schema/name | schema.name | inside namespace then name | select opens table form | No tables |
| `metadataCatalogTree.tree` | importedView | Imported view | view | object id/schema/name | schema.name | inside namespace then name | select opens view form | No views |

### Dialogs, menus, and popovers manifest

| Overlay/menu ID | Trigger | Title/label | Fields/actions | Default focus | Close behavior | Command/API | Destructive copy |
|---|---|---|---|---|---|---|---|
| `metadataCatalogTree.nodeContextMenu` | Right click, Shift+F10, or row action button | Node actions | create/update/delete/clone metadata set, import/refresh metadata, namespace and relationship commands | First enabled item | Escape closes and restores focus to node | `metadataCatalogTree.contextMenu` | N/A: context menu is non-destructive until a specific command confirmation opens. |

### State ownership

| State item | Owner | Initialization | Update path | Persistence/reset | Tests |
|---|---|---|---|---|---|
| `metadataCatalogTree.activeSelection` | SemanticShell shell store | Activity or explorer selection | User selects tree row, table row, graph item, or editor field | Session state; reset on activity change or object deletion | Shell integration test |
| `metadataCatalogTree.serverData` | Server state cache | Initial load or refresh command | Command/API success replaces cache | Invalidated by logout, explicit refresh, save, delete, compile, publish, import, or restore as applicable | API/component integration test |
| `metadataCatalogTree.draft` | Component or host-local state | Selected object data or empty create model | Field edit, table edit, graph edit, code edit, dialog input | Discarded on cancel or persisted only through declared command/API | Component test |
| `metadataCatalogTree.operation` | Operation/progress state | Command start | Operation events and terminal result | Cleared after terminal success/failure and evidence is routed to Panel when configured | OperationDialog test |
| `metadataCatalogTree.generatedDto` | Generated contract DTO state | Contract codegen output or handwritten fallback declared by packet | Updated only by contract/codegen change | Repository artifact; no runtime mutation | Contract-pack validator |

### Command/API map

| Action | Command/API | Frontend handler | Backend endpoint/service | Request DTO | Response DTO | Success behavior | Failure behavior |
|---|---|---|---|---|---|---|---|
| Open MetadataCatalogTree | `metadataCatalogTree.open` | Contribution activity or tree selection handler | Local shell selection | `none` | `MetadataCatalogTreeViewState` | Selects activity/node and resolves declared surface binding | Forbidden or empty state without shell crash |
| Refresh MetadataCatalogTree | `metadataCatalogTree.refresh` | Activity or surface refresh handler | Typed LeumitDB frontend API or command runtime service | Filter/selection query DTO | `MetadataCatalogTreeView` | Replaces server cache and clears stale marker | Keeps previous data marked stale and shows Panel/EditorArea error |
| Validate MetadataCatalogTree | `metadataCatalogTree.validate` | Field blur, command preflight, or explicit validate handler | Backend validation service when persistence or semantic validation is required | `MetadataCatalogTreeCommandInput` | `ValidationIssue[]` | Enables action or renders field/summary issues | Blocks unsafe command and focuses first issue |
| Apply primary change | `metadataCatalogTree.apply` | CommandBar or host submit handler | Declared backend command/API for selected object | `MetadataCatalogTreeCommandInput` | `MetadataCatalogTreeCommandResult` | Persists data, refreshes affected surfaces, routes result to Panel when configured | No partial UI commit; typed error remains visible |
| Cancel local edit | `metadataCatalogTree.cancel` | Escape key, Cancel button, or host discard handler | Local UI-only | `none` | `MetadataCatalogTreeViewState` | Discards unsaved draft and restores focus to trigger | N/A: local cancel cannot fail |

### Validation and security

| Layer | Applies | Rule |
|---|---:|---|
| Client validation | yes | Required fields, selection prerequisites, dirty-state checks, disabled reasons, and destructive confirmation text are enforced before dispatch. |
| Backend validation | yes | Backend command/API remains authoritative for persistence, ownership, uniqueness, runtime availability, compile, publish, import, restore, and delete rules as applicable. |
| Product-rule validation | yes | LeumitDB permission and domain rules decide visible nodes, editable fields, and allowed commands. |
| Permission/security | yes | Browser calls use the authenticated LeumitDB session; unauthorized nodes are hidden or render a forbidden state with no destructive controls. |
| CSRF/session | yes | Same-origin session and CSRF policy from the LeumitDB frontend API applies to mutating calls. |
| SHACL/Jena | conditional | Applies when validating metadata relationships and metadata-set graph rules; SHACL/Jena report details must map to graph/table/form issue display. |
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
