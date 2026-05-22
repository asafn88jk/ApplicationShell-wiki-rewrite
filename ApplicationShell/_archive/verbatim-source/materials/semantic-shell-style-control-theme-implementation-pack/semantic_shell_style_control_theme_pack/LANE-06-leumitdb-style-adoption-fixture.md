---
pack_id: SEMSHELL-STYLE-CONTROL-THEME-20260519
repo: asafn88jk/appshell
repo_head: 4c14242e433854a03ffd3824ca98773b53cc28c2
target_branch: feat/semantic-shell-style-control-theme
mode: multi-agent implementation pack
---

# LANE 06 — LeumitDB Style Adoption Fixture

## Mission

Create a fixture-only LeumitDB contribution that proves product UI uses SemanticShell primitives, theme variables, surface hosts, and style-boundary rules without creating local theme or CSS practices.

## Dependencies

```text
Requires: LANE 01, LANE 02, LANE 03, LANE 04, LANE 05
Unblocks: LANE 07
```

## Allowed files

```text
ApplicationShell/frontend/src/leumitdb/index.ts
ApplicationShell/frontend/src/leumitdb/product/leumitDbContribution.ts
ApplicationShell/frontend/src/leumitdb/product/leumitDbActivityCatalog.ts
ApplicationShell/frontend/src/leumitdb/fixtures/styleFixtureData.ts
ApplicationShell/frontend/src/leumitdb/activities/connections/ConnectionsActivity.fixture.tsx
ApplicationShell/frontend/src/leumitdb/activities/metadata-catalog/MetadataCatalogActivity.fixture.tsx
ApplicationShell/frontend/src/leumitdb/metadata/metadataSetGraphBinding.ts
ApplicationShell/frontend/src/leumitdb/metadata/MetadataSetGraphNode.tsx
ApplicationShell/frontend/src/leumitdb/metadata/MetadataSetGraphEdge.tsx
ApplicationShell/frontend/src/leumitdb/metadata/metadataSetObjectsTableFixture.ts
ApplicationShell/frontend/src/leumitdb/virtualdb/sqlObjectCodeFixture.ts
ApplicationShell/frontend/src/leumitdb/theme/statusVariantMapping.ts
ApplicationShell/frontend/src/leumitdb/**/*.test.tsx
ApplicationShell/LeumitDB/05-frontend/theme-usage.md
ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md
```

## Fixture scope

Implement fixture UI for:

```text
Connections activity with one connection profile form.
Metadata Catalog activity with metadataSet.graph and metadataSet.objectsTable variants.
Virtual Databases activity with a code surface fixture for sqlObject.code.
```

Do not connect to backend APIs in this lane.

## Required product style rules

```text
- LeumitDB imports shell UI wrappers only.
- LeumitDB does not import raw Radix/shadcn packages.
- LeumitDB does not import `theme.css`.
- LeumitDB does not define a ThemeProvider.
- LeumitDB maps product states to shell variants through `statusVariantMapping.ts`.
- LeumitDB graph adapters receive style hints and use CSS variable names, not hard-coded colors.
- LeumitDB code/table/form surfaces are rendered through SemanticShell hosts.
```

## Product status mapping

Implement:

```ts
export type LeumitDbStatus =
  | 'activeConnection'
  | 'inactive'
  | 'warning'
  | 'error'
  | 'readonlyMetadata'
  | 'dirtyEditor'

export const leumitDbStatusVariant: Record<LeumitDbStatus, ShellPrimitiveVariant> = {
  activeConnection: 'primary',
  inactive: 'muted',
  warning: 'secondary',
  error: 'destructive',
  readonlyMetadata: 'muted',
  dirtyEditor: 'secondary',
}
```

## Fixture visual states

Create tests or Story-like fixtures for:

```text
- light mode Connections form;
- dark mode Connections form;
- compact Metadata Catalog object table;
- graph node selected state;
- graph edge selected state;
- code surface with validation range;
- OperationDialog terminal failure style using shell wrapper.
```

## Tests

```text
TEST-leumitdb-no-product-theme-provider
TEST-leumitdb-no-product-global-css
TEST-leumitdb-uses-shell-button
TEST-leumitdb-status-variant-map
TEST-leumitdb-graph-adapter-style-hints
TEST-leumitdb-fixture-renders-light-dark
TEST-leumitdb-metadata-table-compact-density
```

## Commands

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend test -- leumitdb
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB
```

## Acceptance criteria

```text
- LeumitDB fixture renders in light and dark modes without product theme provider.
- Style-boundary lint passes for LeumitDB source.
- Product status mapping uses shell variants only.
- Graph fixture uses CSS variable style hints only.
- No LeumitDB CSS file is created.
```

## Handoff outputs

```text
- fixture render test output;
- status mapping summary;
- product style compliance summary;
- visual gaps list, limited to product UX follow-up only.
```
