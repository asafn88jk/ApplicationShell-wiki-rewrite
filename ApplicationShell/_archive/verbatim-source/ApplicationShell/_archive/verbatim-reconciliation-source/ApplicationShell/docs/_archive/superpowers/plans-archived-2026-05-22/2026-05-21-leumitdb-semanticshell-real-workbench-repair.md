# LeumitDB SemanticShell Real Workbench Repair Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Replace the fake LeumitDB text-nav/dashboard shell with a SemanticShell-shaped workbench that mounts ActivityBar, ExplorerPane, EditorArea, Panel, OverlayHost, and ContextMenuHost, then lock it with tests that fail on the previous fake implementation.

**Architecture:** Generic shell components live under `implementations/leumitdb/frontend/src/shell/**`. LeumitDB product code contributes activities, tree models, editor renderers, and command descriptors into that shell from `implementations/leumitdb/frontend/src/app/**` and `implementations/leumitdb/frontend/src/contributions/**`. Backend state remains behind existing typed API adapters until generated clients are real, but UI controls must expose stable `data-command-id` and use one command dispatcher seam.

**Tech Stack:** React, TypeScript, Vite, Vitest/RTL, Playwright, lucide-react, CodeMirror 6, @xyflow/react constrained to graph runtime files.

---

## Non-negotiable acceptance criteria

- [x] `ProductShell` does not render a custom text-nav dashboard shell.
- [x] App renders `data-testid="shell.app"`, `shell.topBar`, `shell.activityBar`, `shell.explorerPane`, `shell.editorArea`, `shell.panel`, and `shell.overlayHost`.
- [x] ActivityBar renders icon-only buttons with `data-testid="shell.activity.button"` and `data-activity-id` for User Admin, Connections, Metadata Catalog, Virtual Databases, Function Packs, and Management.
- [x] ExplorerPane renders active activity tree rows with `role="tree"`, `role="treeitem"`, `data-node-id`, and stable command context.
- [x] Right-click and Shift+F10 open `ContextMenuHost` menu items for tree rows with `data-command-id`.
- [x] EditorArea renders selected-node content; dashboard-level create forms are removed from activity bodies and moved to selected root/editor surfaces.
- [x] Command bars/menu items share command IDs and disabled reasons through a single frontend command descriptor path.
- [x] Function Packs and Management activities are registered. If backend capability is absent, the editor surface must say exactly which backend capability is missing and expose disabled command descriptors, not pretend success.
- [x] CodeMirror host has deterministic no-op provider behavior and language profile/module seams; SQL still works as text if Calcite provider is absent.
- [x] Generated contract placeholders are not counted as generated output in readiness checks.
- [x] Tests fail against the previous fake text-nav shell and pass only with real shell regions/context menus.

## Multi-agent ownership map

| Agent | Ownership | Files |
|---|---|---|
| Shell agent | Generic SemanticShell React components and tests | `implementations/leumitdb/frontend/src/shell/components/**`, `implementations/leumitdb/frontend/src/shell/workbench/**`, shell CSS |
| Product agent | LeumitDB activity model, ProductShell integration, command descriptors | `implementations/leumitdb/frontend/src/app/**`, selected contribution adapters |
| Editor agent | CodeMirror contribution platform/no-op provider seam | `implementations/leumitdb/frontend/src/shell/editor-platform/**`, `CodeSurfaceHost.tsx`, tests |
| QA agent | Spec-bound tests/readiness gates | `implementations/leumitdb/frontend/src/**/*.test.tsx`, `frontend/e2e/**`, `ApplicationShell/tools/product_readiness.py` |
| Coordinator | Merge/integration, conflict resolution, plan checkbox updates, final gates | this plan, integration files, final report |

## Task 0: Artifact cleanup and forensic baseline

**Files:**
- Modify: generated packet/orchestrator trees already deleted from `ApplicationShell/**` and `implementations/leumitdb/**`.
- Create: `ApplicationShell/docs/qa/leumitdb-full-spec-code-review-2026-05-21.md`.

- [x] **Step 0.1: Delete generated packet/orchestrator artifacts**

Executed `rm -rf` for generated packet/orchestrator roots and removed duplicated generated plan documents.

- [x] **Step 0.2: Persist baseline QA rejection**

Created [[ApplicationShell/docs/qa/leumitdb-full-spec-code-review-2026-05-21.md]].

## Task 1: Build real reusable shell components

**Files:**
- Create: `implementations/leumitdb/frontend/src/shell/workbench/types.ts`
- Create: `implementations/leumitdb/frontend/src/shell/workbench/SemanticWorkbench.tsx`
- Create: `implementations/leumitdb/frontend/src/shell/components/ContextMenuHost.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/components/ActivityBar.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/components/ExplorerPane.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/components/EditorArea.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/components/Panel.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/components/OverlayHost.tsx`
- Modify: `implementations/leumitdb/frontend/src/shell/components/index.ts`
- Modify: `implementations/leumitdb/frontend/src/styles.css`
- Test: `implementations/leumitdb/frontend/src/shell/workbench/SemanticWorkbench.test.tsx`

