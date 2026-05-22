# Phase 4 — Wire LeumitDB Fixture Contribution

Anchor commit: `4c14242e433854a03ffd3824ca98773b53cc28c2`  
Target branch: `feat/semantic-shell-frontend-mvp`  
Agent lane: `leumitdb-fixture-contribution`

## Goal

Create a fixture-backed LeumitDB product contribution that registers activities, node classes, surface bindings, UI bindings, panel tabs, secondary content, command definitions, and render adapters with SemanticShell.

## Scope

This phase uses fixture data only. It does not call backend APIs. It proves LeumitDB can consume SemanticShell without replacing shell frame, theme provider, primitive wrappers, or surface hosts.

## Allowed files

```text
ApplicationShell/frontend/src/leumitdb/index.ts
ApplicationShell/frontend/src/leumitdb/product/leumitDbContribution.ts
ApplicationShell/frontend/src/leumitdb/product/leumitDbActivityCatalog.ts
ApplicationShell/frontend/src/leumitdb/product/leumitDbFixtureData.ts
ApplicationShell/frontend/src/leumitdb/product/leumitDbContribution.test.ts
ApplicationShell/frontend/src/leumitdb/activities/connections/connectionsActivity.ts
ApplicationShell/frontend/src/leumitdb/activities/connections/connectionsActivity.test.tsx
ApplicationShell/frontend/src/leumitdb/activities/metadata-catalog/metadataCatalogActivity.ts
ApplicationShell/frontend/src/leumitdb/activities/metadata-catalog/metadataCatalogActivity.test.tsx
ApplicationShell/frontend/src/leumitdb/activities/virtual-databases/virtualDatabasesActivity.ts
ApplicationShell/frontend/src/leumitdb/activities/virtual-databases/virtualDatabasesActivity.test.tsx
ApplicationShell/frontend/src/leumitdb/activities/management/managementActivity.ts
ApplicationShell/frontend/src/leumitdb/activities/management/managementActivity.test.tsx
ApplicationShell/frontend/src/leumitdb/node-classes/nodeClassRegistry.ts
ApplicationShell/frontend/src/leumitdb/node-classes/nodeClassRegistry.test.ts
ApplicationShell/frontend/src/leumitdb/surface-bindings/registerLeumitDbSurfaceBindings.ts
ApplicationShell/frontend/src/leumitdb/surface-bindings/registerLeumitDbSurfaceBindings.test.ts
ApplicationShell/frontend/src/leumitdb/connections/connectionProfileFormBinding.ts
ApplicationShell/frontend/src/leumitdb/metadata/metadataSetGraphBinding.ts
ApplicationShell/frontend/src/leumitdb/metadata/metadataSetObjectsTableBinding.ts
ApplicationShell/frontend/src/leumitdb/metadata/metadataSetGraphModel.ts
ApplicationShell/frontend/src/leumitdb/metadata/MetadataSetGraphNode.tsx
ApplicationShell/frontend/src/leumitdb/metadata/MetadataSetGraphEdge.tsx
ApplicationShell/frontend/src/leumitdb/metadata/importedTableFormBinding.ts
ApplicationShell/frontend/src/leumitdb/metadata/importedViewFormBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/virtualDatabaseFormBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/schemaTableBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/schemaGraphBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/schemaFieldsTableBinding.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/sqlObjectCodeBinding.ts
ApplicationShell/frontend/src/leumitdb/management/serverInstanceFormBinding.ts
ApplicationShell/frontend/src/leumitdb/management/savedStateFormBinding.ts
ApplicationShell/frontend/src/leumitdb/theme/statusVariantMapping.ts
ApplicationShell/frontend/src/leumitdb/test/leumitDbFixtureRender.tsx
ApplicationShell/frontend/src/App.tsx
```

## Forbidden files

```text
docs/specs/**
ApplicationShell/_archive/**
ApplicationShell/backend/**
ApplicationShell/frontend/src/semantic-shell/app/**
ApplicationShell/frontend/src/semantic-shell/components/**
ApplicationShell/frontend/src/semantic-shell/ui/**
ApplicationShell/frontend/src/semantic-shell/theme/**
ApplicationShell/frontend/src/generated/**
```

