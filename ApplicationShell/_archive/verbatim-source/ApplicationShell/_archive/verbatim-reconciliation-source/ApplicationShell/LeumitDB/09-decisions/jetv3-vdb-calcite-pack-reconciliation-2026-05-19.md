---
id: leumitdb-jetv3-vdb-calcite-pack-reconciliation-2026-05-19
status: draft
kind: decision
owner: LeumitDB
implementationDeps: []
testingDeps: []
---

# JETv3 VDB Calcite Pack Reconciliation

Source pack: the new local JETv3 VDB Calcite implementation pack in `materials`.

This pack is useful implementation material, but it is not imported as-is. It is adapted to the LeumitDB decisions already made in this vault.

## Name mapping

| Pack term | LeumitDB term |
|---|---|
| JETv3 | LeumitDB for this product scope |
| Catalogs activity | Metadata Catalog activity |
| Calcite activity | Virtual Databases activity plus Management activity |
| L0 Catalog | global metadata pool plus named metadata sets |
| pack relationship wording | L0 relationship or virtual database relationship, depending on scope |
| diagnostics | operation log, compile output, or blocking issue banner |

## Adopt

- Persist definitions; build disposable Calcite runtimes from published compiled artifacts.
- Avatica exposes published virtual databases only. Drafts are not exposed.
- Compile/publish is explicit. Authoring changes do not affect Avatica until compile and publish succeed.
- New Avatica sessions use the currently published compiled artifact. Existing sessions stay pinned to the compiled artifact opened by that session until close or timeout.
- Compile/apply failure leaves the previous published artifact active.
- Code editor surfaces use backend-backed SQL/Java completion and backend compile/validation issues.
- Backend validation runs before compile/publish and writes no partial saved data on failure.
- Runtime status belongs in Management editor surfaces, not explorer tree nodes.
- Per-object owner/private/public access is accepted for metadata sets/L0 catalogs and VDBs.
- User management remains local username/password with regular user/admin granularity.
- Function Packs are accepted as an admin-only Java authoring module. Published versions are usable by authenticated users through VDB SQL.

## Adapt

- Connection profile shape stays small: `name`, `host`, `defaultSchema`, `tlsEnabled`, IBM i username, encrypted IBM i password. User-entered port, naming mode, library list, and CCSID profile are not profile fields in current scope.
- TLS selects IBM i JDBC port: `8471` without TLS, `9471` with TLS.
- Avatica URL selection uses `/avatica/{virtualDatabaseId}/{connectionProfileName}` for the authenticated LeumitDB user. The selected profile name is scoped to that user.
- IBM i credentials are loaded from the selected per-user profile after Avatica user/password authentication succeeds.
- Pack source binding slots are not exposed to users. If internal slots are needed later, they must compile to the one selected runtime profile in current LeumitDB scope.
- Pack L0 versioning becomes LeumitDB metadata revision pinning in compiled artifacts. Named metadata sets remain organizational references, not separate copies or permission scopes.
- Pack validation reports become targetable issues plus operation logs. The UI does not add a diagnostics activity/panel/badge system.
- Pack activity set is normalized to LeumitDB activities: Connections, Metadata Catalog, Virtual Databases, Function Packs, Management.
- Pack identity/visibility rules are superseded by [[ApplicationShell/LeumitDB/01-product/resources/access/auth-permission-object-scope]].

## Reject or defer for current scope

- Connections activity as an IBM i object browser. Connections manages profiles and active runtime connection only; metadata import/refresh belongs to Metadata Catalog.
- Relationship sets, field mapping sets, running runtimes, pending versions, or settings as explorer nodes.
- Per-set FK relationship groups. L0 relationships live on the global metadata pool and are edited through relevant object/graph/table surfaces.
- Non-password Avatica auth examples. Current scope uses LeumitDB username/password for Avatica and IBM i username/password in the selected profile.
- Dashboard/card/status-badge UI recommendations.
- User-visible CodeMirror bidi settings. Native text rendering may exist, but no settings surface is specified.

## Still incomplete for cold implementation

- The source pack does not provide generated DTOs/OpenAPI/persistence DDL for VDB versioning, session pinning, or publish registry.
- The pack cites external docs but does not curate them locally into implementation resources.
- The pack does not settle the exact Avatica `Meta` implementation strategy: subclass/delegate `JdbcMeta` vs direct `Meta` implementation.
- The pack recommends Calcite server DDL replay. Current LeumitDB runtime specs prefer programmatic schema/table registration from compiled artifacts. This remains an implementation decision, not an automatic switch.
- Function-pack implementation details still need generated DTOs, OpenAPI, persistence DDL, and no-mock E2E fixtures.
- No no-mock E2E fixture identifies a concrete reachable IBM i server/profile.

## Files updated from this reconciliation

- [[ApplicationShell/LeumitDB/01-product/purpose]]
- [[ApplicationShell/LeumitDB/01-product/users-and-access]]
- [[ApplicationShell/LeumitDB/01-product/permissions-model]]
- [[ApplicationShell/LeumitDB/03-architecture/permissions-boundary]]
- [[ApplicationShell/LeumitDB/01-product/resources/access/auth-permission-object-scope]]
- [[ApplicationShell/LeumitDB/03-architecture/activity-model]]
- [[ApplicationShell/LeumitDB/03-architecture/contribution-shape]]
- [[ApplicationShell/LeumitDB/06-backend/schema-compile-publish/spec]]
- [[ApplicationShell/LeumitDB/06-backend/avatica-server/spec]]
- [[ApplicationShell/LeumitDB/06-backend/calcite-runtime/spec]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/virtual-databases-layout]]
- [[ApplicationShell/LeumitDB/05-frontend/shell-contribution-ui-descriptions]]
- [[ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract]]
- [[ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts]]
- [[ApplicationShell/LeumitDB/04-contracts/function-packs]]
- [[ApplicationShell/LeumitDB/05-frontend/activity-layouts/function-packs-layout]]
- [[ApplicationShell/LeumitDB/06-backend/function-packs/spec]]
