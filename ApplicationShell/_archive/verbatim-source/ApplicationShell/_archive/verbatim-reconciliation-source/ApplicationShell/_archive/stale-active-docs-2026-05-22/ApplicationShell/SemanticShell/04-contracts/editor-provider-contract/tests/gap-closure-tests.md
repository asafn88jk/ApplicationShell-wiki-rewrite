# Editor Provider Contract Gap-Closure Tests

- TEST-editor-provider-gap-pack-classification: `validate-contract-packs.py` passes because `spec.md` declares `contractKind: schema`.
- TEST-editor-provider-gap-requirements: `validate-contract-methodology.py` passes because `requirements.md` exists and is linked from `spec.md`.
- TEST-editor-provider-gap-codegen-targets: `pnpm --dir ApplicationShell/frontend codegen:check` accepts all editor-provider generated target paths under generated roots.
- TEST-editor-provider-gap-invalid-examples: Invalid request/response examples document required correlation failures for completion and diagnostics envelopes.
- TEST-editor-provider-gap-open-gaps: [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/open-gaps.md]] has no active bullet entries after this repair.
