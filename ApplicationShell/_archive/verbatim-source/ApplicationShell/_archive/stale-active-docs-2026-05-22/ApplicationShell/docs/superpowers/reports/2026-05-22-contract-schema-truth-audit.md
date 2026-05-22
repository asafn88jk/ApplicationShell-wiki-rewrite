---
title: Contract and Schema Truth Audit
id: 2026-05-22-contract-schema-truth-audit
status: current-audit
kind: report
owner: ApplicationShell
created: 2026-05-22
---

# Contract and Schema Truth Audit

## Executive truth

This repository does **not** currently have one coherent implemented contract system.

There are four layers that are being mixed together:

1. **Source/spec contract packs** under [[ApplicationShell/SemanticShell/04-contracts]] and [[ApplicationShell/LeumitDB/04-contracts]].
2. **Model-contract dialect artifacts** under `contracts/packages/ibmi-calcite-virtual-db`.
3. **Implementation-enforced contract packs** under [[implementations/leumitdb/contracts]].
4. **Stale generated-target/codegen claims** that still point to removed roots: `ApplicationShell/backend`, `ApplicationShell/frontend`, and `ApplicationShell/codegen`.

The only implementation contract truth that currently proves anything executable is the LeumitDB implementation repo dashboard and guardrails:

- [[implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md]]
- [[implementations/leumitdb/contracts]]
- [[implementations/leumitdb/tools/contract-kernel]]
- [[implementations/leumitdb/tools/semantic-shell-guard]]

Current implementation status is blunt:

- DONE repo-local packs: **2**
- NOT_DONE repo-local packs: **7**
- Contract release gate: **fails with 59 NOT_DONE items**

## Current working tree context

At audit time, the user had intentionally removed obsolete active roots:

- `ApplicationShell/backend`
- `ApplicationShell/frontend`
- `ApplicationShell/codegen`
- some `ApplicationShell/ai-docs/product-readiness` screenshot artifacts

That removal is directionally correct for killing the fake active implementation island. It exposes a large number of stale references in docs, manifests, and tools.

## Verification performed

Main thread and subagents inspected:

- [[ApplicationShell/SemanticShell/04-contracts]]
- [[ApplicationShell/LeumitDB/04-contracts]]
- [[implementations/leumitdb/contracts]]
- `contracts/packages/ibmi-calcite-virtual-db`
- repository-wide mentions of contracts, schemas, generated targets, codegen, and removed implementation roots

Commands run:

```bash
python tools/docs-guardrails/check-active-docs.py
cd implementations/leumitdb && node tools/contract-kernel/release-gate.mjs
```

Earlier in the same cleanup flow, implementation checks passed:

```bash
cd implementations/leumitdb
pnpm run contracts:check
pnpm run lint
```

Important distinction: `contracts:check` passing does **not** mean all contracts are implemented. It means the current non-release contract checks pass. `contracts:release-gate` is the honest completion gate and it fails.

## Layer 1: SemanticShell contract/spec packs

Path: [[ApplicationShell/SemanticShell/04-contracts]]

Present packs include:

- `client-integration`
- `code-editor-surface-contract`
- `command-validation-contract`
- `editor-provider-contract`
- `editor-surface-contract`
- `event-bus-contract`
- `graph-runtime`
- `graph-surface-contract`
- `handoff-proposal-contract`
- `node-selection-contract`
- `operation-overlay-contract`
- `saved-state-contract`
- `state-management-contract`
- `theme-contract`
- `ui-binding-contract`
- `user-management-contract`
- `workbench-contribution-contract`
- `contract-kernel`

Standalone/partial notes:

- [[ApplicationShell/SemanticShell/04-contracts/graph-command-contract.md]]
- [[ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract.md]]

Truth:

- These are **source/spec contract packs**, not implementation evidence.
- Many contain schemas, examples, requirements, tests, and codegen target declarations.
- Many still reference removed generated roots under `ApplicationShell/frontend` and `ApplicationShell/backend`.
- `contract-kernel` is especially conflicted: it contains useful methodology, but still states/assumes an older non-Obsidian contract source model and obsolete paths.

Major SemanticShell misalignments:

1. **Generated targets are stale.** They point at removed `ApplicationShell/frontend` / `ApplicationShell/backend` roots.
2. **`ApplicationShell/codegen` references are stale.** That root was removed.
3. **Graph contract split is unresolved.** `graph-runtime`, `graph-surface-contract`, `graph-command-contract`, and `graph-renderer-adapter-contract` overlap and need one owner map.
4. **User management ownership is conceptually corrected but path examples are stale.** SemanticShell owns base user management, but some adapter examples still target LeumitDB-ish removed backend paths.
5. **Several packs lack `open-gaps.md`**, including `client-integration`, `graph-runtime`, and `user-management-contract`.

