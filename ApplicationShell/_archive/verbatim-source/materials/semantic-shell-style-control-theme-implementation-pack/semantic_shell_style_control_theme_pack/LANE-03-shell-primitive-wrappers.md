---
pack_id: SEMSHELL-STYLE-CONTROL-THEME-20260519
repo: asafn88jk/appshell
repo_head: 4c14242e433854a03ffd3824ca98773b53cc28c2
target_branch: feat/semantic-shell-style-control-theme
mode: multi-agent implementation pack
---

# LANE 03 — Shell Primitive Wrappers

## Mission

Implement the first shell-owned primitive wrapper layer so all shell and product UI renders through approved SemanticShell controls instead of raw shadcn/Radix imports.

## Dependencies

```text
Requires: LANE 01, LANE 02
Unblocks: LANE 04, LANE 05, LANE 06
```

## Allowed files

```text
ApplicationShell/frontend/src/semantic-shell/ui/utils.ts
ApplicationShell/frontend/src/semantic-shell/ui/button.tsx
ApplicationShell/frontend/src/semantic-shell/ui/icon-button.tsx
ApplicationShell/frontend/src/semantic-shell/ui/toolbar.tsx
ApplicationShell/frontend/src/semantic-shell/ui/dialog.tsx
ApplicationShell/frontend/src/semantic-shell/ui/alert-dialog.tsx
ApplicationShell/frontend/src/semantic-shell/ui/status-badge.tsx
ApplicationShell/frontend/src/semantic-shell/ui/input.tsx
ApplicationShell/frontend/src/semantic-shell/ui/select.tsx
ApplicationShell/frontend/src/semantic-shell/ui/checkbox.tsx
ApplicationShell/frontend/src/semantic-shell/ui/switch.tsx
ApplicationShell/frontend/src/semantic-shell/ui/tabs.tsx
ApplicationShell/frontend/src/semantic-shell/ui/tooltip.tsx
ApplicationShell/frontend/src/semantic-shell/ui/progress.tsx
ApplicationShell/frontend/src/semantic-shell/ui/table.tsx
ApplicationShell/frontend/src/semantic-shell/ui/tree.tsx
ApplicationShell/frontend/src/semantic-shell/ui/split-pane.tsx
ApplicationShell/frontend/src/semantic-shell/ui/empty-state.tsx
ApplicationShell/frontend/src/semantic-shell/ui/toast.tsx
ApplicationShell/frontend/src/semantic-shell/ui/scroll-area.tsx
ApplicationShell/frontend/src/semantic-shell/ui/separator.tsx
ApplicationShell/frontend/src/semantic-shell/ui/*.test.tsx
ApplicationShell/SemanticShell/05-frontend/ui-primitive-api.md
ApplicationShell/SemanticShell/05-frontend/ui-primitives.md
ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/**
```

## Primitive API requirements

Create `ApplicationShell/SemanticShell/05-frontend/ui-primitive-api.md` defining:

```ts
export type ShellPrimitiveVariant =
  | 'default'
  | 'primary'
  | 'secondary'
  | 'ghost'
  | 'destructive'
  | 'outline'
  | 'muted'

export type ShellPrimitiveSize =
  | 'xs'
  | 'sm'
  | 'md'
  | 'toolbar'
  | 'icon'

export type ShellDensity = 'regular' | 'compact'
```

Each wrapper must expose only approved variants and sizes.

## Wrapper implementation rules

```text
- Raw Radix/shadcn imports are allowed in `semantic-shell/ui/**` only.
- Wrapper files must not import LeumitDB modules.
- Wrapper files must use `cn()` from `semantic-shell/ui/utils.ts`.
- Wrapper files must read style through CSS variables and approved Tailwind utility classes.
- Wrapper props must not expose arbitrary className as a primary styling API for generated surfaces.
- Wrapper props may expose `className` only for shell-owned layout composition, and product use must remain allowlisted by lane 04.
```

## Initial primitives

Implement this first set:

```text
Button
IconButton
Toolbar
Dialog
AlertDialog
StatusBadge
Input
Select
Checkbox
Switch
Tabs
Tooltip
Progress
Table
Tree
SplitPane
EmptyState
Toast
ScrollArea
Separator
```

## Required tests

For each primitive group, add a test covering:

```text
- renders with default variant;
- renders compact density where relevant;
- rejects unsupported variant at TypeScript level through compile-time type usage;
- does not require product CSS;
- exports from `semantic-shell/ui/index.ts` when created.
```

## Curated resource expansion

Add resource notes for these shadcn groups:

```text
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/button.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dialog.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/context-menu.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/select.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/tabs.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/tooltip.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/table.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/input.md
ApplicationShell/SemanticShell/05-frontend/resources/shadcn/checkbox-switch-progress.md
```

Each resource note must be curated and must not dump external docs.

## Commands

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend test -- semantic-shell/ui
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
```

## Acceptance criteria

```text
- All listed primitive wrapper files exist.
- All primitive wrappers import theme tokens through CSS variables or Tailwind classes bound to CSS variables.
- No product import appears in `semantic-shell/ui/**`.
- `ui-primitives.md` lists the implemented primitive files.
- Tests prove primitive rendering and compact state where relevant.
```

## Handoff outputs

```text
- primitive wrapper file list;
- supported variant and size table;
- test output;
- resource notes added.
```
