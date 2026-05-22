# Wave 2F Style / Theme Shell Cleanup Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development.

**Goal:** Make shell UI style and primitive rules contract-consistent and enforceable.

## Tasks

- [ ] Decide and apply density vocabulary: `compact|comfortable` at shell boundaries unless migration map is explicitly added.
- [ ] Remove/deprecate `status` region from UI binding schemas unless a later v1 status bar decision reverses it.
- [ ] Centralize primitive vocabulary across UI binding schema, `ui-primitives.md`, frontend-shell spec, and style guardrails.
- [ ] Contract `SurfaceHostProps`: dirty state, validation issues, command dispatcher, secondary selection callback.
- [ ] Align style-boundary fixture location and docs.
- [ ] Harden style lint parity: no raw shadcn outside wrappers, no raw Tailwind colors outside theme, no undeclared command button marker, no raw React Flow outside graph adapter boundary.

## Verification

```bash
cd implementations/leumitdb
pnpm run lint
pnpm run contracts:check
```
