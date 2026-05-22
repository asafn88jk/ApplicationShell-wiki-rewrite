---
id: appshell-failed-implementation-audit-2026-05-20
status: active
kind: failure-audit
owner: ApplicationShell
readiness: product-blocked
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/implementation-handoff.md
  - ApplicationShell/LeumitDB/implementation-packets/readiness-dashboard.md
testingDeps:
  - ApplicationShell/tools/validate-product-readiness.py
  - ApplicationShell/tools/readiness-report.py
---

# Failed Implementation Audit — Product Readiness Gate

Date: 2026-05-20 14:10 IDT
Implementation inspected: `/Users/anahum/git/leumitdb` on branch `exec/appshell-ready-2026-05-20`.

## Verdict

The previous implementation-ready claim is invalidated. The packet chain verified editor-surface and backend slices, but the implementation repo fails product readiness.

## Evidence from the failed implementation

- `frontend/src/main.tsx` declares hardcoded `virtualDatabaseState` and uses it as the production app state.
- `frontend/src/main.tsx` imports and renders `VirtualDatabasesActivityContribution` directly as the app content.
- The production entrypoint does not route to user administration, connection profiles, or metadata catalog activities.
- Backend auth exists in `SelfUserController` and `SecurityConfig`, but the frontend has no `frontend/src/api/auth.ts` adapter and no login/bootstrap flow.
- `frontend/src/api/README.md` names future generated API clients, but `frontend/src/generated/contracts/leumitdb/**` contains only `.gitkeep` placeholders.
- Visible product UI exposes test/debug state: `secondary-selection-state`, `surface-change-state`, `No secondary selection`, and `No surface change`.
- Playwright coverage is selector/editor-surface smoke, not a product journey through login, current user, user admin, connections, metadata, VDB, and logout.
- No screenshot review artifact exists to reject the overlapping/cramped UI shown by the failed run.

## Root cause

The plan confused slice readiness with product readiness. Packet-local checks proved selected components and runtime tests; no top-level walking-skeleton gate forced the implementation repo to boot as a real authenticated application.

## Required correction

- Downgrade the prior handoff/dashboard product-readiness claims.
- Add a strict product-readiness gate to the spec system.
- Add a validator that fails the current implementation until the real product shell exists.
- Add recovery packets for authenticated shell, activity registry/API integration, visual sanity, and product E2E.

## Mechanical proof

Current validator result is expected to fail until recovery packets are implemented:

```bash
python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root /Users/anahum/git/leumitdb
```

As of this audit, the validator reports critical/major failures for hardcoded fixture boot, direct single-activity boot, missing frontend auth adapter, missing product E2E, missing generated/API integration, visible debug state, and missing screenshot review.
