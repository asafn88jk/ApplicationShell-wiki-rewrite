# Stale Active Docs Archive — 2026-05-22

Archived by request: aggressive purge of active docs that still referenced deleted ApplicationShell implementation/codegen roots.

## Why

These documents cited one or more deleted roots as current implementation/codegen evidence:

- `ApplicationShell/backend`
- `ApplicationShell/frontend`
- `ApplicationShell/codegen`
- `ApplicationShell/tools/codegen`
- `pnpm --dir ApplicationShell/frontend`
- `mvn -f ApplicationShell/backend`

Current executable truth is `implementations/leumitdb`. `ApplicationShell` is source/spec authority only.

## Rule

Regex used:

```
ApplicationShell/(?:backend|frontend|codegen)(?:/|\b)|ApplicationShell/tools/codegen(?:/|\b)|pnpm --dir ApplicationShell/frontend|mvn -f ApplicationShell/backend
```

## Archived files
Count: 304

| Original active path | Archive path |
| --- | --- |
| `ApplicationShell/LeumitDB/01-product/non-goals.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/01-product/non-goals.md` |
| `ApplicationShell/LeumitDB/01-product/permissions-model.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/01-product/permissions-model.md` |
| `ApplicationShell/LeumitDB/01-product/purpose.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/01-product/purpose.md` |
| `ApplicationShell/LeumitDB/01-product/resources/access/auth-permission-object-scope.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/01-product/resources/access/auth-permission-object-scope.md` |
| `ApplicationShell/LeumitDB/01-product/resources/access/user-profile-ownership.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/01-product/resources/access/user-profile-ownership.md` |
| `ApplicationShell/LeumitDB/01-product/users-and-access.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/01-product/users-and-access.md` |
| `ApplicationShell/LeumitDB/02-flows/access/login.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/access/login.md` |
| `ApplicationShell/LeumitDB/02-flows/connections/connect.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/connections/connect.md` |
| `ApplicationShell/LeumitDB/02-flows/connections/manage-ibmi-connection-profiles.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/connections/manage-ibmi-connection-profiles.md` |
| `ApplicationShell/LeumitDB/02-flows/cross-activity/preview-apply-discard.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/cross-activity/preview-apply-discard.md` |
| `ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/cross-activity/validate-with-jena.md` |
| `ApplicationShell/LeumitDB/02-flows/function-packs/admin-author-function-pack.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/function-packs/admin-author-function-pack.md` |
| `ApplicationShell/LeumitDB/02-flows/management/avatica-jdbc-connect.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/management/avatica-jdbc-connect.md` |
| `ApplicationShell/LeumitDB/02-flows/management/avatica-query-execution.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/management/avatica-query-execution.md` |
| `ApplicationShell/LeumitDB/02-flows/management/manage-server.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/management/manage-server.md` |
| `ApplicationShell/LeumitDB/02-flows/management/manual-save-restore.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/management/manual-save-restore.md` |
| `ApplicationShell/LeumitDB/02-flows/metadata-catalog/author-relationships.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/metadata-catalog/author-relationships.md` |
| `ApplicationShell/LeumitDB/02-flows/metadata-catalog/manage-metadata-sets.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/metadata-catalog/manage-metadata-sets.md` |
| `ApplicationShell/LeumitDB/02-flows/metadata-catalog/propose-relationships.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/metadata-catalog/propose-relationships.md` |
| `ApplicationShell/LeumitDB/02-flows/metadata-catalog/refresh-metadata.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/metadata-catalog/refresh-metadata.md` |
| `ApplicationShell/LeumitDB/02-flows/resources/guides/avatica-login-query-flow-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/resources/guides/avatica-login-query-flow-guide.md` |
| `ApplicationShell/LeumitDB/02-flows/resources/guides/connection-profile-flow-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/resources/guides/connection-profile-flow-guide.md` |
| `ApplicationShell/LeumitDB/02-flows/resources/guides/metadata-import-refresh-flow-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/resources/guides/metadata-import-refresh-flow-guide.md` |
| `ApplicationShell/LeumitDB/02-flows/resources/guides/validation-flow-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/resources/guides/validation-flow-guide.md` |
| `ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-publish.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-publish.md` |
| `ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-serve.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/02-flows/virtual-databases/compile-and-serve.md` |
| `ApplicationShell/LeumitDB/03-architecture/activity-model.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/activity-model.md` |
| `ApplicationShell/LeumitDB/03-architecture/authoring-workbench.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/authoring-workbench.md` |
| `ApplicationShell/LeumitDB/03-architecture/backend-runtime-overview.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/backend-runtime-overview.md` |
| `ApplicationShell/LeumitDB/03-architecture/calcite-avatica-runtime.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/calcite-avatica-runtime.md` |
| `ApplicationShell/LeumitDB/03-architecture/connection-surfaces.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/connection-surfaces.md` |
| `ApplicationShell/LeumitDB/03-architecture/contribution-shape.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/contribution-shape.md` |
| `ApplicationShell/LeumitDB/03-architecture/event-bus-usage.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/event-bus-usage.md` |
| `ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/metadata-catalog.md` |
| `ApplicationShell/LeumitDB/03-architecture/permissions-boundary.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/permissions-boundary.md` |
| `ApplicationShell/LeumitDB/03-architecture/resources/validation/ibmi-validation-rules.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/resources/validation/ibmi-validation-rules.md` |
| `ApplicationShell/LeumitDB/03-architecture/semantic-jena-service.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/semantic-jena-service.md` |
| `ApplicationShell/LeumitDB/03-architecture/semantic-shell-consumption.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/semantic-shell-consumption.md` |
| `ApplicationShell/LeumitDB/03-architecture/spring-packaging.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/spring-packaging.md` |
| `ApplicationShell/LeumitDB/03-architecture/state-management.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/state-management.md` |
| `ApplicationShell/LeumitDB/03-architecture/user-and-profile-model.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/user-and-profile-model.md` |
| `ApplicationShell/LeumitDB/03-architecture/virtual-database-server.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/03-architecture/virtual-database-server.md` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/rules/avatica-url-rules.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/rules/avatica-url-rules.md` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract.md` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/rules/avatica-user-connection-rules.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/rules/avatica-user-connection-rules.md` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection.md` |
| `ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/command-contracts/codegen/target-files.md` |
| `ApplicationShell/LeumitDB/04-contracts/command-contracts/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/command-contracts/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/command-contracts.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/command-contracts.md` |
| `ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/commands/codegen/target-files.md` |
| `ApplicationShell/LeumitDB/04-contracts/commands/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/commands/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/commands.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/commands.md` |
| `ApplicationShell/LeumitDB/04-contracts/frontend-api/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/frontend-api/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/frontend-api.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/frontend-api.md` |
| `ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/function-packs/codegen/target-files.md` |
| `ApplicationShell/LeumitDB/04-contracts/function-packs/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/function-packs/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/function-packs.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/function-packs.md` |
| `ApplicationShell/LeumitDB/04-contracts/handoffs/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/handoffs/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/handoffs.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/handoffs.md` |
| `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles.md` |
| `ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/l0-relationships/codegen/target-files.md` |
| `ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/l0-relationships/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/l0-relationships.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/l0-relationships.md` |
| `ApplicationShell/LeumitDB/04-contracts/node-classes/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/node-classes/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/node-classes.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/node-classes.md` |
| `ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/object-permissions/codegen/target-files.md` |
| `ApplicationShell/LeumitDB/04-contracts/object-permissions/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/object-permissions/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/object-permissions.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/object-permissions.md` |
| `ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/operation-overlays/codegen/target-files.md` |
| `ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/operation-overlays/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/operation-overlays.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/operation-overlays.md` |
| `ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/provider-input-output/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/provider-input-output.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/provider-input-output.md` |
| `ApplicationShell/LeumitDB/04-contracts/resources/guides/avatica-login-query-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/resources/guides/avatica-login-query-guide.md` |
| `ApplicationShell/LeumitDB/04-contracts/resources/guides/connection-profile-active-runtime-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/resources/guides/connection-profile-active-runtime-guide.md` |
| `ApplicationShell/LeumitDB/04-contracts/resources/guides/validation-contract-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/resources/guides/validation-contract-guide.md` |
| `ApplicationShell/LeumitDB/04-contracts/resources/ibmi/connection-process-and-ports.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/resources/ibmi/connection-process-and-ports.md` |
| `ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/saved-states/codegen/target-files.md` |
| `ApplicationShell/LeumitDB/04-contracts/saved-states/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/saved-states/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/saved-states.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/saved-states.md` |
| `ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/state-and-events/codegen/target-files.md` |
| `ApplicationShell/LeumitDB/04-contracts/state-and-events/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/state-and-events/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/state-and-events.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/state-and-events.md` |
| `ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/surface-bindings/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/surface-bindings.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/surface-bindings.md` |
| `ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/ui-bindings/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/ui-bindings.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/ui-bindings.md` |
| `ApplicationShell/LeumitDB/04-contracts/users/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/users/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/validation-issues/codegen/target-files.md` |
| `ApplicationShell/LeumitDB/04-contracts/validation-issues/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/validation-issues/spec.md` |
| `ApplicationShell/LeumitDB/04-contracts/validation-issues.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/validation-issues.md` |
| `ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/activity-layouts/connections-layout.md` |
| `ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout.md` |
| `ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/activity-layouts/metadata-catalog-layout.md` |
| `ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout.md` |
| `ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/avatica-connection-panel.md` |
| `ApplicationShell/LeumitDB/05-frontend/code-editor-bindings.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/code-editor-bindings.md` |
| `ApplicationShell/LeumitDB/05-frontend/connection-profile-management.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/connection-profile-management.md` |
| `ApplicationShell/LeumitDB/05-frontend/connections-tree.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/connections-tree.md` |
| `ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/e2e-screen-model.md` |
| `ApplicationShell/LeumitDB/05-frontend/form-details-bindings.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/form-details-bindings.md` |
| `ApplicationShell/LeumitDB/05-frontend/frontend-root.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/frontend-root.md` |
| `ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/graph-editor-bindings.md` |
| `ApplicationShell/LeumitDB/05-frontend/metadata-catalog-tree.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/metadata-catalog-tree.md` |
| `ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions.md` |
| `ApplicationShell/LeumitDB/05-frontend/table-editor-bindings.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/table-editor-bindings.md` |
| `ApplicationShell/LeumitDB/05-frontend/theme-usage.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/theme-usage.md` |
| `ApplicationShell/LeumitDB/05-frontend/virtual-database-tree.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/05-frontend/virtual-database-tree.md` |
| `ApplicationShell/LeumitDB/06-backend/avatica-server/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/avatica-server/resources/fixtures/jdbc-url-login-examples.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/resources/fixtures/jdbc-url-login-examples.md` |
| `ApplicationShell/LeumitDB/06-backend/avatica-server/resources/guides/server-lifecycle-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/resources/guides/server-lifecycle-guide.md` |
| `ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/avatica-server/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/guides/query-runtime-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-runtime/resources/guides/query-runtime-guide.md` |
| `ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/resources/guides/schema-generation-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/resources/guides/schema-generation-guide.md` |
| `ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/calcite-schema-generation/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/command-handlers/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/command-handlers/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/command-handlers/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/command-handlers/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/exact-backend-architecture/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/exact-backend-architecture/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/frontend-api/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/frontend-api/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/function-packs/resources/java/java-compiler-api.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/function-packs/resources/java/java-compiler-api.md` |
| `ApplicationShell/LeumitDB/06-backend/function-packs/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/function-packs/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/checks/fixture-backed-checks.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/checks/fixture-backed-checks.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/guides/runtime-connection-execution-packet.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/guides/runtime-connection-execution-packet.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/libraries/jt400/jdbc-verified-facts.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/resources/libraries/jt400/jdbc-verified-facts.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-connection-profiles/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/checks/no-mock-and-fixture-checks.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/checks/no-mock-and-fixture-checks.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/fixtures/l0-import-fixture-pack.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/guides/import-refresh-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/guides/import-refresh-guide.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/persistence/schema-and-repositories.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/persistence/schema-and-repositories.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/discovery-snippets.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/discovery-snippets.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/jdbc-database-metadata.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/jdbc-database-metadata.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscolumns-view.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscolumns-view.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscst-view.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syscst-view.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysfiles-view.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysfiles-view.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysindexes-view.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysindexes-view.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeycst-view.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeycst-view.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeys-view.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/syskeys-view.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysrefcst-view.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysrefcst-view.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/systables-view.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/systables-view.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysviewdep-view.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/qsys2/sysviewdep-view.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/metadata-import-service.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/metadata-import-service.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/relation-classifier.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/resources/snippets/relation-classifier.md` |
| `ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/ibmi-metadata-catalog/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/manual-save-restore/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/manual-save-restore/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/manual-save-restore/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/runtime-code/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/runtime-code/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/runtime-overview/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/runtime-overview/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/runtime-overview/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/runtime-overview/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/schema-compile-publish/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/semantic-jena-service/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/semantic-jena-service/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/semantic-jena-service/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/spring-packaging/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/spring-packaging/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/user-management/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/user-management/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/user-management/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/user-management/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/validation/resources/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/validation/resources/README.md` |
| `ApplicationShell/LeumitDB/06-backend/validation/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/validation/spec.md` |
| `ApplicationShell/LeumitDB/06-backend/virtual-database-model/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/virtual-database-model/spec.md` |
| `ApplicationShell/LeumitDB/07-adapters/external-provider-relay.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/07-adapters/external-provider-relay.md` |
| `ApplicationShell/LeumitDB/08-quality/backend-required-checks.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/08-quality/backend-required-checks.md` |
| `ApplicationShell/LeumitDB/08-quality/required-checks.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/08-quality/required-checks.md` |
| `ApplicationShell/LeumitDB/08-quality/ui-binding-required-checks.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/08-quality/ui-binding-required-checks.md` |
| `ApplicationShell/SemanticShell/01-product/non-goals.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/01-product/non-goals.md` |
| `ApplicationShell/SemanticShell/01-product/purpose.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/01-product/purpose.md` |
| `ApplicationShell/SemanticShell/02-flows/command-preview-apply-flow.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/02-flows/command-preview-apply-flow.md` |
| `ApplicationShell/SemanticShell/02-flows/handoff-proposal-review-flow.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/02-flows/handoff-proposal-review-flow.md` |
| `ApplicationShell/SemanticShell/02-flows/manual-save-restore-flow.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/02-flows/manual-save-restore-flow.md` |
| `ApplicationShell/SemanticShell/02-flows/selection-to-editor-flow.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/02-flows/selection-to-editor-flow.md` |
| `ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/editor-surface-model.md` |
| `ApplicationShell/SemanticShell/03-architecture/event-bus.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/event-bus.md` |
| `ApplicationShell/SemanticShell/03-architecture/handoff-provider-model.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/handoff-provider-model.md` |
| `ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/resources/graph-surface-implementation-guide.md` |
| `ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/resources/graphtool/reactflow-graph-runtime-dossier.md` |
| `ApplicationShell/SemanticShell/03-architecture/runtime-registries.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/runtime-registries.md` |
| `ApplicationShell/SemanticShell/03-architecture/semantic-jena-runtime.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/semantic-jena-runtime.md` |
| `ApplicationShell/SemanticShell/03-architecture/shell-boundaries.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/shell-boundaries.md` |
| `ApplicationShell/SemanticShell/03-architecture/state-management.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/state-management.md` |
| `ApplicationShell/SemanticShell/03-architecture/workbench-contribution-model.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/03-architecture/workbench-contribution-model.md` |
| `ApplicationShell/SemanticShell/04-contracts/client-integration/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/client-integration/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/command-validation-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/command-validation-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/command-validation-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/gap-closure-tests.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/gap-closure-tests.md` |
| `ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract/tests/contract-tests.md` |
| `ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/editor-surface-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/event-bus-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/event-bus-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/event-bus-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/event-bus-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/graph-command-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-command-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-renderer-adapter-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/graph-runtime/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-runtime/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract/tests/contract-tests.md` |
| `ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/graph-surface-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/tests/contract-tests.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract/tests/contract-tests.md` |
| `ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/handoff-proposal-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/node-selection-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/node-selection-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/node-selection-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/node-selection-contract/tests/contract-tests.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/node-selection-contract/tests/contract-tests.md` |
| `ApplicationShell/SemanticShell/04-contracts/node-selection-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/node-selection-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/operation-overlay-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/saved-state-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/saved-state-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/saved-state-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/saved-state-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/saved-state-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/saved-state-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/state-management-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/state-management-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/state-management-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/state-management-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/state-management-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/theme-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/theme-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/theme-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/theme-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/theme-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/contract-tests.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/ui-binding-contract/tests/contract-tests.md` |
| `ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/ui-binding-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/user-management-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/user-management-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/user-management-contract.md` |
| `ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/codegen/target-files.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/codegen/target-files.md` |
| `ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/spec.md` |
| `ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/tests/contract-tests.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract/tests/contract-tests.md` |
| `ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/workbench-contribution-contract.md` |
| `ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/activity-bar.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/activity-bar.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/app-shell.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/app-shell.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/command-bar.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/command-bar.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/context-menu-host.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/context-menu-host.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/editor-area.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/editor-area.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/explorer-pane.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/explorer-pane.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/operation-dialog.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/operation-dialog.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/overlay-host.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/panel.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/panel.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/secondary-side-bar.md` |
| `ApplicationShell/SemanticShell/05-frontend/components/top-bar.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/components/top-bar.md` |
| `ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md` |
| `ApplicationShell/SemanticShell/05-frontend/excalidraw-primitives.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/excalidraw-primitives.md` |
| `ApplicationShell/SemanticShell/05-frontend/frontend-root.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/frontend-root.md` |
| `ApplicationShell/SemanticShell/05-frontend/graph-surface-host.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/graph-surface-host.md` |
| `ApplicationShell/SemanticShell/05-frontend/operation-status-ui.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/operation-status-ui.md` |
| `ApplicationShell/SemanticShell/05-frontend/pane-rules.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/pane-rules.md` |
| `ApplicationShell/SemanticShell/05-frontend/proposal-review-ui.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/proposal-review-ui.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-autocomplete.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-autocomplete.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-java-language.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-java-language.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-language-support.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-language-support.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-lint.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-lint.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-state-view-core.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/codemirror/codemirror-state-view-core.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/codemirror/editor-platform-architecture.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/codemirror/editor-platform-architecture.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/README.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/README.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/implementation-guide.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/editor-surface-hosts/implementation-guide.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/operation-dialog/jetv3-operation-dialog.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/operation-dialog/jetv3-operation-dialog.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/shadcn/alert-dialog.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/shadcn/alert-dialog.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/shadcn/component-pattern.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/shadcn/data-table.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/shadcn/dropdown-menu.md` |
| `ApplicationShell/SemanticShell/05-frontend/resources/shadcn/tabs.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/resources/shadcn/tabs.md` |
| `ApplicationShell/SemanticShell/05-frontend/settings-modal.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/settings-modal.md` |
| `ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/shadcn-primitives.md` |
| `ApplicationShell/SemanticShell/05-frontend/shell-components.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/shell-components.md` |
| `ApplicationShell/SemanticShell/05-frontend/shell-frame.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/shell-frame.md` |
| `ApplicationShell/SemanticShell/05-frontend/style-system.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/style-system.md` |
| `ApplicationShell/SemanticShell/05-frontend/test-selectors.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/test-selectors.md` |
| `ApplicationShell/SemanticShell/05-frontend/theme-system.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/theme-system.md` |
| `ApplicationShell/SemanticShell/05-frontend/ui-binding.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/ui-binding.md` |
| `ApplicationShell/SemanticShell/05-frontend/ui-primitive-api.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/ui-primitive-api.md` |
| `ApplicationShell/SemanticShell/05-frontend/ui-primitives.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/ui-primitives.md` |
| `ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/05-frontend/workbench-visual-contract.md` |
| `ApplicationShell/SemanticShell/06-backend/backend-validation.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/06-backend/backend-validation.md` |
| `ApplicationShell/SemanticShell/06-backend/command-runtime.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/06-backend/command-runtime.md` |
| `ApplicationShell/SemanticShell/06-backend/handoff-runtime.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/06-backend/handoff-runtime.md` |
| `ApplicationShell/SemanticShell/06-backend/manual-save-restore.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/06-backend/manual-save-restore.md` |
| `ApplicationShell/SemanticShell/07-adapters/provider-adapter.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/07-adapters/provider-adapter.md` |
| `ApplicationShell/SemanticShell/08-quality/codemirror-platform-quality-gates.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/08-quality/codemirror-platform-quality-gates.md` |
| `ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/08-quality/frontend-ui-spec-completeness-checklist.md` |
| `ApplicationShell/SemanticShell/08-quality/graph-surface-quality-gates.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/08-quality/graph-surface-quality-gates.md` |
| `ApplicationShell/SemanticShell/08-quality/required-checks.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/08-quality/required-checks.md` |
| `ApplicationShell/SemanticShell/08-quality/style-enforcement.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/08-quality/style-enforcement.md` |
| `ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/08-quality/ui-binding-enforcement.md` |
| `ApplicationShell/SemanticShell/modules/editor-calcite/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/modules/editor-calcite/spec.md` |
| `ApplicationShell/SemanticShell/modules/editor-collaboration/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/modules/editor-collaboration/spec.md` |
| `ApplicationShell/SemanticShell/modules/editor-dsl-lezer/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/modules/editor-dsl-lezer/spec.md` |
| `ApplicationShell/SemanticShell/modules/editor-gauge/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/modules/editor-gauge/spec.md` |
| `ApplicationShell/SemanticShell/modules/editor-html-normalized/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/modules/editor-html-normalized/spec.md` |
| `ApplicationShell/SemanticShell/modules/editor-java/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/modules/editor-java/spec.md` |
| `ApplicationShell/SemanticShell/modules/editor-repo-source/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/modules/editor-repo-source/spec.md` |
| `ApplicationShell/SemanticShell/modules/editor-sql/spec.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/modules/editor-sql/spec.md` |
| `ApplicationShell/docs/superpowers/reports/2026-05-22-applicationshell-docs-merge-audit.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/docs/superpowers/reports/2026-05-22-applicationshell-docs-merge-audit.md` |

