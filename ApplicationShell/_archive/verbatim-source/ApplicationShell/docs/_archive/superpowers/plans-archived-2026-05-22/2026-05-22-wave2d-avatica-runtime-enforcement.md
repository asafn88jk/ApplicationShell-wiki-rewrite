# Wave 2D Avatica Runtime Enforcement Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development.

**Goal:** Make Avatica runtime-only: profile-routed auth, active snapshot visibility, no DDL/authoring path, no internal RAW/L1/L2/L3 default exposure.

## Tasks

- [ ] Ensure URL parser requires `/avatica/{virtualDatabaseId}/{connectionProfileName}` semantics.
- [ ] Ensure BASIC auth uses LeumitDB credentials, never IBM i credentials in URL/properties.
- [ ] Resolve IBM i runtime profile server-side only after LeumitDB authorization.
- [ ] Restrict Avatica metadata/query services to active compiled snapshot refs.
- [ ] Add tests proving working state is invisible until snapshot activation.
- [ ] Add tests proving DDL/CREATE/ALTER/DROP cannot create saved views or mutate product state.
- [ ] Add guardrail preventing visible `RAW_*`, `L1_*`, `L2_*`, `L3_*` schemas unless explicit debug capability exists.

## Verification

```bash
cd implementations/leumitdb
mvn -f backend/pom.xml test
pnpm run check:semantic-shell
```
