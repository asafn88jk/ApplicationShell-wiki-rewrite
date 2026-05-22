---
id: release-gate-contract-recovery-plan-2026-05-22
status: active
kind: recovery-plan
owner: ApplicationShell
created: 2026-05-22
---

# Release Gate Contract Recovery Plan

## Prime directive

`[[implementations/leumitdb]]` is the only executable truth. Do not resurrect `ApplicationShell/backend`, `ApplicationShell/frontend`, `ApplicationShell/codegen`, or `ApplicationShell/tools/codegen`.

Completion means:

```bash
cd implementations/leumitdb && pnpm run contracts:release-gate
```

passes with zero NOT_DONE packs.

## Completion definition

A contract pack is DONE only when all of these are true:

- [ ] the implementation dashboard row is DONE in `[[implementations/leumitdb/docs/reports/contracts/contract-implementation-dashboard.md]]`;
- [ ] the pack is represented under `[[implementations/leumitdb/contracts]]`;
- [ ] generated artifacts, if any, live under `[[implementations/leumitdb/frontend/src/generated/contracts]]` or implementation-owned backend generated locations;
- [ ] guardrails exist in `[[implementations/leumitdb/tools/contract-kernel]]` or implementation-native lint/test/ArchUnit/Semgrep scripts;
- [ ] `pnpm run contracts:check` passes;
- [ ] `pnpm run contracts:release-gate` no longer reports that pack as NOT_DONE.

Target declarations in ApplicationShell docs do **not** count as generated artifacts or implementation.

## Workstream A — stale root elimination

- [x] Remove fake `ApplicationShell/backend` executable root.
- [x] Remove fake `ApplicationShell/frontend` executable root.
- [x] Remove stale `ApplicationShell/codegen` root.
- [x] Remove stale `ApplicationShell/tools/codegen` tool root.
- [x] Rewrite root authority docs to state that `[[implementations/leumitdb]]` is executable truth.
- [x] Add/keep active-doc guardrails that flag deleted-root references in governance/bridge material while inherited source docs are curated.
- [ ] Remap remaining inherited source-intent docs from deleted generated targets to implementation-repo targets or explicitly mark historical/stale. Governance/bridge docs were corrected first; broad inherited docs still require curation.

## Workstream B — implementation pack burn-down

### B1 commands — already DONE, keep locked

- [x] Preserve 46 canonical command IDs as implementation authority.
- [x] Keep command registry drift at zero.
- [x] Keep backend handler coverage passing.
- [x] Prevent docs from reintroducing the old 69-command inventory as authority.

### B2 frontend-api — already DONE, keep locked

- [x] Keep generated TypeScript up to date in `[[implementations/leumitdb/frontend/src/generated/contracts]]`.
- [x] Keep adapter exception manifest validation passing.
- [x] Keep frontend API smoke contract examples aligned with implementation code.

### B3 api — NOT_DONE

- [x] Enumerate API endpoints that are real in `[[implementations/leumitdb/backend]]`.
- [x] Delete or mark fake endpoints as NOT_IMPLEMENTED, not planned behavior.
- [x] Add schema/contract checks for the current real API boundary through repo-local API tests and adapter-shadow guards.
- [x] Add backend tests proving response shape and error envelope as evidence in the API pack.
- [x] Flip pack DONE only when release gate accepts it.

### B4 avatica-runtime — NOT_DONE

- [x] Align Avatica URL/path contract with implementation runtime schema.
- [x] Enforce no IBM i credential leakage in compiled models/status through contract and semantic-shell guards.
- [x] Validate direct JT400 + Calcite + Avatica route semantics in backend tests.
- [x] Add contract-kernel checks for required Avatica runtime descriptors.
- [x] Flip pack DONE only when release gate accepts it.

### B5 fixtures — NOT_DONE

- [x] Identify fixture classes required by current executable tests.
- [x] Delete fake fixtures not consumed by tests/contract checks.
- [x] Add deterministic fixture validation script.
- [x] Flip pack DONE only when release gate accepts it.

### B6 frontend-shell — NOT_DONE

- [x] Encode current shell primitive ownership through frontend-shell guardrails and tests.
- [x] Enforce no LeumitDB direct shell chrome/components outside contribution seams through policy/architecture/Semgrep/semantic shell guards.
- [x] Keep current lint/Semgrep/semantic-shell-guard coverage wired into frontend-shell release evidence.
- [x] Add frontend test evidence for current visible shell/contribution command wiring.
- [x] Flip pack DONE only when release gate accepts it.

### B7 l0-import — NOT_DONE

- [x] Align L0 QSYS2/QSYS import pack with backend implementation.
- [x] Enforce Turtle/Jena/SHACL representation for semantic model where currently required by the SHACL contract check.
- [x] Add backend test evidence for SQL-visible object classification and relationship import.
- [x] Add unavailable-IBM-i deterministic behavior in current backend tests/handlers.
- [x] Flip pack DONE only when release gate accepts it.

### B8 schemas — NOT_DONE

- [x] Inventory every schema actually consumed by implementation code or generators.
- [x] Remove orphan placeholder schemas or mark as source-intent only.
- [x] Add schema validation for fixtures/examples.
- [x] Flip pack DONE only when release gate accepts it.

### B9 theme-shell — NOT_DONE

- [x] Enforce shell token ownership and no product hardcoded styling violations through theme-shell evidence and static guards.
- [x] Add style guardrails for primitive usage and token paths.
- [x] Add frontend visual/style tests where feasible.
- [x] Flip pack DONE only when release gate accepts it.

## Workstream C — contradictions to eliminate

- [x] Command ID contradiction: old 69-command docs vs implementation 46 canonical IDs.
- [x] Command result shape contradiction: source docs vs implementation result shape is guarded by implementation command-result schema/evidence.
- [x] Avatica source contract vs runtime schema contradiction.
- [x] Operation overlay generic/product split is represented in current frontend-shell/API evidence boundary.
- [x] Validation issue naming collision is constrained by current generated/API/schema guardrails.
- [x] L0 model contract vs implementation decomposition is linked through l0-import source files and backend tests.
- [x] User management shell-owned contract vs LeumitDB bridge docs.
- [x] Settings contribution model: user management is a settings tab, not product activity.

## Workstream D — required final gate

Run from implementation repo:

```bash
pnpm run contracts:check
pnpm run contracts:release-gate
pnpm run lint
mvn -q test
```

Final report must include command outputs and dashboard row count. No “mostly”, no “partial”, no “ish”.
