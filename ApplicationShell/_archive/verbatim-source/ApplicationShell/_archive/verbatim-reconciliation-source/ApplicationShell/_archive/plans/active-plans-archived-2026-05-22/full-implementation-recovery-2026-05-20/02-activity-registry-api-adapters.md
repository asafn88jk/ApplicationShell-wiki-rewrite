---
id: appshell-full-impl-activity-registry-api-2026-05-20
status: ready
kind: implementation-plan
owner: LeumitDB
readiness: packet-ready
branch: feat/full-impl-activity-api
implementationDeps:
  - ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-002-activity-registry-and-api-integration/packet.md
  - ApplicationShell/LeumitDB/05-frontend/current-activity-model.md
testingDeps:
  - ApplicationShell/frontend/package.json
---

# Activity Registry and API Adapter Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Mount User Admin, Connections, Metadata Catalog, Virtual Databases, Function Packs, and Management as real registered activities backed by API adapters or explicit blocked states.

**Architecture:** Keep `SemanticShell` generic. LeumitDB contributes activity definitions, tree loaders, and surface bindings through one registry consumed by authenticated shell and tests.

**Tech Stack:** React, TypeScript, fetch adapters, Vitest.

---

## Lane A — Activity registry model

**Primary files:**
- Create: `ApplicationShell/frontend/src/leumitdb/product/activityRegistry.tsx`
- Modify: `ApplicationShell/frontend/src/leumitdb/product/leumitDbActivityCatalog.ts`
- Modify: `ApplicationShell/frontend/src/leumitdb/product/leumitDbContribution.ts`
- Test: `ApplicationShell/frontend/src/leumitdb/product/activityRegistry.test.tsx`

- [ ] Write registry test asserting all required activity IDs exist: `users.activity`, `connections.activity`, `metadataCatalog.activity`, `virtualDatabases.activity`, `functionPacks.activity`, `management.activity`.
- [ ] Write registry test asserting `virtualDatabases.activity` is not special-cased as root-only.
- [ ] Add `users.activity` to `LeumitDbActivityId` and catalog.
- [ ] Implement `activityRegistry.tsx` exporting typed activity metadata and role predicates.
- [ ] Update `leumitDbContribution` to source activities from registry, preserving existing fixture records only as fallback display models.
- [ ] Run `pnpm test -- src/leumitdb/product/activityRegistry.test.tsx`.

## Lane B — API adapters for core activities

**Primary files:**
- Create: `ApplicationShell/frontend/src/api/connectionProfiles.ts`
- Create: `ApplicationShell/frontend/src/api/metadataCatalog.ts`
- Create: `ApplicationShell/frontend/src/api/virtualDatabases.ts`
- Create: `ApplicationShell/frontend/src/api/functionPacks.ts`
- Test: `ApplicationShell/frontend/src/api/apiAdapters.test.ts`

- [ ] Write tests that each adapter calls its documented `/api/leumitdb/...` endpoint with credentials included.
- [ ] Implement `connectionProfiles.ts` with list/create/update/delete/connect methods.
- [ ] Implement `metadataCatalog.ts` with list sets, refresh metadata, list objects methods.
- [ ] Implement `virtualDatabases.ts` with list, compile, publish, preview methods.
- [ ] Implement `functionPacks.ts` with list, save source, compile, publish methods.
- [ ] Return typed blocked-state errors when backend endpoints are not yet available instead of silent fixture success.
- [ ] Run adapter tests.

## Lane C — Surface integration

**Primary files:**
- Modify: `ApplicationShell/frontend/src/leumitdb/product/leumitDbContribution.ts`
- Create: `ApplicationShell/frontend/src/leumitdb/product/ActivityApiStatusPanel.tsx`
- Test: `ApplicationShell/frontend/src/leumitdb/product/leumitDbContribution.integration.test.tsx`

- [ ] Write integration test selecting each activity and verifying a non-empty product surface or explicit blocked state.
- [ ] Add an API status model that distinguishes `ready`, `loading`, `empty`, `error`, and `backend-blocked`.
- [ ] Wire Connections surface to `connectionProfiles.ts` adapter.
- [ ] Wire Metadata Catalog surface to `metadataCatalog.ts` adapter or `backend-blocked` state with named endpoint.
- [ ] Wire Virtual Databases surface to `virtualDatabases.ts` adapter or `backend-blocked` state with named endpoint.
- [ ] Wire Function Packs surface to `functionPacks.ts` adapter or `backend-blocked` state with named endpoint.
- [ ] Run integration tests and typecheck.

## Plan-local verification

- [ ] `cd ApplicationShell/frontend && pnpm test -- src/api/apiAdapters.test.ts src/leumitdb/product/activityRegistry.test.tsx src/leumitdb/product/leumitDbContribution.integration.test.tsx`
- [ ] `cd ApplicationShell/frontend && pnpm typecheck && pnpm lint`
- [ ] `python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root ApplicationShell` no longer reports missing `users.ts` or `connectionProfiles.ts`.
