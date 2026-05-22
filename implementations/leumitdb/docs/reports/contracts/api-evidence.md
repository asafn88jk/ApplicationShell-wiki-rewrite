# API Contract Evidence

Status: implemented-existing.

This pack is not a fake endpoint bucket anymore. It records the active backend API seam that exists in `backend/src/main/java/com/leumitdb/api/**` and is verified by backend API tests.

## Implementation evidence

- `backend/src/main/java/com/leumitdb/api/README.md`
- `backend/src/test/java/com/leumitdb/api/GeneratedDtoBoundaryTest.java`
- `backend/src/test/java/com/leumitdb/api/catalog/MetadataCatalogApiTest.java`
- `backend/src/test/java/com/leumitdb/api/connections/ConnectionsApiAdapterTest.java`
- `backend/src/test/java/com/leumitdb/vdb/VirtualDatabaseApiTest.java`

## Guardrails

- `mvn -f backend/pom.xml test` verifies controller/adapter behavior.
- `node tools/contract-kernel/validate-frontend-api-adapter-exceptions.mjs` prevents undocumented frontend DTO shadows against generated API symbols.
- `node tools/contract-kernel/validate-contract-packs.mjs` validates this pack manifest and evidence file.

## Scope boundary

The executable API truth is the implementation repo. ApplicationShell frontend/backend roots are not API evidence.
