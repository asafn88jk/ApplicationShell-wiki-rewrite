# 13 — Implementation Slices for JETv3

## Slice 0 — Capability snapshot

Goal: store an immutable snapshot of QSYS2 services and connection naming mode for each IBM i profile.

Files to create/modify:

```text
backend/ibmi/src/main/java/com/jet/v3/ibmi/model/IbmiServiceCapabilitySnapshot.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/model/IbmiConnectionNamingProfile.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/api/IbmiCapabilityController.java
backend/ibmi/src/test/java/com/jet/v3/ibmi/IbmiCapabilitySnapshotTest.java
```

Acceptance:
- Query `QSYS2.SERVICES_INFO`.
- Capture `naming`, `libraries`, default schema.
- Persist JSON under IBM i context storage.
- Reject import if naming mode is unknown.

## Slice 1 — QSYS2 discovery reader

Goal: implement QSYS2 object/file/field discovery with provenance.

Files:

```text
backend/ibmi/src/main/java/com/jet/v3/ibmi/l0/Qsys2CatalogReader.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/l0/Qsys2CatalogQueries.java
backend/ibmi/src/test/resources/ibmi/qsys2/*.json
```

Acceptance:
- Reads SYSTABLES, SYSFILES, SYSCOLUMNS2, SYSKEYCST, SYSREFCST, SYSINDEXES, SYSKEYS, SYSMEMBERSTAT.
- Emits raw facts with `sourceSurface`.
- Does not emit L1 definitions.

## Slice 2 — QDBRTVFD/JT400 field truth adapter

Goal: import record-format/field facts with DDS fidelity.

Files:

```text
backend/ibmi/src/main/java/com/jet/v3/ibmi/l0/DdsRecordFormatReader.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/l0/Jt400RecordFormatReader.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/l0/L0FieldFact.java
backend/ibmi/src/test/java/com/jet/v3/ibmi/l0/DdsRecordFormatReaderTest.java
```

Acceptance:
- Preserves DDS type, length, scale, CCSID, text/headings, ordinal.
- Emits mismatches against QSYS2 as reconciliation warnings.
- Does not expose JT400 classes to frontend DTOs.

## Slice 3 — L0 snapshot reconciler

Goal: combine QSYS2 and QDBRTVFD facts without collapse.

Files:

```text
backend/ibmi/src/main/java/com/jet/v3/ibmi/l0/L0MetadataReconciler.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/model/L0MetadataSnapshot.java
backend/ibmi/src/test/java/com/jet/v3/ibmi/l0/L0MetadataReconcilerTest.java
```

Acceptance:
- DDS type and SQL type are separate fields.
- System name and SQL name are separate fields.
- LF/JLF/MFLF classification survives.
- Reconciliation report stored with snapshot.

## Slice 4 — Relationship proposal engine

Goal: import declared SQL relationships as facts and DDS/naming relationships as proposals.

Files:

```text
backend/ibmi/src/main/java/com/jet/v3/ibmi/l0/IbmiRelationshipFact.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/l0/IbmiRelationshipProposal.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/l0/IbmiRelationshipProposalEngine.java
```

Acceptance:
- SQL PK/FK facts come from catalog constraints.
- LF/naming/sample RI matches are proposals.
- JDBC metadata output uses only facts or user-accepted overlays.

## Slice 5 — CCSID/bidi probe

Goal: expose conversion risks before text-heavy L1 work.

Files:

```text
backend/ibmi/src/main/java/com/jet/v3/ibmi/text/IbmiTextProbeService.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/text/IbmiTextProbeResult.java
apps/web/src/features/ibmi/text/IbmiTextProbePanel.tsx
```

Acceptance:
- Stores CCSID, raw hex sample, decoded Unicode code points, display preview.
- Marks Hebrew CCSID 424 as bidi-sensitive.
- UI uses `dir=auto` and exposes raw/decoded tabs.

## Slice 6 — Calcite emitted schema

Goal: emit Calcite raw and L1 schemas from saved truth.

Files:

```text
backend/ibmi/src/main/java/com/jet/v3/ibmi/calcite/IbmiCalciteSchemaEmitter.java
backend/ibmi/src/main/java/com/jet/v3/ibmi/calcite/IbmiCalciteTypeMapper.java
backend/ibmi/src/test/java/com/jet/v3/ibmi/calcite/IbmiCalciteSchemaEmitterTest.java
```

Acceptance:
- Every Calcite table/column has reverse source ref.
- DDS type/SQL type/JT400 type/L1 semantic shape remain separate.
- Emitted schema does not mutate L0 or L1 truth.
