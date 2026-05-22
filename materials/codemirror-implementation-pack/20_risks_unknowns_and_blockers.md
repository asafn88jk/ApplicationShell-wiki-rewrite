# Risks, Unknowns, and Blockers

## Blockers before implementation

1. Diagnostics offset encoding must be defined.
   - Required answer: UTF-16 CodeMirror offsets or explicit mapper.

2. SQL context DTO must be locked.
   - Required answer: schemas, relations, columns, functions, relationships, warnings, version.

3. Backend validation endpoint must exist or be mocked with final shape.
   - Required answer: validate request/response schema.

4. Normalized HTML projection contract must be locked.
   - Required answer: normalized HTML, anchors, generated ranges, entity links, sanitizer policy.

5. Bidi metadata shape must be locked.
   - Required answer: direction, isolate ranges, CCSID/decode metadata references.

## Risks

| Risk | Impact | Mitigation |
|---|---|---|
| View remount churn | Performance, lost selection/history | Mount once; reconfigure compartments |
| Offset mismatch | Wrong diagnostics/anchors | Define offset encoding; test all mappings |
| Backend completion latency | Poor UX | local+remote hybrid, debounce, cancel stale |
| Too many completions | Noise | sections, ranking, caps |
| HTML XSS | Security | sanitize; no raw HTML in tooltips |
| Bidi cursor confusion | Data/user trust | fixtures, isolate ranges, direction controls |
| Collaboration premature | Data conflicts | adapter only until authority contract exists |
| LSP overreach | IDE scope creep | read-only/source patch boundary |
| DSL grammar churn | Broken saved docs | grammar versioning and compiler snapshots |
| Theme divergence | UI inconsistency | central token bridge |

## Open questions

- Exact backend route namespace for editor context.
- Whether editor context types are generated from OpenAPI/schema.
- Whether normalized HTML authoring is meant for all users or advanced/debug mode first.
- Where project-level editor preferences persist.
- Whether collaboration sessions are per document, workbench context, or project.
- Whether repository editing is allowed at all or only patch proposals.
