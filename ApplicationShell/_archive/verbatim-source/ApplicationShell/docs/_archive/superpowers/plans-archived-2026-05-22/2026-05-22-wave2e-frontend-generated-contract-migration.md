# Wave 2E Frontend Generated Contract Migration Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development.

**Goal:** Remove handwritten frontend DTO shadows and route all backend-changing UI actions through generated commands/API adapters.

## Tasks

- [ ] Inventory all direct `fetch` and product API wrappers.
- [ ] Replace direct fetches with generated frontend API client or manifest-approved adapter.
- [ ] Inventory command id string literals and migrate to generated canonical ids.
- [ ] Replace local `CommandRequest`, `CommandResult`, validation issue, graph candidate DTOs with generated contracts.
- [ ] Validate LeumitDB fixture contribution against node classes, surface bindings, UI bindings, command contracts, and workbench contribution pack before startup.
- [ ] Add graph gesture command candidate validation: stable command id, target kind/id, graph id, disabled reasons, backend verdict.

## Verification

```bash
cd implementations/leumitdb
pnpm run contracts:check
pnpm run lint
pnpm --filter @leumitdb/frontend test
```
