# Bidi / Hebrew / RTL / CCSID Design

## Non-negotiable rule

JETv3 must separate:

```text
raw bytes
declared CCSID
effective CCSID
decode policy
Unicode logical value
visual direction
bidi isolation
editor rendering
```

The editor receives Unicode logical text plus metadata. Raw bytes stay in backend/domain services and field inspectors.

## Metadata shape

```ts
type JetBidiTextMetadata = {
  rawBytesRef?: string
  declaredCcsid?: number
  effectiveCcsid?: number
  candidateCcsids?: number[]
  bidiStringType?: number
  decodePolicy?: "trusted-unicode" | "visual-hebrew-preserve-or-transform" | "binary-unknown" | "manual-override"
  direction?: "auto" | "ltr" | "rtl"
  isolateRanges?: Array<{ from: number; to: number; reason: string }>
}
```

## CodeMirror policy

Use:

- parent/content `dir` or theme attribute for default direction;
- `EditorView.editorAttributes` / `contentAttributes` for direction metadata;
- `perLineTextDirection` only for genuinely mixed direction documents;
- `bidiIsolatedRanges` for syntax/markup/entity spans that need isolation;
- direction-aware commands for custom movement/selection commands.

## Profile defaults

| Profile | Direction default |
|---|---|
| `sql-calcite` | `ltr`, with isolated ranges for Hebrew literals/comments/identifiers |
| `html-normalized` | `auto`, with optional per-line direction |
| `text-generic` | `auto` |
| `gauge-spec` | `auto` |
| `repo-source` | `ltr` |

## SQL Hebrew cases

Test:

```sql
select *
from ASAFN881.CUSTOMERS
where NAME_HE = 'שלום 123 ABC'
```

Must verify:

- stored string is unchanged;
- visual cursor positions remain sane;
- punctuation is not visually corrupted;
- diagnostics/hover offsets still map correctly.

## HTML Hebrew cases

Test:

```html
<p dir="rtl" data-entity-id="person:1">שלום 123 ABC</p>
```

Must verify:

- `dir` attribute is respected in preview;
- CodeMirror direction policy does not rewrite the text node;
- entity anchor decorations do not break bidi ordering.

## CCSID 65535

CCSID 65535 means binary/unknown in JETv3 policy. Do not decode silently. Editor should show placeholder/diagnostic metadata, not guessed text.

## UI controls

Editor status/control surface must expose:

- direction: auto / LTR / RTL;
- show bidi isolates;
- show hidden Unicode controls;
- show raw/decode metadata in inspector when source field exists;
- warning if text was decoded under manual override.

## Required tests

- Hebrew-only.
- Hebrew + numbers.
- Hebrew + Latin.
- Hebrew in SQL string literal.
- Hebrew in HTML text node.
- Hebrew in Gauge step.
- Hebrew in DSL string literal.
- CCSID 65535 binary placeholder.
- Forced LTR/RTL toggles do not mutate editor text.
