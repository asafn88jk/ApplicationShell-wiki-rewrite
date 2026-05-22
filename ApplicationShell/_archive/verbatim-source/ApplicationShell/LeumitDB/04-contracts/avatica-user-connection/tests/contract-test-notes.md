
# Avatica User Connection Test Notes

- Java smoke test can open a JDBC connection against a running embedded Avatica server with published `claims` and profile `PROD`.
- JDBC client field mapping prefers separate LeumitDB username/password properties and treats URL-embedded password examples as discouraged scrubbed fixtures only.
- Bad LeumitDB password fails without opening IBM i.
- Missing owned profile fails even when another user owns a profile with the same name.
- Query execution uses selected profile credentials and not compiled-model credentials.

## Traceability

- TEST-avatica-user-connection-schema-and-examples: Validate `AvaticaJdbcConnection` shape and inspect Java/YAML examples for Avatica driver class, JDBC URL, preferred LeumitDB credential properties, and no IBM i credential fields. Covers REQ-avatica-user-connection-driver, REQ-avatica-user-connection-leumitdb-credentials, REQ-avatica-user-connection-no-ibmi-client-credentials, AC-avatica-user-connection-schema-shape, and AC-avatica-user-connection-examples-map-credentials.
- TEST-avatica-user-connection-login-profile-guards: Verify bad LeumitDB password fails before IBM i access and missing owned profile fails even when another user owns that profile name. Covers REQ-avatica-user-connection-profile-credentials, REQ-avatica-user-connection-disabled-user-blocked, AC-avatica-user-connection-bad-login-no-ibmi, and AC-avatica-user-connection-owned-profile-required.
- TEST-avatica-user-connection-query-routing: Run a JDBC smoke query and assert it uses selected profile credentials rather than compiled-model credentials or frontend active runtime state. Covers REQ-avatica-user-connection-url-selects-runtime-inputs, REQ-avatica-user-connection-frontend-runtime-ignored, and AC-avatica-user-connection-query-uses-profile.
- TEST-avatica-user-connection-password-url-demoted: Inspect Java/YAML examples to confirm preferred samples pass `avatica_password` through properties/tool fields and any URL-with-password sample is labeled discouraged scrubbed fixture with scrubbed sample value only. Covers REQ-avatica-user-connection-prefer-property-credentials and AC-avatica-user-connection-password-url-demoted.
