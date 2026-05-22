---
title: ApplicationShell vs docs merge audit
date: 2026-05-22
tags:
  - documentation
  - merge-audit
  - applicationshell
  - specs
status: complete
---

# ApplicationShell vs docs merge audit

Audit time: 2026-05-22 13:28 IDT.

## Executive decision

Do **not** mechanically merge `ApplicationShell/` into `ApplicationShell/docs/` yet.

Use this authority order during merge preparation:

1. `[[ApplicationShell/spec-system.md]]` and `[[ApplicationShell/spec-system.md]]` are the canonical platform/module/package/adapters/tests specification spine.
2. `[[implementations/leumitdb/contracts]]` is the executable/enforced contract source for the LeumitDB implementation.
3. `[[ApplicationShell/SemanticShell/README.md]]` and `[[ApplicationShell/SemanticShell/04-contracts]]` are shell-generic contract/design sources where no newer canonical `ApplicationShell/**` or implementation contract exists.
4. `[[ApplicationShell/LeumitDB/README.md]]` and `[[ApplicationShell/LeumitDB/04-contracts]]` are product-domain design sources, but duplicated/older packs must be explicitly classified before migration.
5. `ApplicationShell/plans`, `ApplicationShell/docs/superpowers/plans`, `ApplicationShell/docs/superpowers/reports`, `ApplicationShell/docs/qa`, `materials`, `ai-docs`, `_archive`, build output, and vendor output are evidence/history/research. They are **not** canonical specs unless promoted through a deliberate source-map entry.

## Current repository state

Working tree at audit time was not clean:

```text
 M ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md
 M ApplicationShell/docs/superpowers/plans/2026-05-22-contract-remediation-implementation-plan.md
 m implementations/leumitdb
?? ApplicationShell/docs/superpowers/plans/2026-05-22-contract-kernel-derived-completion-plan.md
?? ApplicationShell/docs/superpowers/reports/2026-05-22-contract-remediation-plan-sync-report.md
```

Merge preparation should not move documentation paths until these edits are either committed or explicitly parked.

## Inventory summary

### `ApplicationShell/`

Active Markdown inventory excluding generated deps/build output:

- `ApplicationShell/LeumitDB`: 327 Markdown files.
- `ApplicationShell/SemanticShell`: 241 Markdown files.
- `ApplicationShell/_archive`: 57 Markdown files.
- `ApplicationShell/plans`: 70 Markdown files.

Important active roots:

- `[[ApplicationShell/spec-system.md]]`
- `[[ApplicationShell/SemanticShell/README.md]]`
- `[[ApplicationShell/LeumitDB/README.md]]`
- `[[ApplicationShell/SemanticShell/04-contracts]]`
- `[[ApplicationShell/LeumitDB/04-contracts]]`

Generated/vendor/build folders must be excluded from documentation migration:

- `ApplicationShell/frontend/node_modules`
- `ApplicationShell/frontend/dist`
- `ApplicationShell/backend/target`
- `ApplicationShell/tools/__pycache__`

### `ApplicationShell/docs/`

`ApplicationShell/docs/` is already a coherent spec spine:

- Platform specs: `[[ApplicationShell/SemanticShell/03-architecture/app-shell-platform.md]]`, `[[ApplicationShell/SemanticShell/06-backend/command-runtime.md]]`, `[[ApplicationShell/SemanticShell/04-contracts/contract-kernel.md]]`, `[[ApplicationShell/SemanticShell/05-frontend/frontend-shell.md]]`, `[[ApplicationShell/SemanticShell/05-frontend/editor-platform.md]]`, `[[ApplicationShell/SemanticShell/08-quality/docs-and-telemetry.md]]`.
- Module specs: `[[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench.md]]`, `[[ApplicationShell/modules/automation-workbench.md]]`, `[[ApplicationShell/modules/ai-artifact-intake.md]]`, `[[ApplicationShell/modules/evidence-workbench.md]]`.
- Package specs: `[[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db.md]]` and bundle resources.
- Adapter specs: `[[ApplicationShell/adapters/vscode-relay-provider.md]]`.
- Test specs: `[[ApplicationShell/SemanticShell/08-quality/e2e-and-automation-workbench.md]]`.

