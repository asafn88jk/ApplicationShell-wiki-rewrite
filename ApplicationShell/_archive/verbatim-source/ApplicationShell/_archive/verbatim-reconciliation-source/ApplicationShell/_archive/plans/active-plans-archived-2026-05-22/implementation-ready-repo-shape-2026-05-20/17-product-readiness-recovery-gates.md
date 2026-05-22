---
id: appshell-product-readiness-recovery-gates-2026-05-20
status: active
kind: recovery-plan
owner: ApplicationShell
readiness: product-blocked
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/16-failed-implementation-audit.md
  - ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-001-authenticated-product-shell/packet.md
  - ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-002-activity-registry-and-api-integration/packet.md
  - ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/w04-003-product-visual-e2e-gate/packet.md
testingDeps:
  - ApplicationShell/tools/validate-product-readiness.py
---

# Product Readiness Recovery Gates

The next implementation pass must start with product walking skeleton recovery. Editor-surface improvements are subordinate to this gate.

## Non-negotiable gates

- [ ] `frontend/src/main.tsx` contains no primary hardcoded product fixture state.
- [ ] Unauthenticated app launch renders login.
- [ ] Login uses `/api/leumitdb/login`; current-user bootstrap uses `/api/leumitdb/me`; logout uses `/api/leumitdb/logout`.
- [ ] Authenticated shell renders an activity registry with user admin, connections, metadata catalog, and virtual databases.
- [ ] User admin is reachable and consumes the existing backend users API.
- [ ] Connections and metadata activities are reachable from navigation.
- [ ] Virtual database activity is not the whole app and does not own shell layout.
- [ ] Production UI contains no visible test/debug telemetry labels.
- [ ] Browser E2E covers login, current user, user admin, connections, metadata, virtual database, and logout.
- [ ] Screenshot review rejects overlap, clipping, dead empty columns, and unusable layout.
- [ ] `validate-product-readiness.py` and `readiness-report.py --strict-product-readiness` pass.

## Recovery packet order

1. `w04-001-authenticated-product-shell`: login/session/bootstrap shell.
2. `w04-002-activity-registry-and-api-integration`: route/mount all core activities with real API adapters.
3. `w04-003-product-visual-e2e-gate`: remove debug leakage, fix layout, add product E2E and screenshot review.

No product-readiness claim may be restored until all three packets are verified.
