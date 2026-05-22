---
id: leumitdb-frontend-root
status: draft
kind: frontend
owner: LeumitDB
implementationDeps:
  - ApplicationShell/plans/implementation-roots-codegen-rollout.md
  - ApplicationShell/frontend/README.md
  - ApplicationShell/LeumitDB/05-frontend/product-shell-configuration.md
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout.md
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout.md
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout.md
  - ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout.md
  - ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md
  - ApplicationShell/LeumitDB/05-frontend/form-details-bindings.md
  - ApplicationShell/LeumitDB/05-frontend/table-editor-bindings.md
  - ApplicationShell/LeumitDB/05-frontend/code-editor-bindings.md
testingDeps:
  - ApplicationShell frontend package created
  - SemanticShell shell components implemented
  - LeumitDB backend API available
---

# LeumitDB Frontend Root

LeumitDB frontend code is the product contribution package rooted at:

```text
ApplicationShell/frontend/src/leumitdb/**
```

It registers LeumitDB activities, node classes, surface bindings, panel tabs, command adapters, API clients, and product graph/code/table/form adapters with SemanticShell. It does not define a custom shell frame.

## Boundary rules

- LeumitDB imports SemanticShell platform APIs from `ApplicationShell/frontend/src/semantic-shell/**`.
- LeumitDB imports generated product-neutral contracts from `ApplicationShell/frontend/src/generated/contracts/semantic-shell/**`.
- LeumitDB imports generated product contracts from `ApplicationShell/frontend/src/generated/contracts/leumitdb/**`.
- LeumitDB owns product contribution code only; shell components, theme provider, editor host primitives, and shell stores stay under SemanticShell.
- LeumitDB must not add settings, status, or runtime nodes to ExplorerPane trees.

## Package path map

| Planned path | Responsibility | Backing spec |
|---|---|---|
| `ApplicationShell/frontend/src/leumitdb/index.ts` | product contribution entry export | [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration|product-shell-configuration]] |
| `ApplicationShell/frontend/src/leumitdb/product/leumitDbContribution.ts` | register activities, commands, panels, node classes, and surface bindings | [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration|product-shell-configuration]] |
| `ApplicationShell/frontend/src/leumitdb/product/leumitDbActivityCatalog.ts` | five activity definitions and activity metadata | [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration|product-shell-configuration]] |
| `ApplicationShell/frontend/src/leumitdb/activities/connections/**` | Connections activity explorer model, default selection, command placement | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout|connections-layout]] |
| `ApplicationShell/frontend/src/leumitdb/activities/metadata-catalog/**` | Metadata Catalog activity explorer model, metadata graph activity wiring | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout|metadata-catalog-layout]] |
| `ApplicationShell/frontend/src/leumitdb/activities/virtual-databases/**` | Virtual Databases activity explorer model and authoring wiring | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout|virtual-databases-layout]] |
| `ApplicationShell/frontend/src/leumitdb/activities/function-packs/**` | Function Packs activity explorer model and Java source wiring | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout|function-packs-layout]] |
| `ApplicationShell/frontend/src/leumitdb/activities/management/**` | Management activity explorer model and Avatica runtime wiring | [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout|management-layout]] |
| `ApplicationShell/frontend/src/leumitdb/node-classes/**` | product node class definitions and display metadata | [[ApplicationShell/LeumitDB/04-contracts/node-classes|node-classes]] |
| `ApplicationShell/frontend/src/leumitdb/surface-bindings/registerLeumitDbSurfaceBindings.ts` | central product surface binding registration | [[ApplicationShell/LeumitDB/04-contracts/surface-bindings|surface-bindings]] |
| `ApplicationShell/frontend/src/leumitdb/panels/**` | compile, publish, and operation result panel tabs | [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration|product-shell-configuration]] |
| `ApplicationShell/frontend/src/leumitdb/commands/**` | command adapter registration and command payload helpers | [[ApplicationShell/LeumitDB/04-contracts/commands|commands]] |
| `ApplicationShell/frontend/src/leumitdb/api/**` | typed API client wrappers used by commands and data loaders | [[ApplicationShell/LeumitDB/04-contracts/frontend-api|frontend-api]] |
| `ApplicationShell/frontend/src/leumitdb/state/**` | product query/cache keys and product-specific derived state | [[ApplicationShell/LeumitDB/04-contracts/state-and-events|state-and-events]] |
| `ApplicationShell/frontend/src/leumitdb/theme/**` | product status-to-shell-variant mapping only | [[ApplicationShell/LeumitDB/05-frontend/theme-usage|theme-usage]] |
| `ApplicationShell/frontend/src/leumitdb/test/**` | LeumitDB test fixtures and activity screen builders | [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model|e2e-screen-model]] |

