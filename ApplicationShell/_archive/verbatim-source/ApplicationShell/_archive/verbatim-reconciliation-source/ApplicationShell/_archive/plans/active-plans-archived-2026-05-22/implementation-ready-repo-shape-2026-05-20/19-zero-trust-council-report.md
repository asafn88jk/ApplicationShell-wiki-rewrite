---
id: appshell-zero-trust-council-report-2026-05-20
status: completed
kind: council-report
owner: ApplicationShell
readiness: product-blocked
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/18-zero-trust-execution-system.md
testingDeps:
  - ApplicationShell/tools/validate-zero-trust-packets.py
  - ApplicationShell/tools/validate-manifest-diff.py
  - ApplicationShell/tools/validate-product-readiness.py
---

# Zero-trust council report

Council session: `council-20260520-142639`
Created: 2026-05-20 14:36 IDT

## Council Recommendation

Convert the system to zero-trust before launching the second implementation round. Do not trust packet prose, handoff claims, or slice tests unless they are backed by pre-set AC, exact file manifests, manifest/diff validation, persisted per-feature code review, verification evidence, and telemetry/RCA.

## Summary

All agents agreed that the prior failure was a process and measurement failure, not a mere UI defect. The required file manifest existed as unenforced prose/slice planning; it did not exist as a product-scope, pre-implementation, diff-checked, review-backed contract.

## Consensus Points

- The previous product-readiness claim was invalid.
- Historical packets are slice evidence only.
- Active recovery packets need exact FM-* file manifests and AC-* acceptance criteria before implementation.
- Every feature needs a persisted `code-review.md` report.
- The implementation diff must be compared against the manifest.
- Login/session/user admin/activity registry/product journey are product gates, not optional polish.
- Telemetry must record omissions as incidents, not only observed runtime failures.
- The second round must fail fast if manifests, reviews, visual evidence, or product-readiness gates are missing.

## Recommendations

1. **Architect**: Separate slice readiness from product readiness with a zero-trust state machine and product rollup gate.
2. **Builder**: Add validators and templates so file manifests and code-review reports are mechanically required.
3. **Guardian**: Treat missing product journeys, missing reviews, and debug leakage as critical blocking incidents.
4. **Security**: Require real frontend consumption of auth/session/user-management APIs; reject hardcoded sessions and demo bypasses.
5. **Advocate**: Require concrete UI-control AC and visual evidence for login, shell, user admin, activities, VDB, editor surfaces, and logout.
6. **Analyst**: Make every dashboard claim trace to feature ID, packet ID, AC ID, FM ID, diff/commit, review report, verification artifact, and incidents.

## Dissenting Views

No unresolved dissent. Builder and Advocate warned about overhead, but both agreed the overhead is justified because the previous system produced false readiness.

## Unresolved Concerns

- Implementation repo still fails the product-readiness validator until wave-04 is implemented.
- Historical packets do not pass strict zero-trust validation and must remain labeled slice evidence unless upgraded.
- Code-review reports are currently pending placeholders; they must be completed after implementation evidence exists.

## Security Considerations

Security explicitly denied readiness based on backend auth files existing. Readiness requires the runtime frontend path to call `/api/leumitdb/login`, `/api/leumitdb/me`, and `/api/leumitdb/logout`; protected UI must not render before session bootstrap; user admin must be mounted and role-aware; hardcoded demo state must be absent from product entrypoints.

## Research Conducted

No external research was conducted. The council based recommendations on local repository evidence and the observed failed implementation.

| Agent | Searches | Key Findings |
|---|---:|---|
| Architect | 0 | Missing canonical product feature graph and enforced manifest/review gates. |
| Builder | 0 | Existing manifest requirement was prose-only; add validators/templates/diff checks. |
| Guardian | 0 | Quality gates tested slices, not product journeys; omissions must become incidents. |
| Security | 0 | Backend auth existence is not security implementation without frontend/session wiring. |
| Advocate | 0 | User value requires login, shell, nav, user admin, real activities, visual evidence. |
| Analyst | 0 | Telemetry measured local completion instead of falsifiable product readiness. |

**Sources Cited:** No external sources. Local repo evidence dominates this failure analysis.

## Implemented council actions in this pass

- [x] Added `ApplicationShell/tools/validate-zero-trust-packets.py`.
- [x] Added `ApplicationShell/tools/validate-manifest-diff.py`.
- [x] Integrated zero-trust counts and strict exit flags into `ApplicationShell/tools/readiness-report.py`.
- [x] Added zero-trust packet and code-review templates.
- [x] Rewrote active wave-04 packet manifests as exact FM-* tables.
- [x] Added per-feature `code-review.md` reports and `manifest.lock` files for active wave-04 packets.
- [x] Updated `ApplicationShell/spec-system.md` with the zero-trust gate.
- [x] Persisted this council report.

## Required next implementation gate

The second implementation round may start only after the executor confirms:

```bash
python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight
python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root /Users/anahum/git/leumitdb
```

It may not claim product readiness until:

```bash
python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root /Users/anahum/git/leumitdb
python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --strict-product-readiness --implementation-root /Users/anahum/git/leumitdb
```

both exit 0, and all active packet `code-review.md` reports have final approved decisions.
