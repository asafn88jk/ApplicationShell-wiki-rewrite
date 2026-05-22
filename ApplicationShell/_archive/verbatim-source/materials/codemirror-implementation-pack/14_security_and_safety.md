# Security and Safety

## SQL safety

- SQL editor validates through backend.
- Run disabled unless backend capability allows it.
- Default execution mode is read-only/select-only.
- Mutating statements blocked unless future explicit mode is implemented.
- No raw backend stack traces in diagnostics.
- Validate endpoint must return structured diagnostics.

## HTML safety

- User-edited normalized HTML is never rendered unsanitized.
- Preview uses sanitized backend output.
- Tooltips/completion info use DOM construction, not raw `innerHTML`.
- Protected/generated ranges are enforced by transaction filtering.
- HTML sanitizer policy version is included in save/validate payloads.

## LSP safety

- Future LSP hover/completion content is sanitized.
- Workspace root is backend-enforced.
- No arbitrary file paths.
- No secrets in completion/hover payload.
- No direct repository write from editor.

## Collaboration safety

- Collaboration requires authenticated session.
- Permissions checked server-side.
- Comments/review state stored separately from document text.
- Commit requires backend validation.
- Protected ranges must remain protected in collaborative sessions.

## Bidi/Unicode safety

- Do not insert invisible control characters automatically.
- Direction toggles affect rendering only.
- Store decode policy with values where applicable.
- Expose suspicious bidi/unicode controls through diagnostics or visual markers.

## Tests

- mutating SQL blocked;
- stale diagnostics ignored;
- HTML preview sanitized;
- protected ranges enforced;
- path traversal blocked;
- LSP unsafe HTML sanitized;
- collab unauthorized join blocked;
- bidi hidden controls surfaced.