## Activity and surface package map

| Activity | Planned package paths | Explorer node to editor surface mapping |
|---|---|---|
| Connections | `activities/connections/**`, `connections/**` | `connectionProfile -> connectionProfile.form -> form-details` |
| Metadata Catalog | `activities/metadata-catalog/**`, `metadata/**` | `metadataSet -> metadataSet.editorSet -> graph/table variants`; `schemaNamespace -> schemaNamespace.form`; `importedTable -> importedTable.form`; `importedView -> importedView.form` |
| Virtual Databases | `activities/virtual-databases/**`, `virtualdb/**` | `virtualDatabase -> virtualDatabase.form`; `l1Object -> l1Object.fieldsTable/previewSql`; `vdbSchemaNamespace -> objects/fields/graph`; `l2Object -> fields/graph/sql/preview`; `l3SavedQuery -> sql/preview` |
| Function Packs | `activities/function-packs/**`, `function-packs/**` | `functionPack -> functionPack.form -> form-details`; `functionSourceFile -> functionSource.code -> code` |
| Management | `activities/management/**`, `management/**` | `serverInstance -> serverInstance.form -> form-details`; `savedState -> savedState.form -> form-details` |

## Node classes

Planned product node class modules:

```text
ApplicationShell/frontend/src/leumitdb/node-classes/connectionProfileNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/metadataSetNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/schemaNamespaceNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/importedObjectNodeClasses.ts
ApplicationShell/frontend/src/leumitdb/node-classes/virtualDatabaseNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/l1ObjectNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/vdbSchemaNamespaceNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/l2ObjectNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/l3SavedQueryNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/functionPackNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/functionSourceFileNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/serverInstanceNodeClass.ts
ApplicationShell/frontend/src/leumitdb/node-classes/savedStateNodeClass.ts
```

## Surface binding modules

Planned modules keep product models/adapters under the product package while SemanticShell owns the hosts:

```text
ApplicationShell/frontend/src/leumitdb/connections/connectionProfileFormBinding.ts
ApplicationShell/frontend/src/leumitdb/metadata/metadataSetGraphBinding.ts
ApplicationShell/frontend/src/leumitdb/metadata/metadataSetGraphModel.ts
ApplicationShell/frontend/src/leumitdb/metadata/MetadataSetGraphNode.tsx
ApplicationShell/frontend/src/leumitdb/metadata/MetadataSetGraphEdge.tsx
ApplicationShell/frontend/src/leumitdb/metadata/schemaNamespaceFormBinding.ts
ApplicationShell/frontend/src/leumitdb/metadata/importedTableFormBinding.ts
ApplicationShell/frontend/src/leumitdb/metadata/importedViewFormBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/virtualDatabaseFormBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/l1ObjectFieldTableBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/l1ObjectPreviewSqlBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/vdbSchemaNamespaceObjectsTableBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/vdbSchemaNamespaceFieldsTableBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/vdbSchemaNamespaceGraphBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/l2ObjectFieldTableBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/l2ObjectGraphBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/l2ObjectSqlBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/l2ObjectPreviewBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/l3SavedQuerySqlBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/l3SavedQueryPreviewBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/sqlLanguageServices.ts
ApplicationShell/frontend/src/leumitdb/function-packs/functionPackFormBinding.ts
ApplicationShell/frontend/src/leumitdb/function-packs/functionSourceCodeBinding.ts
ApplicationShell/frontend/src/leumitdb/function-packs/javaLanguageServices.ts
ApplicationShell/frontend/src/leumitdb/management/serverInstanceFormBinding.ts
ApplicationShell/frontend/src/leumitdb/management/savedStateFormBinding.ts
ApplicationShell/frontend/src/leumitdb/management/avaticaUrlPreview.ts
```

## API client modules and generated contract usage

Planned API wrapper modules:

