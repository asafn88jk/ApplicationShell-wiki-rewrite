# End-to-End Authoring User Flows

## Flow 1: create user IBM i connection

1. User opens **Connections** activity.
2. User creates a connection profile.
3. UI sends host, port/TLS, IBM i username, encrypted secret reference, naming mode, library list, CCSID profile.
4. Backend stores the profile under `owner_user_id`.
5. Backend enforces display-name uniqueness per user.
6. Backend assigns immutable `connection_profile_uuid`.
7. Diagnostics run sign-on, JDBC, QSYS2, command call, record-format probe, text decode probe.
8. Explorer shows the profile under **My IBM i Connections**.

## Flow 2: browse connection

1. User selects a connection profile.
2. Backend resolves profile by UUID and owner.
3. Backend opens IBM i services using the user's credential.
4. Explorer shows Libraries, files, members, record formats, fields, access paths.
5. Editor shows diagnostics, details, field grid, raw/native facts, and SQL-facing facts.

## Flow 3: create user L0 Catalog

1. User opens **Catalogs** activity.
2. User selects **New Catalog from connection**.
3. User selects one of their connection UUIDs.
4. User selects libraries/files.
5. Backend imports IBM i facts into a draft L0 Catalog version.
6. Backend generates L0 SQL DDL view.
7. Backend validates field signatures, access paths, relationship overlay, and type mappings.
8. User publishes the L0 version.
9. L0 Catalog appears under `Catalogs / <user display name> / <catalog name>`.
10. Other users can use and clone it.

## Flow 4: clone public L0 Catalog

1. User selects public L0 Catalog.
2. User clicks **Clone**.
3. Backend creates a new L0 Catalog owned by the user.
4. New clone starts at version `1`.
5. Clone remains public for use.
6. Clone is privately modifiable by the clone owner/admin.

## Flow 5: admin edit default L0 Catalog

1. Admin opens `Catalogs / Default`.
2. Admin imports or edits L0 definitions.
3. Backend creates a new default L0 draft version.
4. Backend validates downstream VDB impact.
5. Admin publishes version.
6. Existing VDBs remain pinned to their earlier L0 versions.

## Flow 6: create VDB from explicit L0 version

1. User opens **Calcite** activity.
2. User clicks **New VDB**.
3. User sets VDB name and use visibility: private or public.
4. User selects explicit L0 Catalog version.
5. User selects published function-pack versions.
6. Backend creates VDB draft version.
7. UI creates DDL editors for L1/L2/L3.
8. User writes `CREATE VIEW` mappings.
9. Backend validates draft by building a temporary Calcite runtime.
10. User tests draft execution against their own selected connection.
11. User applies draft.
12. Backend creates active VDB version and starts/restarts running runtime.

## Flow 7: run public VDB

1. User opens **Calcite / Other Visible VDBs**.
2. User selects public VDB.
3. UI prompts for binding each source slot to one of the user's IBM i connection UUIDs.
4. Backend validates compatibility between chosen connection and pinned L0 versions.
5. Runtime starts or reuses an active user-bound runtime.
6. User executes SQL through UI or Avatica.
7. Existing Avatica sessions remain pinned to one active VDB version.

## Flow 8: upgrade VDB to a new L0 version

1. VDB owner opens VDB draft.
2. UI shows available newer L0 versions.
3. User selects target version.
4. Backend builds compatibility report.
5. Backend validates all dependent L1/L2/L3 views.
6. Upgrade is accepted only when all dependencies remain valid.
7. User applies new VDB version.

## Flow 9: admin publish function-pack version

1. Admin opens **Function Packs** under Calcite.
2. Admin edits Java source in CodeMirror.
3. Backend compiles with bounded classpath.
4. Backend extracts function manifest.
5. Backend runs function tests.
6. Backend validates dependent candidate VDBs only when selected for upgrade.
7. Admin publishes function-pack version.
8. Existing VDBs stay pinned to prior function-pack versions.
