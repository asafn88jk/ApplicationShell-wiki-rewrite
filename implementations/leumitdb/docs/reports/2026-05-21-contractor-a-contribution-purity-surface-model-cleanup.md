# Contractor Lead A Report — Contribution Purity + Surface Model Cleanup

Date: 2026-05-21 21:00 IDT
Repository: `/Users/anahum/git/appshell/implementations/leumitdb`
Plan reference: `/Users/anahum/git/appshell/docs/superpowers/plans/2026-05-21-ux-visual-spec-repair-plan.md`

## Scope

Owned files:

- `frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx`
- `frontend/src/clients/leumitdb/contributions/metadata-catalog/metadataCatalog.test.tsx`
- `frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx`
- `frontend/src/clients/leumitdb/contributions/virtual-databases/virtualDatabases.test.tsx`

Minimal integration file touched:

- `frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`

## Subagents / focused audits used

- Semgrep audit worker: baseline and after-fix scoped Semgrep JSON/counts for metadata catalog + VDB contribution files.
- Integration audit worker: inspected app imports/call sites for registry/host responsibilities and generic surface command forwarding.
- Test audit worker: inventoried and updated metadata/VDB contribution tests to shell-hosted harnesses instead of contribution React components.

## Baseline in owned contribution files

Targeted Semgrep before repair, scoped to the two owned contribution files:

- Total findings: 96
- `leumitdb.no-jsx-in-contributions`: 39
- `leumitdb.no-raw-editor-surface-actions`: 27
- `leumitdb.no-shell-host-or-registry-in-contributions`: 12
- `leumitdb.no-react-state-in-contributions`: 12
- `leumitdb.no-react-import-in-contributions`: 2
- `leumitdb.no-shell-control-primitives-in-client-ui`: 2
- `leumitdb.no-component-exports-in-contributions`: 2

## Implementation summary

- Removed React imports/hooks/component exports from metadata catalog and virtual database contribution modules.
- Removed contribution-local `EditorSurfaceHost`, shell registry creation, `Tree`, `Tabs`, `Input`, `Select`, and `Checkbox` usage.
- Replaced contribution registry builders with declarative surface-definition builders:
  - `createMetadataCatalogSurfaceDefinitions(...)`
  - `createVirtualDatabaseSurfaceDefinitions(...)`
- Replaced raw editor action object literals with typed positional `surfaceAction(...)` factories.
- Converted checkbox/render-cell table columns into declarative row fields and `valuePath` columns.
- Replaced JSX filter slots with declarative `filters` model entries.
- Added pure create-surface builders for root create forms:
  - `buildMetadataSetCreateEditor(...)`
  - `buildVirtualDatabaseCreateEditor(...)`
- Adjusted `leumitWorkbenchModel.tsx` integration to create shell registries in app binding and dispatch metadata/VDB surface commands through explicit per-domain mappers.
- Updated owned tests to verify declarative builders through shell-owned `EditorSurfaceHost` harnesses.

## Verification commands

### Passed

```bash
uvx semgrep==1.163.0 --jobs 1 --no-git-ignore --json --config semgrep/rules/leumitdb-ui-shell-contract.yml \
  frontend/src/clients/leumitdb/contributions/metadata-catalog/index.tsx \
  frontend/src/clients/leumitdb/contributions/virtual-databases/index.tsx \
  frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx
```

Result: 0 findings / 0 blocking in Contractor A scope.

```bash
pnpm --filter @leumitdb/frontend exec vitest run \
  src/clients/leumitdb/contributions/metadata-catalog/metadataCatalog.test.tsx \
  src/clients/leumitdb/contributions/virtual-databases/virtualDatabases.test.tsx
```

Result: 2 files passed / 10 tests passed.

### Broader gate status observed, not owned by Contractor A

```bash
pnpm run check:semgrep
```

Result: failed with 3 remaining blockers, all outside Contractor A files:

- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`
  - `leumitdb.no-react-import-in-contributions`: 1
  - `leumitdb.no-jsx-in-contributions`: 2

```bash
pnpm --filter @leumitdb/frontend typecheck
```

Result: failed outside Contractor A files:

- `frontend/src/clients/leumitdb/contributions/user-admin/user-admin.test.tsx` imports removed `UserManagementContribution` from `./index`.

## Remaining blockers in Contractor A scope

None. Targeted Semgrep for metadata catalog, virtual databases, and their app integration returned 0 findings.

## Handoff notes

- Connections contribution still has React/JSX Semgrep blockers and must be handled by the Connections contractor; do not reintroduce React rendering into metadata/VDB contributions.
- User-admin test/export mismatch is a concurrent contractor issue; typecheck remains blocked until that test is migrated to the new user-management surface host exports.
- Contribution-owned filters are now declarative metadata (`filters`) rather than JSX `filterSlot`. If interactive filter controls are required, implement them in the shell table host from the declarative model, not in contribution modules.
