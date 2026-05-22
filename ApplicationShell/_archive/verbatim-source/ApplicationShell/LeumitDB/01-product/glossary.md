---
id: leumitdb-glossary
status: draft
kind: glossary
owner: LeumitDB
implementationDeps: []
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/_archive/pre-split/01-product/glossary]]"
---

# Glossary

## Users And Connections

- LeumitDB user: local application user with username/password.
- Admin user: LeumitDB user with `admin=true`; can manage LeumitDB users.
- IBM i user: username/password used by backend to connect to IBM i.
- IBM i connection profile: per-LeumitDB-user profile containing host, default schema, TLS flag, IBM i username, and encrypted IBM i password.
- Active runtime connection: current user's selected IBM i connection profile for metadata import and refresh.
- Connect: verify direct JT400/JDBC access for a profile and mark it active for the current LeumitDB user.

## Metadata Catalog

- Global metadata set: shared metadata pool containing every imported object added through Metadata Catalog.
- Metadata set: named organizational collection of input SQL names and references to imported objects in the global metadata set.
- Input SQL name: user-entered `LIB.FILE` name stored on a metadata set.
- Schema namespace: optional one-level UI container on a named metadata set, used to group imported objects.
- Imported object: object stored in the global metadata set after import/classification.
- Imported table: displayable table produced by import/classification.
- Imported view: displayable view produced by import/classification.
- Key tuple: ordered key columns attached to an imported table.
- FK relationship: manually authored or proposed foreign-key relationship added on top of refreshed IBM i metadata.

## Virtual Databases

- Virtual database: authored model compiled into a served SQL database surface.
- Schema: namespace inside a virtual database.
- SQL object: table, view, or related SQL-visible object in the authored virtual database model.
- Relationship set: authored relationships shown through graph editor surface.
- Field mapping set: authored field mappings shown through table editor surface.
- Compiled schema: generated Calcite schema output.
- Published virtual database: compiled virtual database available through Avatica.

## Runtime

- Spring management API: `/api/leumitdb/**` endpoints used by frontend.
- Avatica endpoint: JDBC endpoint at `/avatica/{virtualDatabaseId}/{connectionProfileName}`.
- Avatica login: LeumitDB username/password used by external JDBC clients.
- Avatica route: virtual database id plus connection profile name parsed from JDBC endpoint path.
- Server instance: managed Avatica server process inside the LeumitDB backend.
- Saved state: manual saved copy of LeumitDB authoring data.
