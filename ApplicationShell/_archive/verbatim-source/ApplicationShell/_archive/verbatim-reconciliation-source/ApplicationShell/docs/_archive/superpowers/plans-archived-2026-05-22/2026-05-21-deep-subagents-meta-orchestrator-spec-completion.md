# Deep Subagents Meta-Orchestrator Spec Completion Plan — 2026-05-21

Status: in progress
Mode: spec-only execution; no implementation code edits.
Root: `/Users/anahum/git/appshell`

## Mission

Carry the Settings/User Management spec correction to completion using a meta-orchestrator with independent contractor subagents. Completion means the specs are internally reconciled, validators pass, stale active LeumitDB ownership references are removed or explicitly quarantined, and evidence is persisted.

## Non-negotiable requirements

- [ ] User Management is first-class SemanticShell frontend and backend machinery.
- [ ] User Management is not a LeumitDB contribution, Management activity, ExplorerPane node, Settings tab, or product-local modal.
- [ ] Admin-only TopBar user/users icon opens User Management.
- [ ] User Management uses OverlayHost modal infra shared with Settings.
- [ ] Users tab uses shell shadcn/TanStack DataTable.
- [ ] Row actions use shell shadcn DropdownMenu/context actions.
- [ ] Future product access matrices are User Management tabs contributed through a shell registry.
- [ ] LeumitDB may provide host persistence/session adapters, but does not own base user-management UI/admin CRUD semantics.
- [ ] Complete UI component spec validator passes for all active frontend notes.
- [ ] Resource validator passes for shadcn resources.
- [ ] `git diff --check` passes.

## Contractor agents

### Contractor A — SemanticShell spec audit

Scope:

- [[ApplicationShell/SemanticShell/03-architecture/user-management-model]]
- [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/user-management-surface]]
- [[ApplicationShell/SemanticShell/05-frontend/components/top-bar]]
- [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]]
- [[ApplicationShell/SemanticShell/05-frontend/settings-modal]]
- [[ApplicationShell/SemanticShell/03-architecture/settings-contribution-model]]
- [[ApplicationShell/SemanticShell/05-frontend/shadcn-primitives]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/tabs]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table]]
- [[ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu]]

Acceptance:

- [ ] Finds no missing first-class shell ownership requirement.
- [ ] Finds no missing TopBar/OverlayHost/DataTable/DropdownMenu/tab contribution details.
- [ ] Reports any blocking gaps with file and line reference.

### Contractor B — LeumitDB contradiction audit

Scope:

- [[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration]]
- [[ApplicationShell/LeumitDB/05-frontend/management-screens]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/management-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/user-management-contribution]]
- [[ApplicationShell/LeumitDB/05-frontend/login-and-user-management]]
- [[ApplicationShell/LeumitDB/04-contracts/users]]
- [[ApplicationShell/LeumitDB/04-contracts/users/spec]]
- [[ApplicationShell/LeumitDB/04-contracts/users/requirements]]
- [[ApplicationShell/LeumitDB/06-backend/user-management/spec]]
- [[ApplicationShell/LeumitDB/06-backend/backend-root]]
- [[ApplicationShell/LeumitDB/06-backend/command-handlers/spec]]

Acceptance:

- [ ] Finds no active LeumitDB-owned base user-management UI authority.
- [ ] Finds no active Management Users node, `userManagement.list` binding, or `/management/users` route authority.
- [ ] Finds no contradiction between LeumitDB host adapter specs and SemanticShell ownership.

### Contractor C — gates and evidence audit

Scope:

- Validation commands.
- Grep checks for stale active contradictions.
- Persisted plan/evidence docs.

Acceptance:

- [ ] `git diff --check` passes.
- [ ] `python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell --max-errors 120` passes.
- [ ] `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/resources --max-errors 120` passes.
- [ ] Targeted stale-reference grep has no unquarantined active contradictions.

## Meta-orchestrator execution checklist

- [x] Persist this plan.
- [x] Launch Contractor A.
- [x] Launch Contractor B.
- [x] Launch Contractor C.
- [ ] Review contractor reports.
- [ ] Apply spec-only remediation for any blocker.
- [ ] Re-run final validators locally.
- [ ] Persist completion report in this file.
- [ ] Return concise final status with files and evidence.

## Dynamic recovery policy

If a contractor reports a blocker, the meta-orchestrator must fix the relevant spec directly in this repository, re-run validators, and update this file with the incident and resolution. If a contractor is incomplete or unavailable, the meta-orchestrator must replace the missing audit with local commands and record that substitution.


## Contractor reports and remediation — 2026-05-21

### Contractor A — SemanticShell audit

Verdict before remediation: blocked.

Blockers found:

