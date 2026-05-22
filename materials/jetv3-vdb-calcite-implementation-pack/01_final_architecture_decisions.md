# Final Architecture Decisions

## Decision summary

JETv3 implements three distinct activities:

1. **Connections** — user-owned IBM i connection profiles with explorer and editor.
2. **Catalogs** — L0 authoring and versioning.
3. **Calcite** — VDB authoring, SQL DDL, draft validation, runtime, Avatica.

## Hard choices

### Persisted definitions and disposable runtimes

JETv3 persists definitions. Calcite runtimes are rebuildable.

```text
Persisted VDB definition
  -> replay into Calcite runtime
  -> expose through Avatica
  -> discard and rebuild after restart
```

### L0 Catalogs are public versioned assets

L0 Catalogs are always public for use. L0 modifications are private to owner/admin. L0 deletion is admin-only.

### Default L0 Catalog

The default L0 Catalog is visible to all users and authorable only by admins.

### User-defined L0 Catalogs

User-defined L0 Catalogs are always public, privately modifiable by the owner/admin, clonable by other users, and displayed under a user-named directory in the Catalogs explorer.

### VDBs pin explicit L0 versions

A VDB chooses exact L0 model versions. The VDB can change to a newer L0 version only after validation proves every dependent view remains valid.

### Function packs are versioned admin assets

Function-pack authoring is admin-only. Function-pack usage is public through published versions. VDBs pin function-pack versions.

### Avatica exposes running active VDBs

Avatica does not expose drafts. Avatica routes authenticated users to active running VDB versions and pins sessions to one runtime version.

### IBM i credentials are user-owned

A public VDB never stores another user's IBM i password. Runtime execution resolves a VDB source binding slot to the current user's own connection UUID.

### SQL DDL is the authoring language for L0/L1/L2/L3

JETv3 stores SQL DDL artifacts. Calcite validates and replays them into temporary and active runtimes. L0 uses `CREATE FOREIGN SCHEMA`; derived layers use `CREATE SCHEMA` and `CREATE VIEW`.

### Java functions are admin-authored only

Admin-authored Java function packs compile on the backend with a bounded classpath. Users consume functions in SQL; users do not edit function code.
