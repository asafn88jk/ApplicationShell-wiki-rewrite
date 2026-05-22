# Wave 2A Command Inventory Migration Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development. Steps use checkbox syntax for tracking.

**Goal:** Migrate LeumitDB from legacy command ids to canonical `commands.ibmi.*` inventory, with explicit alias policy if temporary compatibility is required.

**Architecture:** Canonical command inventory is generated from [[ApplicationShell/modules/ibmi-calcite-workbench/resources/command-inventory.md]]. Legacy ids are either removed or mapped through a short-lived alias manifest that is not accepted as canonical.

## Tasks

- [x] No alias manifest added; runtime migration used canonical ids directly and keeps legacy ApplicationShell registry as evidence-only drift.
- [x] Update backend `CommandContractRegistry` to expose canonical generated command ids plus local-only command ids separately.
- [x] Update frontend command references to canonical ids where a true canonical semantic equivalent exists.
- [x] Update command result handling to include `operationStarted`, `operationId`, `jobId`, `snapshotId`, `changedResources`, and typed targets.
- [x] Add `semanticValidation` / SHACL/Jena declaration metadata for every `apply`, `operation`, and `job` inventory row.
- [x] Switch CI from `contracts:commands --audit --check` to `contracts:commands:strict` after migration.

## Verification

```bash
cd implementations/leumitdb
pnpm run contracts:commands:strict
pnpm run contracts:check
pnpm run check:semantic-shell
```

## Execution note — 2026-05-22

- [x] Local command registry is now generated at `implementations/leumitdb/contracts/commands/source/command-registry.yaml`; strict drift is zero against the canonical inventory.
- [x] External legacy ApplicationShell registry remains evidence-only in `implementations/leumitdb/docs/reports/contracts/commands-evidence.md`; it no longer blocks local CI.
- [x] Frontend tests/typecheck verified after canonical command id migration.
- [x] Backend compile verified with `-Denforcer.skip=true`; the normal Maven gate still blocks on the intentional H2/JPA/Flyway removal work assigned to Wave 2B.
- [ ] `pnpm run check:semantic-shell` still fails only on Wave 2B relational persistence / mutating REST findings; the Wave 2A command inventory semantic-validation gaps are cleared.