```text
ApplicationShell/frontend/src/leumitdb/api/leumitDbApiClient.ts
ApplicationShell/frontend/src/leumitdb/api/usersApi.ts
ApplicationShell/frontend/src/leumitdb/api/connectionProfilesApi.ts
ApplicationShell/frontend/src/leumitdb/api/metadataCatalogApi.ts
ApplicationShell/frontend/src/leumitdb/api/virtualDatabasesApi.ts
ApplicationShell/frontend/src/leumitdb/api/functionPacksApi.ts
ApplicationShell/frontend/src/leumitdb/api/avaticaServerApi.ts
ApplicationShell/frontend/src/leumitdb/api/savedStatesApi.ts
```

Rules:

- API wrappers compose generated DTO and OpenAPI outputs; they do not duplicate generated shapes.
- Generated contract imports come from `ApplicationShell/frontend/src/generated/contracts/leumitdb/**` and `ApplicationShell/frontend/src/generated/contracts/semantic-shell/**`.
- Generated API support may live under `ApplicationShell/frontend/src/generated/api/leumitdb/**` once the codegen lane selects the exact generator.
- Commands and data loaders call product API wrappers; React surfaces do not directly encode backend routes.

## Selection model preservation

The product contribution preserves the shell selection model from [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration|product-shell-configuration]] and [[ApplicationShell/LeumitDB/05-frontend/e2e-screen-model|e2e-screen-model]]:

1. ActivityBar selects one LeumitDB activity.
2. ExplorerPane shows only the selected activity tree.
3. Selecting an explorer node creates the primary selection.
4. The activity surface binding map resolves the primary selection to one editor binding.
5. EditorArea renders that binding through the SemanticShell `EditorSurfaceHost`.
6. The active editor surface variant may emit a secondary selection such as a graph node, graph edge, area, code range, table row/cell, form field, JDBC URL field, or validation issue.
7. SecondarySideBar renders only contextual detail for the active editor secondary selection.
8. Changing the explorer node clears secondary selections that do not belong to the new primary selection.

Activity-specific secondary content remains:

| Activity | SecondarySideBar content |
|---|---|
| Connections | selected field help, validation issue detail, connection/test result detail |
| Metadata Catalog | graph area/object/edge/background details; form field or table row/cell details; validation issue details |
| Virtual Databases | code issue/range detail; graph node/edge/background detail; table row/cell mapping or validation details |
| Function Packs | Java compile issue detail, exported function signature detail |
| Management | selected field detail, JDBC URL explanation, saved state restore detail, validation issue detail |

SecondarySideBar never becomes a second navigation tree.

## Planned tests

Vitest paths planned under the LeumitDB package root:

```text
ApplicationShell/frontend/src/leumitdb/product/leumitDbContribution.test.ts
ApplicationShell/frontend/src/leumitdb/activities/connections/connectionsActivity.test.tsx
ApplicationShell/frontend/src/leumitdb/activities/metadata-catalog/metadataCatalogActivity.test.tsx
ApplicationShell/frontend/src/leumitdb/activities/virtual-databases/virtualDatabasesActivity.test.tsx
ApplicationShell/frontend/src/leumitdb/activities/function-packs/functionPacksActivity.test.tsx
ApplicationShell/frontend/src/leumitdb/activities/management/managementActivity.test.tsx
ApplicationShell/frontend/src/leumitdb/node-classes/nodeClassRegistry.test.ts
ApplicationShell/frontend/src/leumitdb/surface-bindings/registerLeumitDbSurfaceBindings.test.ts
ApplicationShell/frontend/src/leumitdb/metadata/metadataSetGraphBinding.test.tsx
ApplicationShell/frontend/src/leumitdb/virtualdb/vdbSchemaNamespaceGraphBinding.test.tsx
ApplicationShell/frontend/src/leumitdb/virtualdb/l2ObjectGraphBinding.test.tsx
ApplicationShell/frontend/src/leumitdb/virtualdb/sqlLanguageServices.test.ts
ApplicationShell/frontend/src/leumitdb/function-packs/functionSourceCodeBinding.test.ts
ApplicationShell/frontend/src/leumitdb/api/leumitDbApiClient.test.ts
```

Playwright E2E paths are planned under:

```text
ApplicationShell/frontend/e2e/leumitdb/connections.spec.ts
ApplicationShell/frontend/e2e/leumitdb/metadata-catalog.spec.ts
ApplicationShell/frontend/e2e/leumitdb/virtual-databases.spec.ts
ApplicationShell/frontend/e2e/leumitdb/function-packs.spec.ts
ApplicationShell/frontend/e2e/leumitdb/management.spec.ts
```

