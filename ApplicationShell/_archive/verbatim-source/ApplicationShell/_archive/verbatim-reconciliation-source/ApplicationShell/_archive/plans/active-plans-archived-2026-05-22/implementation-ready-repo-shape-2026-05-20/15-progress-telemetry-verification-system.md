---
id: appshell-progress-telemetry-verification-system-2026-05-20
status: ready
kind: orchestration-verification-system
owner: ApplicationShell
readiness: implementation-ready
implementationDeps:
  - ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/14-meta-orchestrator-execution-charter.md
  - ApplicationShell/LeumitDB/implementation-packets/packet-index.md
testingDeps:
  - ApplicationShell/tools/readiness-report.py
---

# Progress, Telemetry, and Verification System

Use this system for every packet execution run launched from `/Users/anahum/git/leumitdb`.

## Required packet files

Every packet directory must contain:

```text
packet.md
verification.md
handoff.md
progress.md
telemetry.md
```

The packet is incomplete if either `progress.md` or `telemetry.md` is missing, even when source code and tests pass.

## Packet status lifecycle

Allowed lifecycle states:

```text
ready -> claimed -> in_progress -> implemented -> verified
ready -> claimed -> in_progress -> verification_failed -> remediating -> verified
ready -> blocked-with-proof
ready -> rejected-with-root-cause
ready -> superseded
```

Status meanings:

- `ready`: packet is cold-executable and unclaimed.
- `claimed`: an agent owns the packet and has recorded claimed files.
- `in_progress`: implementation or verification work has started.
- `implemented`: source/docs changed but verification is not complete.
- `verification_failed`: at least one required check failed.
- `remediating`: a failure is being corrected.
- `verified`: all required checks passed and handoff/progress/telemetry are complete.
- `blocked-with-proof`: only an impossible external dependency remains, with proof and alternate packets completed.
- `rejected-with-root-cause`: implementation was rejected and telemetry explains why.
- `superseded`: a newer packet replaces this packet.

## Progress log requirements

Update `progress.md` at these moments:

- packet claim;
- first source edit;
- dependency edit;
- first verification command;
- each failed command;
- each remediation start/end;
- implementation completion;
- verification completion;
- commit/merge events.

Each progress entry must record timestamp, agent, files claimed or touched, command/result, current status, and next action.

## Handoff verification requirements

`handoff.md` must include a verification table with one row per required command or guard:

| Check | Command | Expected | Actual | Status |
|---|---|---|---|---|

A packet cannot move to `verified` until:

- every required check has a row;
- all passing commands show exit code or equivalent result;
- failures have linked telemetry incidents;
- changed files match the manifest or manifest drift is explicitly approved;
- the handoff states whether scaffold/mock/contract-only work was rejected.

## Telemetry incident requirements

Log every failed, rejected, incomplete, corrected, or rewritten implementation incident in `telemetry.md`.

Incident types:

```text
failed-test
failed-build
failed-typecheck
failed-lint
rejected-code
incomplete-implementation
manifest-drift
dependency-drift
state-management-gap
mock-or-scaffold-detected
acceptance-miss
review-remediation
agent-conflict
unclear-requirement
external-blocker
```

Root-cause classes:

```text
incomplete-planning
ambiguous-packet
missing-technical-background
missing-file-manifest
missing-dependency-analysis
implementation-error
agent-overreach
agent-underimplementation
pre-existing-code-complexity
environment-tooling-issue
justified-discovery
scope-change
external-constraint
```

Preventability values:

```text
yes
no
partially
```

Each incident must answer:

- What failed or was rejected?
- Which file/command detected it?
- Was the root cause planning, execution, environment, or justified discovery?
- Could better packet content have prevented it?
- What correction was applied?
- Which verification proved the correction?
- Does the spec/packet system need an upgrade?

## Wave-level records

Every wave directory must contain:

```text
wave-progress.md
wave-telemetry.md
```

`wave-progress.md` aggregates packet state, owner, claimed files, verification status, and blockers.

`wave-telemetry.md` aggregates incident counts, repeated root causes, and required packet/spec-system upgrades.

## Root dashboard

The packet root must contain:

```text
readiness-dashboard.md
```

The dashboard is the meta-orchestrator's single visible rollup. It must show packet status, wave status, verification rollup, telemetry rollup, non-verified terminal states, and next required action.

## Automation expectations

The meta-orchestrator should enforce these checks even before a dedicated validator exists:

- every packet has all five required files;
- every wave has both wave files;
- every `verified` packet has handoff verification rows;
- every failure has a telemetry incident;
- no owned implementation manifest uses `**` wildcard paths;
- no Playwright report or test-results directory remains staged;
- packet tree mirrors from spec vault to implementation repo before execution launch.