Status: **source material / draft contract packs, not implemented truth**.

## Layer 2: LeumitDB contract/spec packs

Path: [[ApplicationShell/LeumitDB/04-contracts]]

There are 21 pack directories:

- `avatica-url-contract`
- `avatica-user-connection`
- `command-contracts`
- `commands`
- `frontend-api`
- `function-packs`
- `handoffs`
- `ibmi-calcite-virtual-db`
- `ibmi-calcite-workbench`
- `ibmi-connection-profiles`
- `l0-relationships`
- `node-classes`
- `object-permissions`
- `operation-overlays`
- `provider-input-output`
- `saved-states`
- `state-and-events`
- `surface-bindings`
- `ui-bindings`
- `users`
- `validation-issues`

Truth:

- These are **mixed-generation source specs**, not implementation truth.
- Many old packs are structurally rich but point to removed generated roots.
- The newer/copied `ibmi-calcite-virtual-db` and `ibmi-calcite-workbench` specs do not satisfy the older ApplicationShell contract-pack methodology validator.

Validator findings from subagent:

```bash
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --max-errors 80
```

Fails because:

- [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/spec.md]] needs `contractKind`.
- [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec.md]] needs `contractKind`.
- [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/spec.md]] contains forbidden wording `authority` for that validator.

```bash
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/LeumitDB/04-contracts --max-errors 80
```

Fails because:

- `ibmi-calcite-virtual-db/spec.md` must mention/link `requirements.md`.
- `ibmi-calcite-virtual-db` is missing a `tests/` dir with at least one `TEST-` line.
- `ibmi-calcite-workbench/spec.md` must mention/link `requirements.md`.
- `ibmi-calcite-workbench` is missing a `tests/` dir with at least one `TEST-` line.

```bash
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB/04-contracts --max-errors 80
```

Passes for artifact shape only.

Major LeumitDB misalignments:

1. **“No current open gaps” is false as implementation truth.** Many `open-gaps.md` files say no gaps while the implementation dashboard lists 7 NOT_DONE packs and 59 release-gate blockers.
2. **`ApplicationShell/backend` and `ApplicationShell/frontend` references are stale.** They dominate generated-target claims but the roots are removed.
3. **User management remains split-brained.** Some files correctly mark LeumitDB user docs as bridge/legacy relative to SemanticShell user management; others still imply LeumitDB owns base user/admin CRUD.
4. **Package/module ownership is muddy.** `ibmi-calcite-virtual-db` owns old package/backend module paths and `contracts/packages/**`; it is now physically under LeumitDB contracts but is not a DONE implementation pack.
5. **Old codegen checks are broken.** `pnpm --dir ApplicationShell/frontend codegen:check` and `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json` are stale/broken after root removal.

Status: **legacy/source contract material; needs reconciliation pack-by-pack against implementation contracts**.

## Layer 3: Implementation contract packs

Path: [[implementations/leumitdb/contracts]]

Current dashboard:

| Pack | Status | Truth |
|---|---:|---|
| `contracts.leumitdb.api` | NOT_DONE | Placeholder bucket only. |
| `contracts.leumitdb.avatica-runtime` | NOT_DONE | Wave-1 skeleton; not full runtime enforcement. |
| `contracts.leumitdb.commands` | DONE | Real command contract artifacts; still has 19 frontend reachability exceptions. |
| `contracts.leumitdb.fixtures` | NOT_DONE | Placeholder bucket only. |
| `contracts.leumitdb.frontend-api` | DONE | Generated frontend TS aggregate exists and stale-check passes. Source is handwritten TS, not full OpenAPI/codegen completion. |
| `contracts.leumitdb.frontend-shell` | NOT_DONE | Audit skeleton / markdown guardrails. |
| `contracts.leumitdb.l0-import` | NOT_DONE | Draft schemas/examples; not release-ready. |
| `contracts.leumitdb.schemas` | NOT_DONE | Placeholder bucket despite name. |
| `contracts.leumitdb.theme-shell` | NOT_DONE | Markdown decisions only. |

Actual enforced strengths:

- Command inventory drift check.
- Generated command inventory/check artifacts.
- Generated frontend API aggregate stale check.
- JSON-schema example validation for schema-backed implementation packs.
- Frontend API adapter DTO shadow detection.
- Command handler/reachability coverage with explicit exceptions.
- SHACL validator currently checks one Turtle file.

Weak or misleading areas:

- `contracts:check` is not pure check: it runs `contracts:inventory`, which writes the dashboard.
- `guardrail-audit.mjs` checks that guardrail-like text exists; it does not prove all described policies are enforced.
- `frontend-shell` and `theme-shell` are not executable schema-backed contracts.
- `l0-import` has real draft schemas but is not DONE.
- Release gate is the honest completion check and it fails.

Status: **implementation truth lives here; overall not release-ready**.

## Layer 4: Root `contracts/packages/ibmi-calcite-virtual-db`

Path: `contracts/packages/ibmi-calcite-virtual-db`

Truth:

- This is a model-contract dialect source package, not a standard JSON Schema implementation pack.
- `sourceSpecs` paths currently resolve after the recent path cleanup.
- It overlaps with both ApplicationShell source specs and implementation contracts.

Main overlaps/misalignments:

1. It defines model-level concepts that are decomposed differently in `implementations/leumitdb/contracts/l0-import`.
2. It has a `validation-issue.model.jsonc` whose semantics differ from SemanticShell and LeumitDB JSON-schema validation issue schemas.
3. It needs an explicit relation to implementation schemas: generated-from, projected-from, supersedes, or hand-authored mirror.

Status: **source/model-contract layer; not implementation evidence**.

## Specific schema contradictions

### 1. Command IDs: 69 vs 46

- [[ApplicationShell/LeumitDB/04-contracts/commands/schemas/command-id.schema.json]] has **69** enum values.
- `implementations/leumitdb/contracts/commands/schemas/command-id.schema.json` has **46** enum values.
- [[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md]] and implementation registry agree on **46** `commands.ibmi.*` IDs.

Truth: the old `commands` schema is stale or broader than current canonical implementation. The current implementation canonical command set is 46 IDs.

### 2. Command result shape mismatch

SemanticShell / ApplicationShell source shape:

```text
status, message, issues, changed, focus, panel, toast, operationOverlay
required: status
```

Implementation shape:

```text
commandId, status, issues, changedResources, focus, panel, toast, dialog, jobId, operationId, snapshotId
required: commandId, status
```

Truth: implementation evolved a richer execution result. Source specs need to be updated or explicitly declare envelope-vs-execution-result layering.

### 3. Avatica runtime contract mismatch

ApplicationShell source Avatica URL contract exposes/assumes fields like:

- `serverUrl`
- `credentialTransport`
- `avaticaUser`
- `avaticaPassword`

Implementation Avatica runtime schema uses:

- `virtualDatabaseId`
- `connectionProfileName`
- `serialization`
- `authentication`
- `clientProperties`

Truth: implementation is more secure/current. The old source Avatica URL contract is stale unless explicitly marked legacy/superseded.

### 4. Operation overlay duplication

SemanticShell owns generic overlay/dialog semantics:

- [[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md]]

LeumitDB owns product operation instances/redaction rules:

- [[ApplicationShell/LeumitDB/04-contracts/operation-overlays.md]]

Truth: the split is plausible, but must be declared as extension/profile, not two independent sources.

### 5. Validation issue naming collision

There are at least three different “validation issue” concepts:

- SemanticShell command validation issue.
- LeumitDB product validation issue.
- model-contract persistent validation issue.

Truth: names collide while semantics differ. Rename or namespace these concepts before generating/adopting schemas.

### 6. L0 import split-brain

Source/model layer has:

- `contracts/packages/ibmi-calcite-virtual-db/models/l0-import-result.model.jsonc`

Implementation layer decomposes into:

- `import-scope`
- `l0-relation`
- `l0-column`
- `l0-access-path`
- `l0-constraint`
- `l0-diagnostic`
- `l0-import-result`

Truth: decomposition is likely right, but provenance is not explicit.

## Stale repository-wide references

High-volume stale references remain after deleting fake active roots:

| Pattern | Files | Hits | Truth |
|---|---:|---:|---|
| `ApplicationShell/backend` | 169 | 3170 | Removed implementation root. Stale unless historical. |
| `ApplicationShell/frontend` | 333 | 8587 | Removed implementation root. Stale unless historical. |
| `ApplicationShell/codegen` | 231 | 659 | Removed codegen root. Stale. |
| `ApplicationShell/tools/codegen` | 205 | 609 | Exists, but no longer current implementation authority. |
| generated paths under removed roots | 173 | 6293 | Stale target declarations, not evidence. |
| `/Users/anahum/git/leumitdb` | 39 | 372 | Old absolute external repo path; current in-vault implementation is [[implementations/leumitdb]]. |

Examples of active/stale docs:

- [[ApplicationShell/implementation-detail-map.md]] still maps code to removed roots.
- [[ApplicationShell/LeumitDB/06-backend/backend-root.md]] still declares `ApplicationShell/backend` as concrete backend root.
- Many generated-file tables cite `ApplicationShell/codegen/README`, `ApplicationShell/tools/codegen/README`, and `pnpm --dir ApplicationShell/frontend codegen:check`.

## Codegen truth

`ApplicationShell/tools/codegen` exists but is currently stale/broken after `ApplicationShell/codegen`, `ApplicationShell/frontend`, and `ApplicationShell/backend` removal.

Observed truth from subagent:

```bash
node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json
```

fails because it cannot find `ApplicationShell/codegen/README.md`.

Real implementation codegen/checking is now in [[implementations/leumitdb]]:

```bash
pnpm run contracts:check-generated
pnpm run contracts:check
```

Actual generated implementation artifacts currently proven:

- `implementations/leumitdb/frontend/src/generated/contracts/leumitdb/index.ts`
- `implementations/leumitdb/contracts/commands/source/command-inventory.generated.json`

Backend generated Java roots exist only as placeholders/README in the implementation repo; they are not adopted Java DTO truth.

## Guardrail truth

### Guardrails that are current

From [[implementations/leumitdb]]:

- `pnpm run contracts:check`
- `pnpm run contracts:check-generated`
- `pnpm run contracts:guardrails`
- `pnpm run test:contract-guards`
- `pnpm run lint`
- `pnpm run contracts:release-gate`
- `node tools/contract-kernel/validate-command-inventory.mjs --strict --check`
- `node tools/contract-kernel/validate-command-handler-coverage.mjs`
- `node tools/contract-kernel/validate-frontend-api-adapter-exceptions.mjs`
- `node tools/contract-kernel/validate-shacl.mjs`
- `node tools/semantic-shell-guard/run.mjs`
- `uvx semgrep --config .semgrep.yml`

### Guardrails that are stale or broken

- `pnpm --dir ApplicationShell/frontend codegen:check`
- `pnpm --dir ApplicationShell/frontend codegen:contracts`
- `pnpm --dir ApplicationShell/frontend test`
- `mvn -f ApplicationShell/backend/pom.xml test`
- `node ApplicationShell/tools/codegen/generate-contracts.mjs --check --json`

These should not appear as active verification commands after root removal.

## Required cleanup protocol

Use these definitions going forward:

| Phrase | Required meaning |
|---|---|
| “schema exists” | A source schema file exists. No implementation claim. |
| “schema enforced” | A current implementation guardrail validates it. |
| “generated target declared” | Desired target path exists in a manifest. No file-existence claim. |
| “generated artifact current” | A current implementation stale-check passes for the generated file. |
| “contract implemented” | Implementation pack is DONE and release-gate item is cleared. |
| “contract release-ready” | `pnpm run contracts:release-gate` passes. |

## Priority remediation list

1. Replace active references to removed roots:
   - `ApplicationShell/backend`
   - `ApplicationShell/frontend`
   - `ApplicationShell/codegen`

2. Demote or delete `ApplicationShell/tools/codegen` unless it is migrated to target [[implementations/leumitdb]].

3. Update [[ApplicationShell/implementation-detail-map.md]]; it is currently false.

4. Update [[ApplicationShell/LeumitDB/06-backend/backend-root.md]]; it currently declares a removed root as concrete backend.

5. Add a standard banner to generated-target sections:

   > Target declaration only. Current implementation status is governed by [[implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md]].

6. Resolve schema contradictions:
   - command IDs 69 vs 46
   - command result envelope vs execution result
   - Avatica URL/source contract vs implementation runtime schema
   - validation issue naming collision
   - L0 import source model vs implementation decomposition

7. Add explicit provenance to implementation schemas:
   - `sourceSpec`
   - `derivedFrom`
   - `supersedes`
   - `handAuthoredReason`

8. Make `contracts:check` a pure check or rename the writing behavior. Currently `contracts:check` runs `contracts:inventory`, which writes the dashboard.

9. Treat `ApplicationShell/LeumitDB/04-contracts` and `ApplicationShell/SemanticShell/04-contracts` as source/spec layers until implementation repo manifests explicitly bind to them.

## Final verdict

No, the current contracts/schemas state is not clean and not fully implemented.

The honest status is:

- Source/spec contracts: extensive but inconsistent.
- Model contracts: useful but not clearly projected into implementation schemas.
- Implementation contracts: two DONE packs, seven NOT_DONE packs.
- Generated/codegen story: mostly stale outside implementation repo.
- Release readiness: failing.

Do not call this implemented until [[implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md]] has no NOT_DONE packs and `pnpm run contracts:release-gate` passes.
