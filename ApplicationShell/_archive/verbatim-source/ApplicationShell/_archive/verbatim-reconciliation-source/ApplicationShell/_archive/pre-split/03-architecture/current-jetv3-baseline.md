# Current JETv3 Baseline

## Purpose

Capture current JETv3 frontend shell facts before designing ApplicationShell.

Source checked: `/home/anahum/git/JETv3/apps/web` and `/home/anahum/workspace/collab/JETv3/architecture/frontend`.

## Current Stack

| Concern | Current JETv3 choice |
|---|---|
| App | Vite React TypeScript |
| React | React 19 |
| Browser route | single SPA app entry; no workbench URL router in core |
| Server state | TanStack Query |
| Shell/feature state | Zustand |
| Forms | react-hook-form + zod |
| UI primitives | Radix/shadcn-style local wrappers |
| Icons | lucide-react |
| Styling | Tailwind CSS v4 |
| Graph | `@xyflow/react` |
| Editor | CodeMirror |
| Tests | Vitest, Testing Library, Playwright, MSW |

## Current Runtime Shape

Current workbench runtime lives in:

```text
apps/web/src/workbench-runtime
```

It has:

- `WorkbenchRuntimeProvider`
- `WorkbenchContribution`
- `WorkbenchContext`
- activity registry
- explorer registry
- content registry
- command registry/service
- selection service
- event bus
- Zustand store
- current JETv3 URL state helpers, not adopted for ApplicationShell core

## Current Contribution Shape

Current contribution interface:

```ts
export type WorkbenchContribution = {
  id: string
  registerActivities(registry: ActivityRegistry): void
  registerExplorers(registry: ExplorerRegistry): void
  registerContent(registry: ContentRegistry): void
  registerCommands(registry: CommandRegistry): void
}
```

## Current Runtime State

Current store fields:

- active activity id
- explorer width
- expanded node ids
- selection

## Current Event Names

- `activity.changed`
- `selection.changed`
- `command.executed`

## ApplicationShell Rule

ApplicationShell starts from this observed pattern, then removes product-specific assumptions.