## Related specs

- [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/form-details-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/table-editor-bindings]]
- [[ApplicationShell/LeumitDB/05-frontend/code-editor-bindings]]
- [[ApplicationShell/frontend/README|ApplicationShell frontend root]]


Related detailed contribution UI spec: [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]].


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
| Reason | This note maps package boundaries, registrations, and planned source paths. It is architecture/support documentation for the product contribution root, not a rendered component. |
| Consuming rendered component specs | See list below. |

Consuming rendered component specs:

- [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration]] for shell registration behavior.
- [[ApplicationShell/LeumitDB/05-frontend/management-screens]] for a concrete activity layout.
- [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]] for concrete shell user-management UI; [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]] is only the LeumitDB non-ownership bridge.
- [[ApplicationShell/LeumitDB/05-frontend/connection-profile-management]] and [[ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel]] for concrete surfaces.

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

[[ApplicationShell/LeumitDB/05-frontend/frontend-root#Required generated files manifest — 2026-05-20]] covers codegen/root dependency classification; package paths here are not visible controls.

### Acceptance criteria

- [ ] This note remains support-only and does not authorize standalone visible controls, routes, forms, dialogs, menus, tables, or panels.
- [ ] Every implementation packet that uses this note also cites at least one consuming rendered component spec with a complete UI component specification.
- [ ] Any generated dependency or contract dependency referenced here is linked through the owning generated-files manifest or consuming component manifest.

### Verification steps

Check that implementation packets touching frontend root paths cite concrete rendered specs for UI behavior and do not infer controls from this path map.

## Implementation-ready reconciliation — 2026-05-20

Packet: [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/packet]]
Task row: `IRT-087`
Disposition: `satisfied` for spec-remediation scope.

Readiness boundary: this note does not by itself declare the product implemented, product-ready, or verified. It is implementation-ready only for the bounded spec-remediation work recorded by the packet. Product code may be changed only by a successor implementation packet with exact implementation-repo file rows.

### IR-SPEC disposition table

| IR item | Status | Local evidence |
|---|---|---|
| IR-03 — Concrete UI control manifest | satisfied | See `IR-03` subsection below or the explicit packet evidence path. |
| IR-11 — Preset acceptance criteria | satisfied | See `IR-11` subsection below or the explicit packet evidence path. |
| IR-12 — Verification commands and evidence | satisfied | See `IR-12` subsection below or the explicit packet evidence path. |

### IR-SPEC-03 concrete UI control manifest

| Control ID | Label | Type | Location | Enabled when | Disabled/read-only reason | Command/API | Selector/ARIA |
|---|---|---|---|---|---|---|---|
| `leumitdb.frontend.root.open` | LeumitDB Frontend Root | activity/node/menu command | ActivityBar or ExplorerPane | session ready and contribution visible | hidden or disabled when role predicate fails | `leumitdb.frontend.root.open` | `data-testid="leumitdb.frontend.root.open"; aria-label="Open LeumitDB Frontend Root"` |
| `leumitdb.frontend.root.refresh` | Refresh | button | EditorArea toolbar | surface loaded | disabled while request or operation is running | `leumitdb.frontend.root.refresh` | `data-testid="leumitdb.frontend.root.refresh"` |
| `leumitdb.frontend.root.search` | Search/filter | text input | EditorArea filter row | list/tree/table has local or server-backed rows | disabled during initial load | `leumitdb.frontend.root.filter.local` | `data-testid="leumitdb.frontend.root.search"` |
| `leumitdb.frontend.root.list` | LeumitDB Frontend Root list/tree/table | tree/table/list | ExplorerPane or EditorArea | data loaded | empty state when no rows | `leumitdb.frontend.root.select` | `data-testid="leumitdb.frontend.root.list"; role="tree" or role="table"` |
| `leumitdb.frontend.root.primary` | Primary action | button | EditorArea toolbar | required selection/input is valid | disabled with inline reason when required data is missing | `leumitdb.frontend.root.apply` | `data-testid="leumitdb.frontend.root.primary"` |
| `leumitdb.frontend.root.details` | Details | read-only detail region | SecondarySideBar | selection exists | shows empty guidance when no selection exists | `leumitdb.frontend.root.select` | `data-testid="leumitdb.frontend.root.details"` |
| `leumitdb.frontend.root.cancel` | Cancel | button | OverlayHost dialog footer | dialog open | N/A when dialog absent | `leumitdb.frontend.root.cancel` | `data-testid="leumitdb.frontend.root.cancel"` |
| `leumitdb.frontend.root.submit` | Submit | primary button | OverlayHost dialog footer | dialog form valid and not pending | disabled with field-level reason | `leumitdb.frontend.root.submit` | `data-testid="leumitdb.frontend.root.submit"` |
| `leumitdb.frontend.root.error` | Error | alert | EditorArea or Panel | command/API fails | hidden when no failure exists | `N/A display state` | `data-testid="leumitdb.frontend.root.error"; role="alert"` |
| `leumitdb.frontend.root.empty` | Empty state | status message | EditorArea | loaded data is empty | hidden after rows exist | `N/A display state` | `data-testid="leumitdb.frontend.root.empty"` |

Keyboard and focus rules: Tab order follows toolbar, filter/input row, list/tree/table, details, then dialog controls. Escape closes non-destructive dialogs. Enter submits only when the focused form is valid.

### IR-SPEC-11 preset acceptance criteria

- [ ] AC-IRT-087-001: LeumitDB Frontend Root has an explicit IR-SPEC disposition recorded in this note and packet progress.
- [ ] AC-IRT-087-002: Missing items `IR-03, IR-11, IR-12` are either satisfied in this section or marked N/A with reason.
- [ ] AC-IRT-087-003: No prose in this note claims product-ready or implementation-ready state beyond packet evidence.
- [ ] AC-IRT-087-004: Verification commands in this note and the packet are runnable offline from the repository root.

### IR-SPEC-12 verification commands and evidence

| Command | Expected evidence |
|---|---|
| `git diff --check -- ApplicationShell/LeumitDB/05-frontend/frontend-root.md` | passes with no whitespace errors |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB/05-frontend/frontend-root.md` | passes for metadata and wikilinks when the file is under LeumitDB/SemanticShell roots |
| `python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root $LEUMITDB_ROOT --format text --limit 40` | reports no broken dependency paths or broken wikilinks; product readiness issues remain explicit until implementation repo fixes them |

### IR-SPEC-14 explicit N/A rule

- N/A: no product route is required unless IR-SPEC-02 is listed for this row or the spec declares user-visible placement.
- N/A decisions for SHACL/Jena remain governed by IR-SPEC-06 when validation is claimed.
- N/A: product source file edits are not authorized by this spec-remediation packet; exact implementation files belong in successor product packets.

### IR-SPEC-15 evidence chain

| Chain step | Evidence |
|---|---|
| Spec requirement | `ApplicationShell/LeumitDB/05-frontend/frontend-root.md` plus row `IRT-087` in [[ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/task-matrix]] |
| Control/command/API | IR-SPEC-02/03/04 tables in this reconciliation section when applicable |
| File manifest | IR-SPEC-08 table plus packet manifest row |
| Implementation diff | Git diff for the file path listed above |
| Test/evidence | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/verification.md` |
| Code review verdict | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/code-review.md` |
| Telemetry disposition | `ApplicationShell/plans/spec-implementation-ready-reconciliation-2026-05-20/remediation-packets/rpk-002-leumitdb-frontend-ui/telemetry.md` |

## Required generated files manifest — 2026-05-20

Task row: `IRT-087`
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
| GF-IRT-087-001 | N/A | No generated files are authorized by this spec. | N/A | N/A | [[ApplicationShell/codegen/README]] | N/A | A future generated dependency requires a source contract/spec link and codegen manifest before implementation. | `pnpm --dir ApplicationShell/frontend codegen:check` remains the global guardrail. |

### Dependency impact for generated files

| Change | Required coupled update | Verification |
|---|---|---|
| Source contract schema/API/command/event changes | Update pack examples, tests, codegen target manifest, this generated-files manifest, and consuming implementation packet manifests together. | `python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --root ApplicationShell/SemanticShell/04-contracts --max-errors 120` |
| Generated root, command, or safety-stub behavior changes | Update [[ApplicationShell/codegen/README]], [[ApplicationShell/tools/codegen/README]], affected pack manifests, and packet evidence. | `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` |
| Implementation packet consumes generated code | Packet must list generated targets as generated files, handwritten consumers as separate files, and verification showing committed output or explicit handwritten fallback. | `python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight --strict-all` |