Outlier:

- `[[ApplicationShell/modules/evidence-workbench.md]]` is a flat spec with no bundle directory, unlike the prevailing `index + spec/requirements/tests/open-questions/resources` pattern.

## Merge blockers

- [ ] Working tree contains uncommitted documentation and nested implementation changes.
- [ ] `[[ApplicationShell/modules/evidence-workbench.md]]` must be either converted into a bundle or explicitly marked as a flat spec exception.
- [ ] `[[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration.md]]` contains stale generic command/API placeholders that conflict with canonical command IDs in `[[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md]]` and implementation contracts.
- [ ] LeumitDB user-management bridge docs are easy to misread as product-owned implementation guidance; they need deprecation/pointer banners to shell-owned docs.
- [ ] `[[ApplicationShell/SemanticShell/03-architecture/settings-contribution-model.md]]` contains wording that can be read as routing user/admin CRUD to an activity; current decision is shell-owned TopBar/OverlayHost user management.
- [ ] Operation overlay contracts exist as a SemanticShell base and LeumitDB fork; LeumitDB must become an extension/profile, not an independently edited duplicate.
- [ ] Link migration must be planned before moving `ApplicationShell/`; there are over 10k wikilinks in the scanned docs and high-traffic root-qualified links into `ApplicationShell/`.
- [ ] Directory wikilinks such as `[[ApplicationShell]]` and `[[ApplicationShell/spec-system.md]]` need explicit index targets.
- [ ] Historical plans/archive contain many broken or pre-split links; they should be quarantined, not force-fixed into active specs.
- [ ] Generated/vendor/build paths must be excluded from all doc inventories and link validators.

## Contract/source authority map

| Concern | Canonical/product source | Executable/enforced source | Merge action |
|---|---|---|---|
| Command runtime semantics | `[[ApplicationShell/SemanticShell/06-backend/command-runtime.md]]` | `[[implementations/leumitdb/contracts/commands]]` | Implementation command registry is executable authority; older Obsidian command enums need migration map or archival banner. |
| IBM i workbench commands | `[[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/command-inventory.md]]` | `[[implementations/leumitdb/contracts/commands]]` | Do not restate partial command IDs in product-shell docs. Link to inventory. |
| Contract kernel | `[[ApplicationShell/SemanticShell/04-contracts/contract-kernel.md]]` | `[[implementations/leumitdb/contracts]]` + contract tooling | Keep SemanticShell/LeumitDB owner specs as intent; implementation packs as enforced truth. |
| Avatica runtime / URL | `[[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db.md]]` | `[[implementations/leumitdb/contracts/avatica-runtime]]` | Keep implementation schema; do not import old `avaticaPassword` URL/client-property semantics. |
| L0 import facts | `[[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-virtual-db/resources/l0-sql-visible-type-contract.md]]` and `[[ApplicationShell/LeumitDB/04-contracts/ibmi-calcite-workbench/resources/ibmi-metadata-model.md]]` | `[[implementations/leumitdb/contracts/l0-import]]` | Keep separate from authored relationship overlays. |
| User management | `[[ApplicationShell/SemanticShell/04-contracts/user-management-contract]]` | future shell/platform implementation contracts | Deprecate/pointer LeumitDB `users` pack. User management is shell-owned. |
| Operation overlays | `[[ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract]]` | product extensions only | SemanticShell owns generic overlay. LeumitDB narrows via extension/profile. |
| UI/surface bindings | `[[ApplicationShell/SemanticShell/04-contracts/ui-binding-contract]]`, `[[ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract]]`, `[[ApplicationShell/SemanticShell/05-frontend/frontend-shell.md]]` | `[[implementations/leumitdb/contracts/frontend-shell]]` | Define layering: shell contract → product contribution manifest → implementation guardrails. |
| Theme | `[[ApplicationShell/SemanticShell/04-contracts/theme-contract]]` and `[[ApplicationShell/SemanticShell/05-frontend/frontend-shell.md]]` | `[[implementations/leumitdb/contracts/theme-shell]]` | Mirror stable vocabulary only after validation. |
| Product composition | `[[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration.md]]` | frontend contribution/command contracts | Retain as composition doc after stale placeholders are removed. |

