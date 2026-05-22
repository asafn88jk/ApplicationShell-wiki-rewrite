# Frontend OpenAPI source

This directory is the future home for the LeumitDB frontend-facing OpenAPI
source contract, expected at:

```text
contracts/frontend-api/api/openapi.yaml
```

No OpenAPI file is committed in packet C01 because no generator/stale-output
check is committed. Use `../source/frontend-api.contract.ts` as the truthful
source contract for frontend API adapter typing in this slice.