- [x] Shell user-management contract was prose-only, not an executable contract pack.
- [x] Generated-file manifests were incomplete for the user-management packet.
- [x] Canonical OverlayHost kind list did not include `user-management`.
- [x] LeumitDB backend path statements conflicted with `/api/semantic-shell/users` ownership.
- [x] Focused resource-standard issues existed on new/touched docs.

Resolution:

- [x] Created executable contract pack under `ApplicationShell/SemanticShell/04-contracts/user-management-contract/` with `spec.md`, `requirements.md`, `schemas/`, `api/openapi.yaml`, `commands/`, `examples/`, `tests/`, and `codegen/targets.yaml`.
- [x] Added generated/handwritten adapter manifest to [[ApplicationShell/SemanticShell/04-contracts/user-management-contract]].
- [x] Updated canonical [[ApplicationShell/SemanticShell/05-frontend/components/overlay-host]] kind list and responsibilities with `user-management`.
- [x] Added methodology test files: `contract-tests.md`, `executable-checks.md`, `gap-closure-tests.md`, `traceability-tests.md`.

### Contractor B — LeumitDB contradiction audit

Verdict before remediation: blocked.

Blockers found:

- [x] LeumitDB frontend API facade still declared `/api/leumitdb/users` admin CRUD.
- [x] LeumitDB users OpenAPI still declared list/create/update/delete users.
- [x] LeumitDB command registry still declared `createUser`, `updateUser`, `deleteUser`.
- [x] LeumitDB command ID schema still allowed those command IDs.
- [x] LeumitDB command-contract YAML still described those commands as LeumitDB user management.

Resolution:

- [x] Removed product-owned admin CRUD paths from LeumitDB users OpenAPI and frontend facade; LeumitDB retains login/logout/me host adapter only.
- [x] Removed `createUser`, `updateUser`, and `deleteUser` from LeumitDB command registry, command-id schema, and command-contract rows.
- [x] Reframed LeumitDB users/backend docs as host adapter/persistence bridge for shell users.
- [x] Verified active LeumitDB contract grep returns only prohibitive references for `/api/leumitdb/users` and no active user CRUD command IDs.

### Contractor C and final verifier — gate/evidence audit

Blockers found:

- [x] Older QA/readiness docs had stale placement claims without inline supersession notes.
- [x] Additional readiness docs also lacked supersession notes.

Resolution:

- [x] Added explicit supersession notes to stale QA/repair/readiness artifacts that could otherwise be misread as current User Management placement guidance.

## Final verification — 2026-05-21

Commands executed by meta-orchestrator:

```bash
git diff --check
python3 ApplicationShell/tools/validate-ui-component-specs.py --root ApplicationShell --max-errors 120
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/resources --max-errors 120
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/SemanticShell/04-contracts --max-errors 200
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/SemanticShell/04-contracts --max-errors 200
python3 ApplicationShell/tools/validate-contract-methodology.py --root ApplicationShell/SemanticShell/04-contracts/user-management-contract --max-errors 120
python3 ApplicationShell/tools/validate-contract-packs.py --root ApplicationShell/LeumitDB/04-contracts --max-errors 200
python3 ApplicationShell/tools/validate-contract-artifacts.py --root ApplicationShell/LeumitDB/04-contracts --max-errors 200
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/user-management-contract.md --root ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec.md --root ApplicationShell/SemanticShell/03-architecture/user-management-model.md --root ApplicationShell/SemanticShell/05-frontend/user-management-surface.md --root ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md --root ApplicationShell/SemanticShell/05-frontend/components/top-bar.md --root ApplicationShell/LeumitDB/05-frontend/user-management-contribution.md --root ApplicationShell/LeumitDB/05-frontend/product-shell-configuration.md --root ApplicationShell/LeumitDB/06-backend/user-management/spec.md --max-errors 200
```

Observed results:

- [x] `git diff --check` passes.
- [x] UI component validator passes: 54 active frontend notes, 0 issues.
- [x] shadcn resource validator passes: 18 notes.
- [x] SemanticShell contract-pack validator passes.
- [x] SemanticShell contract-artifact validator passes, with one unrelated existing non-strict note in `client-integration/examples/semantic-graph-client.json`.
- [x] SemanticShell user-management contract methodology validator passes.
- [x] LeumitDB contract-pack validator passes.
- [x] LeumitDB contract-artifact validator passes.
- [x] Focused resource-standard validator passes for user-management/topbar/overlay/product-shell/backend specs.
- [x] Active LeumitDB contract grep shows no `createUser`, `updateUser`, `deleteUser`, `listUsers`, or active `/api/leumitdb/users` admin CRUD authority.

## Final status

Status: complete for spec-only meta-orchestrator execution.

No implementation code was edited. The remaining working tree changes are specification, contract-pack, resource, plan, QA, and packet-anchor documentation changes.
