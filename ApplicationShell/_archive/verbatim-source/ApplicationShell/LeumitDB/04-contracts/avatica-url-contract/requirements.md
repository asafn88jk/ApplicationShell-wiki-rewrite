---
id: leumitdb-avatica-url-contract-requirements
status: draft
kind: contract
owner: LeumitDB
implementationDeps:
  - ApplicationShell/LeumitDB/04-contracts/avatica-url-contract/spec.md
testingDeps: []
sourceMaterial:
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/ai-artifact-intake/requirements]]"
  - "[[_archive/verbatim-reconciliation-source/ApplicationShell/docs/_archive/specs/modules-archived-2026-05-22/automation-workbench/requirements]]"
---

# Avatica URL Contract Requirements

## Requirements

- REQ-avatica-url-path-selects-vdb-and-profile: The Avatica JDBC URL path carries `virtualDatabaseId` and `connectionProfileName` as separate non-empty path segments.
- REQ-avatica-url-published-vdb-required: `virtualDatabaseId` must name a published virtual database before query execution proceeds.
- REQ-avatica-url-owned-profile-required: `connectionProfileName` resolves against the authenticated LeumitDB user, allowing the same profile name to exist for multiple users.
- REQ-avatica-url-leumitdb-credentials: `avatica_user` and `avatica_password` are LeumitDB credentials, not IBM i credentials, whether supplied through separate JDBC properties/tool fields or a discouraged all-in-one URL fixture.
- REQ-avatica-url-prefer-property-credentials: Published examples and generated copy text prefer JDBC `Properties` or tool username/password fields over URLs containing `avatica_password`.
- REQ-avatica-url-reject-before-ibmi-on-bad-login: Wrong LeumitDB credentials reject the Avatica connection before any IBM i connection attempt.
- REQ-avatica-url-no-ibmi-credentials: Avatica URLs and URL-part DTOs do not carry IBM i username or IBM i password; backend IBM i credentials come from the selected owned profile.
- REQ-avatica-url-fixed-basic-protobuf: Accepted URLs use `serialization=protobuf` and `authentication=BASIC`.
- REQ-avatica-url-frontend-runtime-independent: Frontend active runtime connection does not affect Avatica URL routing.

## Acceptance Criteria

- AC-avatica-url-valid-claims-prod: `examples/valid/claims-prod.url.txt` parses to `examples/valid/claims-prod-parts.json` with `claims`, `PROD`, `protobuf`, `BASIC`, and `credentialTransport=jdbcProperties`.
- AC-avatica-url-missing-profile-rejected: `examples/invalid/missing-profile-path-segment.txt` is rejected because the profile path segment is absent.
- AC-avatica-url-ibmi-credential-example-rejected: `examples/invalid/ibmi-credentials-in-url.txt` is rejected because the credential values are IBM i credentials rather than LeumitDB credentials.
- AC-avatica-url-owned-profile-resolution: Two users may use the same profile name, and URL resolution uses the authenticated LeumitDB user to choose the profile.
- AC-avatica-url-password-in-url-demoted: Contract docs and examples label all-in-one URLs with `avatica_password` as discouraged scrubbed fixtures and do not use them as canonical copy examples.
- AC-avatica-url-open-gaps-retained: Driver property precedence, unusual id/name encoding, and exact rejected-connection error code strings remain in `open-gaps.md`.
