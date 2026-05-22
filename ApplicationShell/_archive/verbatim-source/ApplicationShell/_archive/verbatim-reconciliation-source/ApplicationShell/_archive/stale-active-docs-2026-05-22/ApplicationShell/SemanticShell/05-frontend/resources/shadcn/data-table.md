---
id: resource-semantic-shadcn-data-table
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: web-doc
sourcePath: https://ui.shadcn.com/docs/components/data-table
sourceVersion: ""
accessedDate: 2026-05-21
relatedSpecs:
  - ApplicationShell/SemanticShell/05-frontend/user-management-surface.md
  - ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md
  - ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
targetImplFiles:
  - ApplicationShell/frontend/src/semantic-shell/ui/*
  - implementations/leumitdb/frontend/src/shell/ui/*
targetTestFiles:
  - ApplicationShell/frontend/src/semantic-shell/ui/*.test.tsx
  - implementations/leumitdb/frontend/src/shell/ui/*.test.tsx
implementationDeps: []
testingDeps: []
---

# shadcn Data Table

## Purpose

Curate the shadcn Data Table pattern for SemanticShell table-heavy administrative surfaces such as User Management.

## Source scope

One shadcn Data Table documentation page describing a custom data-table guide using the shadcn Table component and TanStack Table.

## What to keep

- The pattern is not a single generic black-box component; it is a table composition tailored per surface.
- Use shadcn Table plus TanStack Table behavior for sorting, filtering, column visibility, row selection, row actions, and pagination.
- Row actions belong behind compact menu triggers rather than permanently visible oversized inline controls.
- Reusable table wrappers may be extracted when the same table behavior is needed across shell surfaces.

## What to drop

- Example payment data, invoice copy, and product-specific demo fields.
- Installation commands as runtime behavior.
- Direct product/client imports from raw shadcn components or TanStack setup code.
- One-size-fits-all datagrid assumptions that override the consuming surface's manifest.

## Adapted spec shape

```ts
type ShellDataTableModel<Row> = {
  id: string
  rows: Row[]
  columns: ShellDataTableColumn<Row>[]
  sorting?: ShellSortingState
  filters?: ShellFilterState
  rowSelection?: ShellRowSelectionState
  pagination?: ShellPaginationState
  rowActions?: ShellRowAction<Row>[]
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]]
- [[ApplicationShell/SemanticShell/05-frontend/ui-primitives]]
- [[ApplicationShell/SemanticShell/05-frontend/shadcn-primitives]]

## Open gaps

- Exact TanStack Table version and wrapper file names belong to the future implementation packet.
- Server-side pagination/sorting is optional per consuming surface and must be declared in that surface's API map.
