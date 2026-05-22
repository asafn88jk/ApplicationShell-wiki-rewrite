---
id: semantic-shell-frontend-current-execution-plan-2026-05-19
status: completed
kind: plan
owner: ApplicationShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/frontend-root.md
  - ApplicationShell/LeumitDB/05-frontend/frontend-root.md
testingDeps:
  - ApplicationShell/frontend package installed
---

# SemanticShell Frontend Current Execution Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or equivalent multi-agent execution. Steps use checkbox (`- [ ]`) syntax for tracking. Keep this file updated as work completes.

**Goal:** Turn the older five-phase frontend implementation pack into the current SemanticShell + LeumitDB frontend runtime without reintroducing stale `schema -> sqlObject`, status toast, or raw product UI patterns.

**Architecture:** SemanticShell owns shell frame, UI primitives, theme, registries, command runtime, Panel, OverlayHost, and editor surface hosts. LeumitDB contributes activities, node classes, surface bindings, UI bindings, fixtures, command handlers, and API adapters through registries. Virtual Databases use the current L1/L2/L3 model: `l1Object`, `vdbSchemaNamespace`, `l2Object`, `l3SavedQuery`.

**Tech Stack:** Vite, React, TypeScript, Vitest, Testing Library, shell-owned CSS variables, shell UI primitive wrappers.

---

## Shared constraints

- Do not edit `ApplicationShell/**`.
- Do not add `StatusToastHost`.
- Do not create LeumitDB shell frame components, product ThemeProvider, or product primitive wrappers.
- Do not import raw Radix/shadcn primitives outside `ApplicationShell/frontend/src/semantic-shell/ui/**`.
- Do not store backend domain objects in shell store.
- Use stable selectors: `data-testid`, `data-command-id`, `data-surface-id`, `data-node-id`.
- Preview execution uses Panel tab `Preview Results` and is capped at 200 rows.
- L1 field range discovery uses Panel tab `Field Ranges` and is disabled for text fields.
- Function Packs activity is included.

---

## Lane A — SemanticShell registries, state, command runtime

Owner: shell runtime worker.

Files owned:

- `ApplicationShell/frontend/src/semantic-shell/state/**`
- `ApplicationShell/frontend/src/semantic-shell/contributions/**`
- `ApplicationShell/frontend/src/semantic-shell/commands/**`
- `ApplicationShell/frontend/src/semantic-shell/events/**`
- `ApplicationShell/frontend/src/semantic-shell/bindings/**`
- `ApplicationShell/frontend/src/semantic-shell/panels/**`
- `ApplicationShell/frontend/src/semantic-shell/secondary/**`
- `ApplicationShell/frontend/src/semantic-shell/app/AppShell.tsx`
- `ApplicationShell/frontend/src/semantic-shell/app/AppShell.test.tsx`
- `ApplicationShell/frontend/src/semantic-shell/index.ts`

Tasks:

- [x] A1. Add product-neutral selection/layout/state types and shell store hook.
- [x] A2. Add contribution, command, UI binding, panel, secondary content, and event registries with duplicate-id rejection.
- [x] A3. Add startup validation for missing command/surface/activity references and unmanaged shell regions.
- [x] A4. Add command dispatcher that returns `applied`, `previewed`, or `rejected` results.
- [x] A5. Refactor `AppShell` to consume a registered contribution model instead of hard-coded activities.
- [x] A6. Add tests for duplicate rejection, unknown command rejection, event unsubscribe, activity switching, tree selection, and Panel/SecondarySideBar lookup.

