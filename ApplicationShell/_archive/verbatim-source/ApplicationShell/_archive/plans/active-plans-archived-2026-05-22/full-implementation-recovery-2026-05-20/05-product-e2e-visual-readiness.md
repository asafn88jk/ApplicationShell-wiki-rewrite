---
id: appshell-full-impl-product-e2e-visual-2026-05-20
status: ready
kind: implementation-plan
owner: ApplicationShell
readiness: packet-ready
branch: feat/full-impl-product-e2e-visual
implementationDeps:
  - ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-003-product-visual-e2e-gate/packet.md
  - ApplicationShell/tools/validate-product-readiness.py
testingDeps:
  - ApplicationShell/frontend/package.json
---

# Product E2E and Visual Readiness Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add product journey coverage and persisted visual review evidence so product-readiness no longer depends on selector smoke or unreviewed screenshots.

**Architecture:** Add Playwright-compatible E2E configuration if absent, run against the local Vite app with mocked API fixtures when backend is not co-started, and persist human-readable screenshot review tables.

**Tech Stack:** Playwright or Vitest/browser fallback, Vite, React Testing Library, Markdown evidence artifacts.

---

## Lane A — E2E harness

**Primary files:**
- Modify: `ApplicationShell/frontend/package.json`
- Create: `ApplicationShell/frontend/playwright.config.ts`
- Create: `ApplicationShell/frontend/e2e/product-walking-skeleton.spec.ts`
- Create: `ApplicationShell/frontend/e2e/fixtures/productApiMocks.ts`

- [ ] Add `@playwright/test` dev dependency only if not already available in lockfile.
- [ ] Add scripts: `test:e2e` and `check:e2e`.
- [ ] Configure web server command `pnpm dev --host 127.0.0.1` and base URL.
- [ ] Implement API route mocks for login, me, logout, users, connection profiles, metadata catalog, virtual databases, and function packs.
- [ ] Write journey: unauthenticated launch shows login and hides protected shell.
- [ ] Write journey: login shows identity and all required activities.
- [ ] Write journey: navigate User Admin, Connections, Metadata Catalog, Virtual Databases, Function Packs, Management.
- [ ] Write journey: enter an editor/code surface and verify no debug/test strings leak.
- [ ] Write journey: logout returns to login.

## Lane B — Visual artifact capture and review

**Primary files:**
- Create: `ApplicationShell/ai-docs/product-readiness/screenshot-review.md`
- Create: `ApplicationShell/ai-docs/product-readiness/artifacts/README.md`
- Modify: `ApplicationShell/frontend/e2e/product-walking-skeleton.spec.ts`

- [ ] Capture 1440px screenshot for login.
- [ ] Capture 1440px screenshot for authenticated shell.
- [ ] Capture 1440px screenshot for user admin.
- [ ] Capture 1440px screenshot for virtual database editor surface.
- [ ] Capture 1920px screenshot for authenticated shell.
- [ ] Capture 1920px screenshot for metadata catalog.
- [ ] Create screenshot review table with columns: Screen, Width, Artifact, Pass/Fail, Rejection checks, Notes.
- [ ] Record explicit pass/fail decisions for overlap, clipping, debug leakage, dead panels, and empty surfaces.

## Lane C — Readiness validator closure

**Primary files:**
- Modify: `ApplicationShell/tools/validate-product-readiness.py` only if it needs path updates for this repository shape.
- Test: `ApplicationShell/tools/test_validate_product_readiness.py` if validator is modified.

- [ ] Run product-readiness validator and capture exact remaining issues.
- [ ] If e2e or screenshot paths differ from validator expectations, update validator and tests instead of bypassing checks.
- [ ] Ensure validator detects the new E2E journey file and screenshot review artifact.
- [ ] Ensure validator still fails if screenshot review is empty.

## Plan-local verification

- [ ] `cd ApplicationShell/frontend && pnpm test:e2e`
- [ ] `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root ApplicationShell`
- [ ] `python3 ApplicationShell/tools/readiness-report.py --root ApplicationShell --strict-product-readiness --implementation-root ApplicationShell`
