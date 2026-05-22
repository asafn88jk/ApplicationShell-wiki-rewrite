# IBM i connection UI and runtime root cause report — 2026-05-21

## Incident

The Connections activity showed a dense, malformed editor and failed a PUB400 connection while a classic JETv3 sidecar connection works manually.

## Root cause found from local code and source comparison

1. **Default schema was incorrectly made mandatory in three places.**
   - Frontend create/edit validation required `defaultSchema`.
   - Backend API body advice required and non-blank-validated `defaultSchema`.
   - Backend profile service rejected blank/default-null schema.

2. **The runtime URL always forced the schema path segment.**
   - The implementation always built `jdbc:as400://{host}:{port}/{defaultSchema}`.
   - With the screenshot values, the attempted URL shape was effectively `jdbc:as400://pub400.com:8471/ASAFN881`.
   - The classic JETv3 sidecar does not force the user through this UI requirement; its sidecar URL builder is in `/Users/anahum/git/jet/sidecar/java/sidecar/src/main/java/com/jtsidecar/ibmi/config/SidecarConfig.java` and builds `jdbc:as400://host/catalog` from sidecar config/defaulting rather than a mandatory frontend field.

3. **The UI hid the effective JDBC URL and collapsed useful diagnostics.**
   - The user saw only “Check host, TLS, and network.”
   - The screen did not show exactly which URL and schema path were being used, making the false mandatory schema invisible.

4. **The selected-profile UI did not implement the explicit wireframe.**
   - Missing editable `Name *` field.
   - Save was outside the required toolbar order.
   - Fields were compressed into one grid row instead of the `Profile` fieldset/stack.
   - TLS help text and effective port behavior were not concrete.

## Corrections applied

- Default schema is optional end-to-end.
- Blank default schema now produces `jdbc:as400://host:port` with no trailing slash/path.
- Non-blank default schema still produces `jdbc:as400://host:port/schema`.
- Effective JDBC URL is shown in the selected profile editor, operation dialog facts, and connection log.
- Failure logs now include the effective JDBC URL and a sanitized root-cause diagnostic.
- Selected profile editor now follows the explicit wireframe: `Connection profile: NAME`, toolbar `[Save] [Test] [Connect] [Disconnect] [Delete]`, `Profile` fieldset, concrete labels/controls, TLS port text, and clear-password control.
- Profile `name` can now be updated because the wireframe contains an editable `Name *` control.

## Acceptance checks executed

- `pnpm --filter @leumitdb/frontend test -- --run src/clients/leumitdb/contributions/connections/connectionsContribution.test.tsx src/clients/leumitdb/app/ProductShell.test.tsx src/App.test.tsx`
- `pnpm run typecheck`
- `pnpm run contracts:check`
- `pnpm run lint`
- `pnpm run check:dev-env`
- `pnpm --filter @leumitdb/frontend build`
- `mvn -f backend/pom.xml -Dtest=Jt400RuntimeConnectionTesterTest,IbmiConnectionProfileApiTest,RuntimeConnectionApiTest test`
- `mvn -f backend/pom.xml test`
- `mvn -f backend/pom.xml -Dtest=RuntimeConnectionApiTest test` (7 tests after adding failure-URL/log assertion)

## Files changed for correction

- `backend/src/main/java/com/leumitdb/ibmi/jdbc/IbmiJdbcUrlBuilder.java`
- `backend/src/main/java/com/leumitdb/ibmi/runtime/Jt400RuntimeConnectionTester.java`
- `backend/src/main/java/com/leumitdb/ibmi/runtime/RuntimeConnectionService.java`
- `backend/src/main/java/com/leumitdb/ibmi/runtime/RuntimeConnectionCheckOutput.java`
- `backend/src/main/java/com/leumitdb/ibmi/runtime/ConnectionCheckResult.java`
- `backend/src/main/java/com/leumitdb/ibmi/metadata/Jt400MetadataConnectionFactory.java`
- `backend/src/main/java/com/leumitdb/ibmi/profile/IbmiConnectionProfile.java`
- `backend/src/main/java/com/leumitdb/ibmi/profile/IbmiConnectionProfileService.java`
- `backend/src/main/java/com/leumitdb/ibmi/profile/dto/UpdateConnectionProfileRequest.java`
- `backend/src/main/java/com/leumitdb/api/connections/ConnectionProfileContractRequestBodyAdvice.java`
- `backend/src/main/resources/db/migration/V007__optional_connection_default_schema.sql`
- `frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx`
- `frontend/src/clients/leumitdb/api/connectionProfiles.ts`
- `frontend/src/clients/leumitdb/contributions/connections/index.tsx`
- `frontend/src/styles.css`
- `contracts/frontend-api/source/frontend-api.contract.ts`
- `frontend/src/generated/contracts/leumitdb/index.ts`
- frontend and backend tests listed in git diff.