Verification:

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend test -- --runInBand
```

---

## Lane B — SemanticShell editor surface hosts

Owner: shell surface worker.

Files owned:

- `ApplicationShell/frontend/src/semantic-shell/surfaces/**`
- `ApplicationShell/frontend/src/semantic-shell/ui/table.tsx`
- `ApplicationShell/frontend/src/semantic-shell/ui/tree.tsx`
- `ApplicationShell/frontend/src/semantic-shell/testing/testIds.ts`

Tasks:

- [x] B1. Replace stub `SurfaceHostRegistry` with host registration, lookup, built-in defaults, duplicate rejection.
- [x] B2. Implement `EditorSurfaceHost` resolution from primary selection -> node class -> active variant -> binding -> host.
- [x] B3. Keep `SurfaceHostShell` as common wrapper for loading/empty/error/unsupported/ready, command bar, dirty state, and editor-top issue banner.
- [x] B4. Implement form/table/code/graph hosts against generic models and command bindings, using shell primitives only.
- [x] B5. Emit secondary selection from active form field, table row/cell, code range/issue, graph node/edge only.
- [x] B6. Add tests for built-in host resolution, table value paths, graph selection, code selection, variant switch clearing secondary selection, and unsupported host behavior.

Verification:

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend test -- surfaces
```

---

## Lane C — LeumitDB fixture contribution, current model

Owner: product contribution worker.

Files owned:

- `ApplicationShell/frontend/src/leumitdb/**`
- `ApplicationShell/frontend/src/App.tsx`

Tasks:

- [x] C1. Register five LeumitDB activities: Connections, Metadata Catalog, Virtual Databases, Function Packs, Management.
- [x] C2. Register node classes aligned with current contract packs: `connectionProfile`, `metadataSet`, `schemaNamespace`, `importedTable`, `importedView`, `virtualDatabase`, `l1Object`, `vdbSchemaNamespace`, `l2Object`, `l3SavedQuery`, `functionPack`, `functionSourceFile`, `serverInstance`, `savedState`.
- [x] C3. Add UUID-backed fixture records for connection profiles, active runtime connection, L0 metadata set, L0 relationship, VDB L1/L2/L3, Function Packs, server instance, and saved state.
- [x] C4. Register surface bindings for current model: `l1Object.fieldsTable`, `l1Object.previewSql`, `vdbSchemaNamespace.objectsTable`, `vdbSchemaNamespace.fieldsTable`, `vdbSchemaNamespace.graph`, `l2Object.fieldsTable`, `l2Object.graph`, `l2Object.sql`, `l2Object.preview`, `l3SavedQuery.sql`, `l3SavedQuery.preview`, plus existing non-VDB surfaces.
- [x] C5. Register UI bindings and fixture command handlers, including `previewVirtualDatabaseObject200` and `discoverL1FieldRanges`.
- [x] C6. Wire app to register SemanticShell built-ins plus LeumitDB fixture contribution without hard-coding LeumitDB inside shell components.
- [x] C7. Add tests proving no settings/input SQL/IX nodes, Virtual Databases L1/L2/L3 tree renders, preview/range Panel tabs render, and Function Packs activity renders.

Verification:

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend test -- leumitdb
```

---

## Lane D — API/command seam plan-only skeleton

Owner: integration worker if time allows after A-C.

Files owned:

- `ApplicationShell/frontend/src/leumitdb/api/**`
- `ApplicationShell/frontend/src/leumitdb/commands/**`
- `ApplicationShell/frontend/src/leumitdb/operations/**`
- `ApplicationShell/frontend/src/leumitdb/state/**`

Tasks:

- [ ] D1. Add typed API client wrappers without backend assumptions.
- [ ] D2. Add query key factories.
- [ ] D3. Add command result routing seam.
- [ ] D4. Add operation bridge types for blocking operations.
- [ ] D5. Add tests that `fetch` appears only in `leumitdb/api/**` and no secret values are logged.

Note: execute D only after A-C compile. If A-C need integration time, leave D as pending.

---

## Final verification

- [x] Run frontend typecheck.
- [x] Run frontend lint.
- [x] Run frontend style-boundary lint.
- [x] Run frontend tests.
- [x] Run frontend build.
- [x] Run ApplicationShell resource validator for SemanticShell and LeumitDB.
- [x] Run ApplicationShell contract validators for SemanticShell and LeumitDB.
- [x] Run `git diff --check`.

Commands:

```bash
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend build
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB
git diff --check
```

---

## Progress log

- 2026-05-19: Plan created from `materials/semantic-shell-frontend-5-phase-implementation-pack`, adapted to current SemanticShell/LeumitDB specs.
- 2026-05-19: Dispatched Worker A (runtime registries), Worker B (surface hosts), Worker C (LeumitDB fixture contribution).
- 2026-05-19: Workers A/B/C completed. Integrated Shell runtime with surface host resolution and LeumitDB contribution. Lane D left pending by design.
