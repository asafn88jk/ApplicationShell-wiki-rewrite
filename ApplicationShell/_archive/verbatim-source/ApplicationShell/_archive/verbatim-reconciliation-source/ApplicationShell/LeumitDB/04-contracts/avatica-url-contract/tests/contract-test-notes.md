
# Avatica URL Contract Test Notes

- Parser extracts `virtualDatabaseId=claims` and `connectionProfileName=PROD` from `/avatica/claims/PROD`.
- Authentication uses `avatica_user`/`avatica_password` as LeumitDB credentials, preferably supplied as JDBC properties or tool fields.
- Wrong LeumitDB password rejects before any IBM i connection attempt.
- Published virtual database check runs before query execution.
- Same profile name for two users resolves by authenticated LeumitDB user.
- URL builder must not include IBM i username/password and should not put `avatica_password` into canonical copied URLs.

## Traceability

- TEST-avatica-url-parse-valid-claims-prod: Parse `examples/valid/claims-prod.url.txt` and compare with `examples/valid/claims-prod-parts.json`. Covers REQ-avatica-url-path-selects-vdb-and-profile, REQ-avatica-url-fixed-basic-protobuf, REQ-avatica-url-prefer-property-credentials, and AC-avatica-url-valid-claims-prod.
- TEST-avatica-url-reject-invalid-examples: Reject missing profile path segment and IBM i credential URL examples. Covers REQ-avatica-url-owned-profile-required, REQ-avatica-url-leumitdb-credentials, REQ-avatica-url-no-ibmi-credentials, AC-avatica-url-missing-profile-rejected, and AC-avatica-url-ibmi-credential-example-rejected.
- TEST-avatica-url-authenticated-profile-resolution: Verify wrong LeumitDB password rejects before IBM i access and same profile names resolve by authenticated LeumitDB user. Covers REQ-avatica-url-reject-before-ibmi-on-bad-login, REQ-avatica-url-owned-profile-required, and AC-avatica-url-owned-profile-resolution.
- TEST-avatica-url-password-in-url-demoted: Inspect generated examples and copy text to confirm canonical URLs omit `avatica_password` and any all-in-one URL is labeled discouraged scrubbed fixture only. Covers REQ-avatica-url-prefer-property-credentials and AC-avatica-url-password-in-url-demoted.