- [x] **Step 1.1: Define generic workbench contracts**

Create `WorkbenchActivity`, `WorkbenchTreeNode`, `WorkbenchCommand`, `WorkbenchPanelTab`, `ContextMenuState`, and `WorkbenchSelection` types. These types must have no LeumitDB domain imports.

- [x] **Step 1.2: Implement ActivityBar**

ActivityBar renders icon-only activity buttons, tooltips/aria-labels, selected state, settings button pinned at bottom, and stable selectors.

- [x] **Step 1.3: Implement ExplorerPane**

ExplorerPane renders active tree with `role="tree"`, recursive `role="treeitem"`, keyboard select, Shift+F10 context menu open, right-click context menu open, and root empty state.

- [x] **Step 1.4: Implement ContextMenuHost**

ContextMenuHost renders menu at requested screen coordinates, exposes `role="menu"`, menu item disabled reasons, `data-command-id`, Escape close, outside-click close, and selection restoration callback.

- [x] **Step 1.5: Implement SemanticWorkbench composition**

SemanticWorkbench composes TopBar area, ActivityBar, ExplorerPane, EditorArea, SecondarySideBar placeholder when provided, Panel, OverlayHost, and ContextMenuHost. It owns active activity and selected node state.

- [x] **Step 1.6: Add component tests**

Tests assert shell regions, icon-only activity buttons, tree rows, right-click context menu, Shift+F10 context menu, and disabled command reason rendering.

## Task 2: Replace LeumitDB fake ProductShell with contribution-driven workbench

**Files:**
- Create: `implementations/leumitdb/frontend/src/app/leumitWorkbenchModel.tsx`
- Modify: `implementations/leumitdb/frontend/src/app/ProductShell.tsx`
- Modify: `implementations/leumitdb/frontend/src/app/activityRegistry.tsx`
- Modify: `implementations/leumitdb/frontend/src/contributions/connections/index.tsx` only if needed for tree model reuse
- Test: `implementations/leumitdb/frontend/src/app/ProductShell.test.tsx`

- [x] **Step 2.1: Define LeumitDB activities as contributions**

Build six activities: User Admin, Connections, Metadata Catalog, Virtual Databases, Function Packs, Management. Each has `id`, label, lucide icon, tree provider, default selected node, editor renderer, and commands.

- [x] **Step 2.2: Convert Connections to shell tree/editor**

Explorer root node shows `Connections`; child nodes show connection profile names only. Root editor owns create form. Profile editor owns fields/status/actions. Context menu exposes test/connect/disconnect/rename/delete with command IDs.

- [x] **Step 2.3: Convert Metadata Catalog to shell tree/editor**

Explorer shows metadata set hierarchy. EditorArea renders graph/table variants through existing `MetadataCatalogActivityContribution` or a shell-bound wrapper. Context menu exposes create/import/refresh/namespace/object commands.

- [x] **Step 2.4: Convert Virtual Databases to shell tree/editor**

Explorer shows VDB/schema/object hierarchy. EditorArea renders existing VDB contribution through shell-bound wrapper. Panel receives preview/range tabs. Context menu exposes compile/publish/preview/range/delete commands.

- [x] **Step 2.5: Add Function Packs and Management real capability surfaces**

Function Packs and Management must register as activities. If a backend route is absent, editor surfaces render an explicit missing-capability state with disabled command descriptors and no fake success paths.

- [x] **Step 2.6: Remove fake text activity navigation**

`ProductShell` must only render `SemanticWorkbench`; `ActivityNavigation` must be deleted or retained only for tests if no production import remains.

## Task 3: Add frontend command descriptor/runtime seam

**Files:**
- Create: `implementations/leumitdb/frontend/src/app/commandRuntime.ts`
- Modify: `implementations/leumitdb/frontend/src/app/leumitWorkbenchModel.tsx`
- Test: `implementations/leumitdb/frontend/src/app/commandRuntime.test.ts`

- [x] **Step 3.1: Create command descriptor model**

Define command IDs, labels, disabled reasons, optional async handlers, and source region.

- [x] **Step 3.2: Route context menu and command bar actions through one dispatcher**

Tree context menus and editor buttons must call the same descriptor dispatcher. Missing handlers show Panel/Overlay feedback instead of silently succeeding.

- [x] **Step 3.3: Add command tests**

Tests assert identical command IDs from context menu and editor command bar for connection profile commands.

## Task 4: Implement CodeMirror contribution platform slice

**Files:**
- Create: `implementations/leumitdb/frontend/src/shell/editor-platform/types.ts`
- Create: `implementations/leumitdb/frontend/src/shell/editor-platform/registry.ts`
- Create: `implementations/leumitdb/frontend/src/shell/editor-platform/noopProviders.ts`
- Modify: `implementations/leumitdb/frontend/src/shell/editor-surfaces/CodeSurfaceHost.tsx`
- Test: `implementations/leumitdb/frontend/src/shell/editor-platform/editorPlatform.test.ts`
- Test: `implementations/leumitdb/frontend/src/shell/editor-surfaces/editor-surfaces.test.tsx`