## Link migration risks

Subagent link audit found:

- 1,102 Markdown files scanned.
- 10,703 wikilinks found.
- 49 Markdown relative links found.
- 10,614 links referencing `ApplicationShell`, `ApplicationShell/docs/`, `specs`, or `plans`.
- 207 potential broken links by strict scan, concentrated in historical/archived material.

Root-qualified links such as the following work only while `ApplicationShell/` remains at vault root:

```md
[[ApplicationShell/SemanticShell/05-frontend/user-management-surface]]
[[ApplicationShell/LeumitDB/04-contracts/users/persistence/users.sql]]
[[ApplicationShell/plans/implementation-ready-repo-shape-2026-05-20/README]]
```

If `ApplicationShell/` moves under `ApplicationShell/docs/`, every root-qualified wikilink must be rewritten or old high-traffic files must become redirect/index stubs.

Recommended redirect/index stubs if moving later:

- `ApplicationShell/spec-system.md`
- `ApplicationShell/SemanticShell/README.md`
- `ApplicationShell/LeumitDB/README.md`
- `ApplicationShell/plans/README.md`

## Recommended merge strategy

### Phase 0 — Freeze and classify

- [ ] Commit or park current dirty ApplicationShell/docs/implementation state.
- [ ] Add a source-map note that identifies canonical authority per concern.
- [ ] Mark `plans`, `reports`, `qa`, `materials`, `ai-docs`, `_archive`, generated, vendor, and build outputs as non-canonical by default.

### Phase 1 — Repair low-risk documentation hazards

- [ ] Resolve the `spec-index` kind mismatch in `[[ApplicationShell/spec-system.md]]` if present.
- [ ] Decide and document the fate of `[[ApplicationShell/modules/evidence-workbench.md]]`.
- [ ] Add historical/superseded labels to status reports that no longer reflect current contract state.
- [ ] Convert fragile relative Markdown links in active docs to wikilinks.
- [ ] Replace directory wikilinks with explicit file/index links.

### Phase 2 — Correct authority leaks before movement

- [ ] Prune stale command/API placeholders from `[[ApplicationShell/LeumitDB/05-frontend/product-shell-configuration.md]]`.
- [ ] Add deprecation/pointer banners to LeumitDB user-management docs that duplicate shell-owned contracts.
- [ ] Correct settings contribution wording so user/admin CRUD is not routed to an activity.
- [ ] Refactor operation-overlay documentation relationship: SemanticShell base, LeumitDB extension/profile.
- [ ] Add migration map for legacy command IDs if old command docs are retained.

### Phase 3 — Link-safe migration decision

Choose one:

- [ ] **Keep `ApplicationShell/` at vault root** and add a source map from `ApplicationShell/docs/` to `ApplicationShell/`.
- [ ] **Move to `ApplicationShell/docs/ApplicationShell/`** and rewrite `[[ApplicationShell/...]]` links to `[[ApplicationShell/docs/ApplicationShell/...]]` with temporary redirect stubs.
- [ ] **Move to `ApplicationShell/docs/appshell/`** and rewrite links to lower-case product paths with redirect stubs.

Do not move files until the destination path is chosen and the rewrite script is ready.

### Phase 4 — Add guardrails

- [ ] Add documentation inventory script excluding generated/vendor/build folders.
- [ ] Add wikilink validator for active docs only.
- [ ] Add rule that `ApplicationShell/**` cannot link to non-canonical plans/reports as normative source.
- [ ] Add check for directory wikilinks.
- [ ] Add check for stale generic command IDs in active product-shell docs.
- [ ] Add check that LeumitDB user-management docs cannot claim product ownership.

## Bottom line

`ApplicationShell/docs/` is the right canonical spec spine. `ApplicationShell/` contains valuable shell/product contract packs and historical design context, but it also contains duplicated contracts, stale placeholder command/API docs, and many historical links. The merge should be a **classified source-map migration**, not a folder merge.
