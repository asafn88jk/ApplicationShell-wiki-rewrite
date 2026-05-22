# Frontend Repair Plan — IBM i Workbench UI

## Expected outcome

The IBM i workbench speaks native IBM i terminology, renders Hebrew safely, and exposes professional metadata depth without overwhelming the user.

## Implement

1. Replace catalog tree labels:
   - root: `Systems`
   - child: `Libraries`
   - file badges: `PF`, `LF`, `TABLE`, `VIEW`, `ALIAS`, `INDEX`
   - member child nodes under files where available
   - record format child nodes under files/members

2. Replace file header card:
   - library / system name
   - object name / SQL name
   - object type
   - member count
   - record format name
   - format level ID
   - based-on files
   - keyed access path
   - program-described warning
   - CCSID summary

3. Replace field grid columns:
   - Field
   - SQL column
   - Text/description
   - Native type
   - SQL/Calcite type
   - Length
   - Precision
   - Scale
   - CCSID
   - Nullable
   - Key/access markers

4. Add field inspector drawer:
   - Overview
   - Native bytes/decode
   - DDS/QSYS2 facts
   - Calcite projection
   - Provenance

5. Add Hebrew/RTL controls:
   - display direction: auto / RTL / LTR
   - decode profile selector
   - raw hex preview
   - alternate CCSID previews

6. Add connection diagnostics page:
   - sign-on
   - JDBC
   - QSYS2
   - command call
   - record-level access
   - text decode

## Prove outcome

- Screenshot tests verify PF/LF/member/record-format badges.
- RTL tests verify Hebrew strings are not visually corrupted by default LTR rendering.
- UI tests verify diagnostics show per-capability errors.
- Field grid test verifies native type and SQL/Calcite type are both visible.
