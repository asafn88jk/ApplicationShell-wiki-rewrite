# Hebrew CCSID and Bidi Policy

## Required policy

JETv3 must not decode IBM i Hebrew as ordinary left-to-right text.

Carry these facts together:

```json
{
  "rawBytes": "...",
  "declaredCcsid": 424,
  "effectiveCcsid": 424,
  "candidateCcsids": [424, 62211],
  "bidiStringType": 4,
  "decodePolicy": "visual-hebrew-preserve-or-transform",
  "unicodeText": "...",
  "direction": "rtl-or-auto"
}
```

## Known problem cases

- CCSID 424 is Hebrew EBCDIC and may be visual/bidirectional-sensitive.
- CCSID 62211 is a Hebrew EBCDIC variant often safer for Unicode conversion paths.
- CCSID 65535 means binary/unknown in practice; do not silently decode.
- UI rendering must separate byte conversion from visual direction handling.

## UI requirements

Field inspector tabs:

1. **Decoded** — selected policy output.
2. **Raw bytes** — hex dump.
3. **Alternates** — 424, 62211, job CCSID, file CCSID.
4. **Bidi** — string type, symmetric swapping, numeral shaping, reordering mode.

Render potentially Hebrew text in an element with explicit `dir="auto"` at minimum, and provide forced LTR/RTL toggles for diagnostics.
