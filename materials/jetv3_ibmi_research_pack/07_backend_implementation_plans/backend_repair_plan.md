# Backend Repair Plan — IBM i Professionalization

## Expected outcome

The backend exposes IBM i-native metadata and text conversion as explicit, testable services. The frontend no longer has to infer IBM i meaning from generic table/column DTOs.

## Implement

1. Create `ibmi-domain` DTOs:
   - `IbmiLibrary`
   - `IbmiObjectRef`
   - `IbmiNativeFile`
   - `IbmiMember`
   - `IbmiRecordFormat`
   - `IbmiField`
   - `IbmiAccessPath`
   - `IbmiTextMetadata`

2. Create `IbmiConnectionProfile`:
   - host, user reference, secure flag
   - JDBC naming mode
   - library list/current library
   - CCSID/bidi policy
   - timeout/pooling properties

3. Add `IbmiConnectionDiagnosticsService`:
   - sign-on probe
   - JDBC probe
   - QSYS2 probe
   - command-call probe
   - record-level access probe
   - CCSID decode probe

4. Add `Qsys2CatalogService` using the SQL files in `04_qsys2_sql`.

5. Add `Jt400RecordFormatService`:
   - retrieve runtime `RecordFormat`
   - map JT400 field converter classes to native field DTOs
   - mark metadata limitations where JTOpen does not expose headings/aliases/reference info

6. Add `IbmiTextCodecService`:
   - preserve raw bytes
   - decode by declared/effective CCSID
   - expose alternate decode candidates
   - treat CCSID 65535 as binary/unknown unless user overrides
   - support Hebrew 424/62211 profiles

7. Add API endpoints:
   - `GET /api/ibmi/connections/{id}/diagnostics`
   - `GET /api/ibmi/catalog/libraries`
   - `GET /api/ibmi/catalog/libraries/{library}/files`
   - `GET /api/ibmi/catalog/libraries/{library}/files/{file}/members`
   - `GET /api/ibmi/catalog/libraries/{library}/files/{file}/record-formats`
   - `GET /api/ibmi/catalog/.../fields`
   - `POST /api/ibmi/text/decode-probe`

## Prove outcome

- Unit tests map QSYS2 rows into domain DTOs with PF/LF/member/record-format facts intact.
- Integration tests can run against mocked JDBC result sets and mocked JT400 services.
- Hebrew decode tests include CCSID 424, 62211, and 65535 branches.
- API snapshots show native terms, not generic-only table/column vocabulary.
