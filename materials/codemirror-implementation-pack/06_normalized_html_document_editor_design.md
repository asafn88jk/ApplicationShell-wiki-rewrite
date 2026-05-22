# Normalized HTML Document Editor Design

## Profile name

`html-normalized`

## Recommendation

Use a **hybrid split surface**:

```text
left/right configurable:
  rendered normalized preview
  CodeMirror normalized HTML editor/projection debugger
```

Do not use CodeMirror as the rendered preview. Do not let rendered DOM become canonical truth.

## Language support

Use `@codemirror/lang-html`.

Enable:

- HTML syntax highlighting.
- tag matching / bracket matching.
- folding.
- close tags / close brackets where safe.
- search/replace.
- lint diagnostics from backend sanitizer/parser.
- anchor decorations.
- protected range filters.

## Document model

Backend owns:

```ts
type NormalizedDocumentProjection = {
  documentId: string
  sourceRevision: string
  normalizedHtml: string
  anchors: EvidenceAnchor[]
  generatedRanges: GeneratedRange[]
  entityLinks: EntityLink[]
  sanitizerPolicyVersion: string
}
```

Editor owns:

```ts
type HtmlEditorDraft = {
  documentId: string
  sourceRevision: string
  draftHtml: string
  editorVersion: number
}
```

## Anchors and semantic annotations

Represent with decorations, not text mutation.

Decoration classes:

- `.jet-anchor`
- `.jet-anchor-selected`
- `.jet-entity-link`
- `.jet-generated-range`
- `.jet-invalid-projection`

Hover actions:

- Open entity.
- Open provenance.
- Show source extraction.
- Promote relation.
- Explain normalized transform.

## Protected/generated ranges

Use both:

1. visual decoration;
2. change filter.

Protected edit rejection must be deterministic:

```text
Attempt to edit protected generated range -> transaction cancelled -> status message -> optional command to "create override patch"
```

Do not silently allow protected range edits.

## Round-trip flow

```text
source document
  -> backend normalization
  -> normalized HTML artifact + anchor map
  -> rendered preview + CodeMirror text surface
  -> draft edits
  -> backend parse/sanitize/anchor reconciliation
  -> diff/review
  -> apply/save as projection patch
```

## Diff/merge

Use `@codemirror/merge` for:

- source normalized HTML vs edited projection;
- current projection vs proposed patch;
- generated anchor drift review.

## Validation

Backend endpoint:

```text
POST /api/entities/documents/{documentId}/normalized-html/validate-draft
```

Response:

- HTML parse errors.
- sanitizer violations.
- anchor drift.
- protected range edits.
- entity link resolution warnings.
- bidi/direction warnings.

## Security

- Never render user-edited HTML unsanitized.
- Preview surface must be sanitized and sandbox-aware.
- Tooltips and completion info must build DOM nodes, not inject raw HTML.

## Tests

- Anchor decorations remap after edits.
- Protected range edits are rejected.
- Sanitizer diagnostics map offsets.
- Hebrew text nodes render with configured direction.
- Entity hover does not mutate document.
- Diff view shows projection patch accurately.