## Archived non-Markdown stale active files

Count: 9

| Original active path | Archive path |
| --- | --- |
| `ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/codegen/targets.yaml` |
| `ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/codegen/targets.yaml` |
| `ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/frontend-api/codegen/targets.yaml` |
| `ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/ibmi-connection-profiles/codegen/targets.yaml` |
| `ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/04-contracts/users/codegen/targets.yaml` |
| `ApplicationShell/LeumitDB/06-backend/user-management/resources/ddl/access-ownership-schema.sql` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/user-management/resources/ddl/access-ownership-schema.sql` |
| `ApplicationShell/LeumitDB/06-backend/user-management/resources/fixtures/access-ownership-e2e.sql` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/LeumitDB/06-backend/user-management/resources/fixtures/access-ownership-e2e.sql` |
| `ApplicationShell/SemanticShell/04-contracts/user-management-contract/codegen/targets.yaml` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/SemanticShell/04-contracts/user-management-contract/codegen/targets.yaml` |
| `ApplicationShell/tools/readiness-report.py` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/tools/readiness-report.py` |

## Late purge: formerly exempt stale plan/report files

Count: 2

| Original active path | Archive path |
| --- | --- |
| `ApplicationShell/docs/superpowers/plans/2026-05-22-release-gate-contract-recovery-plan.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/docs/superpowers/plans/2026-05-22-release-gate-contract-recovery-plan.md` |
| `ApplicationShell/docs/superpowers/reports/2026-05-22-contract-schema-truth-audit.md` | `ApplicationShell/_archive/stale-active-docs-2026-05-22/ApplicationShell/docs/superpowers/reports/2026-05-22-contract-schema-truth-audit.md` |