## Implementation steps

### Step 1 — Create product contribution entry

Create `leumitDbContribution.ts` that returns a `WorkbenchContribution`.

Register exactly four activities:

```text
connections.activity
metadataCatalog.activity
virtualDatabases.activity
management.activity
```

### Step 2 — Register node classes

Register node classes aligned with current specs:

```text
connectionProfile
metadataSet
schemaNamespace
importedTable
importedView
virtualDatabase
schema
sqlObject
serverInstance
savedState
```

Do not register settings as a node class. Do not register input SQL names as tree nodes. Do not register IX/index/access-path objects as tree nodes.

### Step 3 — Register activity trees with fixture data

Create `leumitDbFixtureData.ts`.

Fixture must include:

- two connection profiles;
- one active runtime connection;
- one metadata set;
- one schema namespace;
- imported table/view objects;
- one L0 relationship edge;
- one virtual database;
- one schema with SQL objects;
- one server instance;
- one saved state.

All persisted fixture domain records use UUID-like ids. Display SQL names remain attributes.

### Step 4 — Register surface bindings

Implement fixture-backed loaders for:

```text
connectionProfile.form
metadataSet.graph
metadataSet.objectsTable
schemaNamespace.form
importedTable.form
importedView.form
virtualDatabase.form
schema.table
schema.graph
schema.fieldsTable
sqlObject.code
serverInstance.form
savedState.form
```

### Step 5 — Register UI bindings

Register command bars, context menus, secondary content, and overlays using shell UI binding registry.

Commands include:

```text
createConnectionProfile
updateConnectionProfile
testConnectionProfile
connectConnectionProfile
disconnectConnectionProfile
createMetadataSet
addInputSqlName
importMetadata
refreshMetadata
createSchemaNamespace
createL0Relationship
validateMetadataSet
createVirtualDatabase
createSchema
addFromGlobalMetadataSet
createSqlObject
saveSqlObject
compileVirtualDatabase
publishVirtualDatabase
startAvaticaServer
stopAvaticaServer
saveState
restoreState
```

Commands call fixture handlers that return command results without backend calls.

### Step 6 — Implement LeumitDB graph adapters

Create `MetadataSetGraphNode.tsx` and `MetadataSetGraphEdge.tsx`.

Adapters receive constrained props only. They use shell CSS variables and status variants. They do not import shell layout internals, product theme providers, or raw Radix/shadcn primitives.

### Step 7 — Wire App

Update `ApplicationShell/frontend/src/App.tsx` to register SemanticShell built-ins plus LeumitDB fixture contribution.

Do not hard-code LeumitDB logic inside `AppShell`.

### Step 8 — Tests

Add tests that prove:

- LeumitDB registers four activities.
- Connections activity renders a profile tree and form surface.
- Metadata Catalog renders graph variant and objects table variant.
- SecondarySideBar opens for graph node selection.
- Virtual Databases activity renders schema table and code surface.
- Settings is not an explorer node.
- Input SQL names are not explorer nodes.
- No LeumitDB file creates a theme provider.
- LeumitDB graph adapters do not import raw primitives.

## Commands

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend build
```

## Acceptance criteria

- App renders with LeumitDB fixture contribution.
- ActivityBar shows four product activities.
- ExplorerPane changes tree content by active activity.
- Selecting a node opens its declared surface host.
- Switching metadata set variants keeps primary selection and clears or maps secondary selection.
- Graph node selection opens SecondarySideBar.
- Code surface renders fixture SQL object text.
- LeumitDB does not create shell frame components.
- LeumitDB does not create a ThemeProvider.
- LeumitDB uses shell UI wrappers and CSS variables.
- No backend calls exist in this phase.

## Handoff outputs

Create:

```text
ApplicationShell/frontend/src/leumitdb/PHASE-04-HANDOFF.md
```

Include:

- registered activities;
- registered node classes;
- registered surface bindings;
- fixture data map;
- tests run;
- unsupported paths.
