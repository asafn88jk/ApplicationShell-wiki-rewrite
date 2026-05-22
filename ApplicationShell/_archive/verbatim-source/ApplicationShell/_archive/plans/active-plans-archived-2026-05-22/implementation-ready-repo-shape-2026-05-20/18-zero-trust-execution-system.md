---
id: appshell-zero-trust-execution-system-2026-05-20
status: active
kind: plan
owner: ApplicationShell
readiness: product-blocked
implementationDeps:
  - ApplicationShell/spec-system.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/16-failed-implementation-audit.md
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/17-product-readiness-recovery-gates.md
testingDeps:
  - ApplicationShell/tools/validate-zero-trust-packets.py
  - ApplicationShell/tools/validate-manifest-diff.py
  - ApplicationShell/tools/validate-product-readiness.py
  - ApplicationShell/tools/readiness-report.py
---

# Zero-trust execution system

Created 2026-05-20 14:36 IDT after the failed LeumitDB implementation pass.

## Verdict on the prior manifest claim

The prior file-manifest claim was false at product scope.

What existed:

- slice-local manifests for editor/runtime packets;
- dependency prose and packet checklists;
- post-hoc handoff changed-file lists.

What did **not** exist:

- a required product-feature file manifest for login/session/user-admin/activity-registry/product shell;
- a validator that rejected vague or missing manifests;
- diff-to-manifest comparison;
- persisted per-feature code-review reports;
- a product walking-skeleton gate that failed the hardcoded single-activity boot.

Therefore the previous manifest requirement was functionally fake: it was prose, not an enforceable execution contract.

## Zero-trust principle

No claim is trusted because an agent, packet, dashboard, or handoff says it is true.

Every feature claim must trace through this chain:

```text
Feature ID
  -> packet.md with pre-set AC and required FM manifest
  -> manifest.lock before implementation
  -> implementation diff / commit range
  -> validate-manifest-diff.py result
  -> code-review.md with AC/FM evidence and incident RCA
  -> verification.md command/artifact evidence
  -> telemetry.md failure accounting
  -> readiness dashboard rollup
```

A missing link blocks readiness.

## Required active packet files

Every active feature packet must contain:

- [ ] `packet.md`
- [ ] `manifest.lock`
- [ ] `code-review.md`
- [ ] `verification.md`
- [ ] `progress.md`
- [ ] `telemetry.md`
- [ ] `handoff.md`

## Required packet sections

Every active `packet.md` must contain:

- [ ] `## Purpose`
- [ ] `## Non-goals`
- [ ] `## Preset acceptance criteria`
- [ ] `## Required file manifest`
- [ ] `## Dependency order`
- [ ] `## Dependency impact matrix`
- [ ] `## Concrete UI specification`
- [ ] `## State management and API contracts`
- [ ] `## Technical background and offline examples`
- [ ] `## Code review gate`
- [ ] `## Required verification commands`
- [ ] `## Acceptance criteria`
- [ ] `## Required execution logging`

## Required file manifest schema

Each manifest row is exact and reviewable:

| Column | Requirement |
|---|---|
| `ID` | Stable `FM-*` identifier. |
| `Absolute path` | Exact `/Users/anahum/git/leumitdb/...` path. |
| `Action` | One of `create`, `modify`, `delete`, `verify-only`. |
| `AC links` | One or more pre-set `AC-*` identifiers. |
| `Purpose / required change` | Why the file is required. |
| `If this changes, also inspect` | Dependency impact list. |
| `Verification` | Concrete command or artifact. |
| `Reviewer focus` | Concrete code-review concern. |

Forbidden manifest content:

- [ ] no `modify/create` combined actions;
- [ ] no owned-source `**` globs;
- [ ] no `TBD`, `TODO`, `later`, `as needed`, `etc.`, or ellipses;
- [ ] no unbounded “related files” escape hatch;
- [ ] no changed file outside manifest without recorded amendment.

## Required code-review report

Each feature must persist `code-review.md` before implementation starts. It begins pending and must be completed before verified state.

Required sections:

- [ ] `## Review status`
- [ ] `## Pre-set review scope`
- [ ] `## Manifest conformance review`
- [ ] `## Acceptance criteria review`
- [ ] `## Security and product completeness review`
- [ ] `## Verification evidence review`
- [ ] `## Incident and rewrite telemetry review`
- [ ] `## Final reviewer decision`

No report, no pass. Pending report, no verified state. Missing AC/FM trace, no verified state.

## Gate state machine

```text
draft
→ zero-trust-preflight-clean
→ implementation-started
→ implemented-claim
→ manifest-diff-reviewed
→ code-review-passed
→ verification-passed
→ product-rollup-eligible
```

