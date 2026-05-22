# Frontend API Contract Evidence

Existing frontend API contract pack registered with the Wave 1 Contract Kernel manifest validator.

Verification: `node contracts/frontend-api/scripts/generate-frontend-contracts.mjs --check`.

## Adapter DTO shadow guardrail

The frontend API pack now includes
`contracts/frontend-api/adapter-exception-manifest.json` as a strict cleanup
manifest. The validator scans `frontend/src/clients/leumitdb/api` for local
type/interface names that match frontend API source contract symbols directly or
through the legacy `Backend*`, `*Input`, and `*Credentials` naming conventions.
Detected shadows must be listed with `reason` and `removeWhen`; listed entries
must still point at an existing declaration and known source contract symbol.

Verification commands:

```bash
node --test tools/contract-kernel/validate-frontend-api-adapter-exceptions.test.mjs
pnpm run contracts:frontend-api-adapter-exceptions
pnpm run contracts:check
```

## Cleanup progress — 2026-05-22

- Auth adapter now imports `CurrentUserView` and `LoginRequest` from generated contracts.
- User-management adapter now imports `UserView` from generated contracts.
- Metadata catalog adapter now imports `MetadataSetView`, `CreateMetadataSetRequest`, and `MetadataSetInputRequest` from generated contracts.
- Connection profile adapter now imports generated `ConnectionProfileView`, `CreateConnectionProfileRequest`, and `ActiveRuntimeConnectionView`; the richer operation-progress result remains a documented adapter exception.
- Virtual database adapter now imports generated `VirtualDatabaseSnapshot` and `CreateVirtualDatabaseRequest`.
- Remaining documented adapter DTO shadows: 1, `ConnectionTestResult`, because the backend/frontend operation-progress contract is richer than the generated minimal connection test result.

Latest verification: `pnpm run contracts:frontend-api-adapter-exceptions`
passes with `1 documented shadow(s) detected`.

## Generated operation result migration — 2026-05-22

- Expanded `contracts/frontend-api/source/frontend-api.contract.ts` with generated `ConnectionCheckStatus`, `ConnectionCheckAction`, `ConnectionCheckStep`, `ConnectionCheckLogEntry`, `ConnectionCheckResult`, and `ConnectionTestResult` declarations matching the operation-progress connection result shape.
- `frontend/src/clients/leumitdb/api/connectionProfiles.ts` now re-exports generated connection operation result types instead of declaring local DTO shadows.
- `contracts/frontend-api/adapter-exception-manifest.json` now has zero exceptions; adapter DTO shadow additions fail `contracts:check`.
