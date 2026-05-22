---
id: resource-semantic-shadcn-dropdown-menu
status: draft
kind: resource
owner: SemanticShell
resourceLevel: leaf
resourceType: library-reference
curationMode: api-usage
resourceScope: shared
sourceKind: web-doc
sourcePath: https://ui.shadcn.com/docs/components/base/dropdown-menu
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

# shadcn Dropdown Menu

## Purpose

Curate the shadcn Dropdown Menu pattern for SemanticShell row actions, compact TopBar actions, and contextual menus.

## Source scope

One shadcn Dropdown Menu documentation page describing a trigger/content composition with labels, groups, items, separators, checkbox/radio items, submenus, destructive items, avatar/account examples, and RTL guidance.

## What to keep

- Trigger/content composition for compact contextual action menus.
- Group labels and separators for readable action organization.
- Destructive variant support for irreversible actions.
- Keyboard/focus behavior and Escape close from the underlying accessible menu pattern.
- Avatar/account menu pattern as a useful reference for TopBar user/session affordances.

## What to drop

- Demo account, billing, subscription, and avatar copy.
- Installation commands as runtime behavior.
- Direct product/client imports from raw shadcn or Radix menu components.
- Nested submenus unless the consuming spec explicitly needs them.

## Adapted spec shape

```ts
type ShellDropdownMenuModel = {
  id: string
  triggerLabel: string
  groups: Array<{
    label?: string
    items: ShellDropdownMenuItem[]
  }>
}

type ShellDropdownMenuItem = {
  id: string
  label: string
  icon?: string
  variant?: 'default' | 'destructive'
  disabledReason?: string
  commandId?: string
}
```

## Use in specs

- [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]]
- [[ApplicationShell/SemanticShell/05-frontend/components/top-bar]]
- [[ApplicationShell/SemanticShell/05-frontend/ui-primitives]]
- [[ApplicationShell/SemanticShell/05-frontend/shadcn-primitives]]

## Open gaps

- Exact shortcut display and submenu support need a future primitive implementation packet before any consuming spec can require them.
