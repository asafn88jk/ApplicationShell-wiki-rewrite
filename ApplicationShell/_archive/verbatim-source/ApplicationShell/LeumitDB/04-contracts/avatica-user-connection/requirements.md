---
id: leumitdb-avatica-user-connection-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/avatica-user-connection/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Avatica User Connection Requirements

## Requirements

- REQ-avatica-user-connection-driver: External JDBC clients use `org.apache.calcite.avatica.remote.Driver`.
- REQ-avatica-user-connection-url-selects-runtime-inputs: The JDBC URL selects the published virtual database id and connection profile name.
- REQ-avatica-user-connection-leumitdb-credentials: JDBC URL credentials or separate JDBC client fields carry LeumitDB username/password only.
- REQ-avatica-user-connection-prefer-property-credentials: User-facing examples prefer separate JDBC properties or tool username/password fields; all-in-one URLs with `avatica_password` are discouraged scrubbed fixtures only.
- REQ-avatica-user-connection-profile-credentials: Backend query execution uses IBM i credentials from the selected profile owned by the authenticated LeumitDB user.
- REQ-avatica-user-connection-no-ibmi-client-credentials: Client helper DTOs do not expose or accept IBM i username/password fields.
- REQ-avatica-user-connection-disabled-user-blocked: Disabled LeumitDB users cannot open Avatica JDBC connections.
- REQ-avatica-user-connection-frontend-runtime-ignored: Frontend active runtime connection is irrelevant for Avatica JDBC query routing.

## Acceptance Criteria

- AC-avatica-user-connection-schema-shape: `AvaticaJdbcConnection` requires the Avatica driver class and `jdbcUrl`, allows optional LeumitDB user/password fields, and rejects additional properties.
- AC-avatica-user-connection-examples-map-credentials: `examples/java/LeumitDbAvaticaClient.java` and `examples/jdbc-tool-fields.yaml` show LeumitDB credentials in separate properties/tool fields as the preferred path and no IBM i credentials.
- AC-avatica-user-connection-password-url-demoted: Any all-in-one URL containing `avatica_password` is labeled discouraged scrubbed fixture only and uses a scrubbed sample value, not a literal password.
- AC-avatica-user-connection-bad-login-no-ibmi: Bad LeumitDB password fails before opening IBM i access.
- AC-avatica-user-connection-owned-profile-required: Missing owned profile fails even when another LeumitDB user owns a profile with the same name.
- AC-avatica-user-connection-query-uses-profile: Query execution uses selected profile credentials and not compiled-model credentials.
- AC-avatica-user-connection-open-gaps-retained: Packaged helper module path, Avatica dependency version, and frontend copy-sample layout remain in `open-gaps.md`.
