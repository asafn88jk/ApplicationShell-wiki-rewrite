# 08 — CCSID, Bidi and Hebrew

## Why this matters

Hebrew on IBM i can be stored in EBCDIC CCSID 424. IBM documents that conversion from CCSID 424 to Unicode CCSIDs such as 1200/1208 can produce different character order because of bidirectional string type processing.

This is not merely a font or CSS problem. It affects:
- equality
- search
- sorting
- display
- diffing
- normalized document/entity projections
- autocomplete labels
- user trust in extracted data

## Separation of concerns

| Concern | Stored where | Example |
|---|---|---|
| Raw byte provenance | L0/data sample sidecar | original field bytes |
| Source CCSID | L0 field fact | `424`, `37`, `65535` |
| Conversion path | adapter/read trace | `424 -> 1208` |
| Bidi string type | probe metadata | visual/logical |
| Unicode normalized string | derived read model | NFC/NFKC decision |
| Display direction | frontend/UI | `dir=auto`, `dir=rtl`, bidi isolates |

## JETv3 import contract

For every character/graphic field:

```yaml
text:
  ccsid: 424
  binaryTranslation: false
  bidiSensitive: true
  observedConversion:
    sourceCcsid: 424
    targetCcsid: 1208
    conversionProvider: jt400
  samplePolicy:
    retainRawBytes: true
    retainDecodedText: true
    retainDisplayPreview: true
```

## JDBC/JT400 properties worth exposing in diagnostics

The Toolbox property list includes bidirectional and metadata properties. Connection profiles should allow explicit diagnostic capture of:

- `bidi string type`
- `bidi implicit reordering`
- `bidi numeric ordering`
- `translate binary`
- `extended metadata`
- `metadata source`
- `naming`
- `libraries`

Do not silently tune these in production imports without recording the values.

## UI rules

- Use `dir="auto"` for text cells by default.
- Use Unicode bidi isolates around mixed LTR/RTL fragments in generated labels.
- Show raw source name fields separately from display labels.
- Provide a hex/raw view for suspect text fields.
- Do not normalize away differences before provenance capture.
- Do not compare visual-order strings to logical-order strings without marking conversion state.

## Validation probes

Create a small table or identify a safe existing file with mixed Hebrew + digits + Latin. For each field:

1. Read via SQL/JDBC.
2. Read via JT400 record-level APIs where possible.
3. Record source CCSID.
4. Store raw bytes.
5. Convert with current connection properties.
6. Render in UI with `dir=auto`.
7. Compare order and code points.

## Failure symptoms

| Symptom | Likely cause |
|---|---|
| Hebrew words appear reversed | visual/logical conversion mismatch |
| Digits jump across Hebrew text | bidi numeric ordering |
| Search misses visible text | stored logical order differs from displayed visual order |
| mojibake | wrong CCSID/translation |
| binary fields converted as text | missing `translate binary` handling |