The product readiness state is separate:

```text
product-blocked
→ product-recovery-in-progress
→ product-verification-required
→ product-verified
```

No individual packet can mark the product ready.

## Dirty baseline rule

Before any packet implementation starts, the implementation repo must have a classified baseline:

- If worktree is clean, record base SHA in `progress.md` and proceed.
- If worktree is dirty, every pre-existing changed/untracked file must be classified as either baseline-to-preserve, packet-owned, or unrelated/user-owned.
- Do not include unrelated/user-owned dirty files in a packet diff review. Either commit a named baseline, stash with proof, or record an explicit exclusion approved by the meta-orchestrator.
- A packet may not hide pre-existing dirty files as implementation evidence.

Current known risk: `/Users/anahum/git/leumitdb` contains dirty code/doc changes. The second-round meta-orchestrator must baseline/classify that state before running per-packet manifest diff gates.

## Mechanical gates

### Gate 0 — zero-trust packet preflight

```bash
python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight
python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root /Users/anahum/git/leumitdb
```

Expected on the active recovery wave: zero issues.

### Gate 1 — manifest diff conformance

```bash
python3 ApplicationShell/tools/validate-manifest-diff.py \
  --packet ApplicationShell/LeumitDB/implementation-packets/wave-04-product-recovery/<packet>/packet.md \
  --implementation-root /Users/anahum/git/leumitdb \
  --base <base-sha> \
  --head HEAD \
  --include-working-tree
```

Critical failures:

- changed file not listed in manifest;
- manifest omitted a required implementation file;
- missing review explanation for manifest drift.

### Gate 2 — code review

The reviewer must inspect:

- [ ] actual git diff/commit range;
- [ ] every FM row;
- [ ] every AC row;
- [ ] fake/mock/scaffold/hardcoded data scan;
- [ ] security/auth/session impact;
- [ ] product navigation/mounting impact;
- [ ] visual/UI acceptance when UI is touched;
- [ ] incidents and preventability.

### Gate 3 — product readiness

```bash
python3 ApplicationShell/tools/validate-product-readiness.py --implementation-root /Users/anahum/git/leumitdb
python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --strict-product-readiness --implementation-root /Users/anahum/git/leumitdb
```

Product readiness remains blocked while this fails.

## Active recovery packets now converted

| Packet | Zero-trust status | Review report | Manifest lock | Product role |
|---|---|---|---|---|
| `w04-001-authenticated-product-shell` | preflight-clean | `code-review.md` pending | `manifest.lock` present | login/session/shell/logout |
| `w04-002-activity-registry-and-api-integration` | preflight-clean | `code-review.md` pending | `manifest.lock` present | mounted activities/API adapters |
| `w04-003-product-visual-e2e-gate` | preflight-clean | `code-review.md` pending | `manifest.lock` present | visual/product journey rejection gate |

Historical wave-00 through wave-03 packets are slice evidence only. They do not pass strict all-packet zero-trust checks and must not be used as product readiness evidence.

## Acceptance criteria for this zero-trust conversion

- [x] AC-ZT-001 Spec system defines zero-trust packet gate.
- [x] AC-ZT-002 Validator rejects active packets missing pre-set AC, file manifest, code-review report, manifest lock, or required sections.
- [x] AC-ZT-003 Diff validator exists to compare implementation git diff against packet manifest.
- [x] AC-ZT-004 Active wave-04 packets have exact FM rows and pre-set AC rows.
- [x] AC-ZT-005 Active wave-04 packets have persisted `code-review.md` reports with pending final decision.
- [x] AC-ZT-006 Active wave-04 packets have `manifest.lock` files.
- [x] AC-ZT-007 Readiness report exposes zero-trust issue counts and strict-zero-trust exit behavior.
- [ ] AC-ZT-008 Implementation repo mirrors the updated zero-trust packets and validators or references them as authoritative.
- [ ] AC-ZT-009 Product implementation passes product readiness validator.
- [ ] AC-ZT-010 Every active packet review report is completed and approved after implementation evidence exists.

## Current verification snapshot

As of 2026-05-20 14:36 IDT:

```bash
python3 ApplicationShell/tools/validate-zero-trust-packets.py --phase preflight
# Zero-trust packet issues (active zero-trust/recovery packets, phase=preflight): 0

python3 ApplicationShell/tools/readiness-report.py --strict-zero-trust --implementation-root /Users/anahum/git/leumitdb
# exits 0 for active zero-trust packet structure
# reports product-readiness issues separately; product remains blocked
```

`--strict-all` intentionally reports historical packet failures. That is not hidden; it proves old packets are not zero-trust evidence.
