# API Client Boundary

This directory is the handwritten frontend API adapter root. Runtime code that
wraps transport, auth, retries, React Query integration, or feature-specific API
composition belongs here.

Generated contract output must stay outside this directory under:

```text
frontend/src/generated/contracts/leumitdb/**
```

The current contract generation path emits source-contract declarations under
`frontend/src/generated/contracts/leumitdb/index.ts`. Do not handwrite generated
clients or DTOs in `frontend/src/generated/**`; change the source contract pack
and regenerate instead.

Future split-client generated frontend targets are:

```text
frontend/src/generated/contracts/leumitdb/frontend-api/index.ts
frontend/src/generated/contracts/leumitdb/frontend-api/users-api.ts
frontend/src/generated/contracts/leumitdb/frontend-api/connection-profiles-api.ts
frontend/src/generated/contracts/leumitdb/frontend-api/avatica-url-api.ts
frontend/src/generated/contracts/leumitdb/users/index.ts
frontend/src/generated/contracts/leumitdb/ibmi-connection-profiles/index.ts
frontend/src/generated/contracts/leumitdb/avatica-url-contract/index.ts
```

Manual adapters may import generated declarations after code generation exists,
but generated files must not import handwritten modules from `frontend/src/clients/leumitdb/api`.

## DTO shadow exception manifest

Until the handwritten adapters migrate to imports from
`frontend/src/generated/contracts/leumitdb`, every remaining local DTO shadow in
this directory must be listed in:

```text
contracts/frontend-api/adapter-exception-manifest.json
```

`pnpm run contracts:check` runs
`node tools/contract-kernel/validate-frontend-api-adapter-exceptions.mjs`, which
fails on newly detected undocumented shadows and stale manifest entries. Do not
add new adapter DTO aliases/types without either importing the generated contract
type or documenting the temporary exception with a removal condition.
