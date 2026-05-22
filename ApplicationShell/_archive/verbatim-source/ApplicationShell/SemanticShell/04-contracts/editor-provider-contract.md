---
id: semantic-shell-editor-provider-contract-index
status: draft
kind: contract
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md
  - ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md
testingDeps:
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/contract-tests.md
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/traceability-tests.md
---

# Editor Provider Contract

SemanticShell editor providers are reusable completion, diagnostic, hover, and editor-operation envelopes shared by CodeMirror-based surfaces and optional modules. Concrete SQL, Java, Calcite, Gauge, and product provider behavior belongs in contribution modules or client backend packs.

The contract pack is [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md]].

## Pack links

- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/requirements.md]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/completion-request.schema.json]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/completion-response.schema.json]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/diagnostics-request.schema.json]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/diagnostics-response.schema.json]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/hover-request.schema.json]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/hover-response.schema.json]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/contract-tests.md]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/traceability-tests.md]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/gap-closure-tests.md]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/codegen/target-files.md]]
- [[ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/open-gaps.md]]

## Boundary

- SemanticShell owns provider envelope shapes, request correlation, stale-response rejection rules, and no-op handling.
- Client backend packs own catalogs, compilation, SQL dialect metadata, Java classpath inspection, Calcite Java-function discovery, and permission-filtered result construction.
- Optional modules register providers through SemanticShell contribution boundaries without moving product model ownership into SemanticShell core.
