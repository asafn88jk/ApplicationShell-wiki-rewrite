# Acceptance Tests and Trace Matrix

## Activity layout acceptance

| Requirement | Test |
|---|---|
| Connections is separate activity | UI renders activity with explorer/editor. |
| Catalogs is separate activity | UI renders L0 authoring activity. |
| Calcite is separate activity | UI renders VDB/runtime activity. |

## Connection acceptance

| Requirement | Test |
|---|---|
| User owns IBM i connections | User cannot see another user's connection. |
| Display name unique per user | Two users can create `PUB400`; one user cannot create duplicate `PUB400`. |
| Runtime uses UUID | Avatica rejects display-name source binding. |

## L0 acceptance

| Requirement | Test |
|---|---|
| Default L0 visible to all | Normal user can list default L0. |
| Default L0 admin authorable | Normal user edit rejected; admin edit accepted. |
| User L0 always public | Created user L0 appears under user directory and is visible to another user. |
| User L0 private modification | Other user edit rejected. |
| L0 clonable | Other user clone creates owned copy. |
| L0 drop admin-only | Owner drop rejected; admin drop accepted. |
| L0 versioned | New publish creates new version; old VDB pin remains unchanged. |

## VDB acceptance

| Requirement | Test |
|---|---|
| VDB public/private use | Public VDB visible to other user; private VDB hidden. |
| VDB private modification | Public VDB edit by non-owner rejected. |
| VDB pins L0 version | Active VDB stores exact L0 version. |
| L0 upgrade gated | Upgrade rejected when L1 view breaks. |
| Draft test execution | UI executes draft query without applying. |
| Apply creates active version | New version is active after apply. |

## Function-pack acceptance

| Requirement | Test |
|---|---|
| Admin authoring only | Non-admin function edit rejected. |
| Usage public | User can call published function in VDB view. |
| Version pinning | New function-pack version does not alter existing active VDB. |
| Hotplug through runtime swap | Apply creates new runtime and new sessions bind to it. |

## Avatica acceptance

| Requirement | Test |
|---|---|
| Active VDB exposed | JDBC connects to `/avatica/vdb/{vdbId}`. |
| Auth required | Anonymous Avatica request rejected. |
| Source binding UUID owned by user | Foreign UUID rejected. |
| Session pinned | Running query remains on old version after apply. |
| New sessions use new active version | Post-apply JDBC connection sees new schema. |

## CodeMirror acceptance

| Requirement | Test |
|---|---|
| SQL autocomplete | L1 editor suggests L0 tables and functions. |
| Java autocomplete | Admin editor suggests bounded classpath symbols. |
| Diagnostics | Backend diagnostics appear inline. |
| Read-only public VDB | Non-owner sees DDL but cannot edit. |
