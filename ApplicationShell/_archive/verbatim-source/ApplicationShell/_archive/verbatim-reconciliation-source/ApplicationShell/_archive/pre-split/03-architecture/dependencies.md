# Dependencies

## Purpose

Track actual package choices and adoption decisions.

## Current Status

`ApplicationShell` has specs only. No implementation `package.json` exists here yet.

Do not claim a dependency is installed until it appears in implementation files.

## JETv3 Baseline

Current JETv3 frontend uses:

| Concern | Package |
|---|---|
| React app | `react`, `react-dom`, `vite`, TypeScript |
| Browser route | single SPA app entry; no workbench URL router in core |
| Server state | `@tanstack/react-query` |
| Local state | `zustand` |
| Forms | `react-hook-form`, `zod`, `@hookform/resolvers` |
| UI primitives | Radix packages + local wrappers |
| Tables | `@tanstack/react-table`, `@tanstack/react-virtual` |
| Graph | `@xyflow/react` |
| Editor | CodeMirror packages |
| Icons | `lucide-react` |
| Styling | Tailwind CSS v4 |
| Tests | Vitest, Testing Library, Playwright, MSW |

## ApplicationShell Position

Treat these as the starting baseline, not final law.

For each package:

- adopt if it fits shell v1;
- replace only with explicit reason;
- defer if not needed by shell core.

## Dependency Rules

- Prefer common packages.
- One package, one job.
- Wrap package-specific UI primitives where useful.
- Keep product specs free of package details unless package behavior affects product UX.
- Do not introduce extra packages in specs without need.

## UI Dependency Position

ApplicationShell adopts shadcn-style local wrappers over Radix primitives for v1 UI primitives.

Theme is central shell state. Contributions do not define separate theme systems.
