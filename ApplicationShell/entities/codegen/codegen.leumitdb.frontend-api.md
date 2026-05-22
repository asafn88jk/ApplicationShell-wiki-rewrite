---
id: codegen.leumitdb.frontend-api
kind: codegen
owner: LeumitDB
status: implementation-proven
proofStatus: implementation-proven
source:
- implementations/leumitdb/contracts/frontend-api/source/frontend-api.contract.ts
generator:
- implementations/leumitdb/contracts/frontend-api/scripts/generate-frontend-contracts.mjs
generatedTargets:
- implementations/leumitdb/frontend/src/generated/contracts/leumitdb/index.ts
consumers:
- implementations/leumitdb/frontend/src/clients/leumitdb/api/auth.ts
- implementations/leumitdb/frontend/src/clients/leumitdb/api/client-boundary.test.ts
- implementations/leumitdb/frontend/src/clients/leumitdb/api/connectionProfiles.ts
- implementations/leumitdb/frontend/src/clients/leumitdb/api/metadataCatalog.ts
- implementations/leumitdb/frontend/src/clients/leumitdb/api/users.ts
- implementations/leumitdb/frontend/src/clients/leumitdb/api/virtualDatabases.ts
- implementations/leumitdb/frontend/src/clients/leumitdb/app/App.tsx
- implementations/leumitdb/frontend/src/clients/leumitdb/app/LoginScreen.tsx
guardrails:
- '[[guardrail.generated-contracts-fresh]]'
- '[[guardrail.frontend-api-adapter-exceptions]]'
sourceMaterial:
- '[[_archive/verbatim-source/ApplicationShell/LeumitDB/04-contracts/frontend-api/requirements]]'
---

# LeumitDB Frontend API Codegen

## Chain

Source artifact → generator → generated artifact → consumer → freshness guardrail.

## Source artifact

- `implementations/leumitdb/contracts/frontend-api/source/frontend-api.contract.ts`

## Generator

- `implementations/leumitdb/contracts/frontend-api/scripts/generate-frontend-contracts.mjs`

## Generated targets

- `implementations/leumitdb/frontend/src/generated/contracts/leumitdb/index.ts`

## Consumers

- `implementations/leumitdb/frontend/src/clients/leumitdb/api/auth.ts`
- `implementations/leumitdb/frontend/src/clients/leumitdb/api/client-boundary.test.ts`
- `implementations/leumitdb/frontend/src/clients/leumitdb/api/connectionProfiles.ts`
- `implementations/leumitdb/frontend/src/clients/leumitdb/api/metadataCatalog.ts`
- `implementations/leumitdb/frontend/src/clients/leumitdb/api/users.ts`
- `implementations/leumitdb/frontend/src/clients/leumitdb/api/virtualDatabases.ts`
- `implementations/leumitdb/frontend/src/clients/leumitdb/app/App.tsx`
- `implementations/leumitdb/frontend/src/clients/leumitdb/app/LoginScreen.tsx`

## Guardrails

- [[guardrail.generated-contracts-fresh]]
- [[guardrail.frontend-api-adapter-exceptions]]

## Classification note

All five codegen-chain parts are present: source contract, generator script, generated target, consumers, and freshness guardrail.