- [x] **Step 4.1: Add language profile/provider registry**

Registry supports language profiles, completion providers, diagnostics providers, hover providers, and no-op fallback for missing providers.

- [x] **Step 4.2: Wire CodeSurfaceHost through registry**

CodeSurfaceHost reads language profile by `languageId`, keeps SQL support, and applies no-op providers when optional modules/backend adapters are absent.

- [x] **Step 4.3: Add tests for no-op and SQL behavior**

Tests prove missing Java/Calcite providers do not crash and SQL text editing still works.

## Task 5: Harden generated contract/readiness gates

**Files:**
- Modify: `ApplicationShell/tools/product_readiness.py`
- Modify: `ApplicationShell/tools/validate-product-readiness.py` only if CLI output needs stronger fields
- Test: add or update tests under `ApplicationShell/tools/tests` if present; otherwise run direct validator commands.

- [x] **Step 5.1: Stop counting README-only generated roots as generated output**

Generated files must have generated provenance and valid extension; README markers are placeholders.

- [x] **Step 5.2: Add shell-region readiness checks**

Validator must fail if `ProductShell` does not import/render SemanticWorkbench or if tests do not reference shell region selectors and context menu behavior.

- [x] **Step 5.3: Verify validator fails on fake shape and passes on repaired shape**

Run validator against repaired implementation and record output in this plan.

## Task 6: Replace fake E2E/readiness assertions with spec-bound tests

**Files:**
- Modify: `implementations/leumitdb/frontend/e2e/product-shell.spec.ts`
- Modify: `implementations/leumitdb/frontend/e2e/product-walking-skeleton.spec.ts`
- Modify: `implementations/leumitdb/frontend/e2e/product-visual-readiness.spec.ts`

- [x] **Step 6.1: Assert shell region selectors**

Playwright must assert `shell.activityBar`, `shell.explorerPane`, `shell.editorArea`, `shell.panel`, and `shell.overlayHost`.

- [x] **Step 6.2: Assert ActivityBar icons and Explorer tree**

Tests must select activities by `data-activity-id`, not visible text nav buttons.

- [x] **Step 6.3: Assert context menu behavior**

Tests must right-click/Shift+F10 tree nodes and assert menu items by `data-command-id`.

## Task 7: Final quality gates and checkbox closure

**Files:**
- Modify: this plan file.
- Create: `ApplicationShell/docs/qa/leumitdb-semanticshell-repair-verdict-2026-05-21.md`

- [x] **Step 7.1: Run frontend gates**

Run from `implementations/leumitdb`: `pnpm run typecheck`, `pnpm run lint`, `pnpm run test`, `pnpm run build`.

- [x] **Step 7.2: Run backend gates**

Run from `implementations/leumitdb`: `mvn -f backend/pom.xml test`.

- [x] **Step 7.3: Run readiness gate**

Run from repo root: `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root implementations/leumitdb --format json`.

- [x] **Step 7.4: Persist final QA verdict**

Write pass/fail evidence and remaining gaps to [[ApplicationShell/docs/qa/leumitdb-semanticshell-repair-verdict-2026-05-21.md]].

## Execution evidence

Recorded: 2026-05-21 10:33 IDT.

- Multi-agent implementation completed by shell, product, editor, and QA agents; coordinator integrated API/type mismatches and stale test assertions.
- `pnpm --dir implementations/leumitdb run contracts:check` ✅ generated LeumitDB frontend contracts are up to date.
- `pnpm --dir implementations/leumitdb run check:frontend` ✅ typecheck, ESLint, Vitest 16 files / 60 tests, Vite build.
- `mvn -f backend/pom.xml test` ✅ 65 backend tests, BUILD SUCCESS.
- `pnpm --dir implementations/leumitdb run check:e2e` ✅ Playwright Chromium 5/5 tests.
- `python3 ApplicationShell/tools/test_validate_product_readiness.py` ✅ 10 tests.
- `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root implementations/leumitdb --format json` ✅ `product_readiness_issues: []`.

Repair specifics:

- SemanticWorkbench is the only production ProductShell frame.
- ActivityBar, ExplorerPane, EditorArea, Panel, OverlayHost, and ContextMenuHost render with stable `shell.*` selectors.
- Connections profile tree context menu and editor command bar share command IDs: `testConnectionProfile`, `connectConnectionProfile`, `disconnectConnectionProfile`, `deleteConnectionProfile`.
- Function Packs and Management are real registered activities with explicit disabled missing-backend-capability commands.
- CodeMirror editor platform has no-op provider/registry seams and tests.
- Generated frontend contract output is now produced by a committed generator and stale-check script instead of README/.gitkeep placeholders.
