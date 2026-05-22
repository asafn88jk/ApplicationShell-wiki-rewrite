# Test Matrix

| Area | Test | Tool | Required |
|---|---|---|---|
| Host lifecycle | EditorView created once | Vitest + RTL | Phase 1 |
| Host lifecycle | profile reconfigure keeps selection | Vitest | Phase 1 |
| Theme | light/dark token mapping | RTL/snapshot | Phase 1 |
| Read-only | typing blocked but focus works | RTL | Phase 1 |
| Search | search panel opens and finds | RTL/Playwright | Phase 1 |
| Diagnostics | `setDiagnostics` mapped | Vitest | Phase 1 |
| Diagnostics | stale diagnostics ignored | Vitest | Phase 2 |
| SQL completion | alias columns rank first | Vitest | Phase 2 |
| SQL completion | backend merge no duplicates | Vitest | Phase 2 |
| SQL validation | offsets map exact ranges | Vitest | Phase 2 |
| SQL execution | run disabled by capability | RTL | Phase 2 |
| SQL warnings | CCSID/system name warning shown | RTL | Phase 2 |
| Bidi | RTL toggle does not mutate text | Vitest/RTL | Phase 3 |
| Bidi | mixed Hebrew/Latin fixture | Playwright | Phase 3 |
| Bidi | isolate ranges applied | Vitest | Phase 3 |
| HTML | anchor decorations render | RTL | Phase 4 |
| HTML | protected range edit rejected | Vitest | Phase 4 |
| HTML | sanitizer diagnostic maps range | Vitest | Phase 4 |
| HTML | diff view shows patch | RTL | Phase 4 |
| DSL | parser builds | package test | Phase 5 |
| DSL | AST snapshot | Vitest | Phase 5 |
| DSL | fold blocks | Vitest | Phase 5 |
| Gauge | unresolved step diagnostic | Vitest | Phase 5 |
| Collaboration | two-client propagation | integration spike | Phase 6 |
| Collaboration | awareness cursors | integration spike | Phase 6 |
| LSP | hover sanitized | Vitest | Phase 6 |
| Performance | 1 MB HTML open | Playwright/perf | Phase 4 |
| Performance | 50k column context completion | Vitest/perf | Phase 2 |
| Accessibility | keyboard-only toolbar | Playwright | Phase 1 |
| Accessibility | diagnostics navigation | Playwright | Phase 2 |
| Security | path traversal blocked | backend test | Phase 6 |
| Security | mutating SQL blocked | backend/frontend | Phase 2 |
