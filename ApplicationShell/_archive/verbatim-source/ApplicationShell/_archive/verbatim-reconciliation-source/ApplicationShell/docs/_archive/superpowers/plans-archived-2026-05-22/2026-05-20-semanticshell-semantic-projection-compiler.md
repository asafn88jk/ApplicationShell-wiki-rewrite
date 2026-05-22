# SemanticShell Semantic Projection Compiler Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement the generic SemanticShell semantic-source-to-graph projection compiler, ontology-specific authoring shapes, and generated external provider package descriptors.

**Architecture:** Add contribution-based pure TypeScript modules under `ApplicationShell/frontend/src/semantic-shell/semantic-source/`. SemanticShell owns generic source, shape, projection, and package-emission contracts; product ontologies provide data/configuration through registries and documents. No JETv3/product imports or runtime UI coupling are introduced.

**Tech Stack:** TypeScript, Vitest, existing `GraphSurfaceModel` types, existing contribution/export conventions.

---

## Files

- Create: `ApplicationShell/frontend/src/semantic-shell/semantic-source/types.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/semantic-source/OntologyAuthoringShapeRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/semantic-source/SemanticGraphProjectionCompiler.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/semantic-source/ExternalProviderPackageEmitter.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/semantic-source/SemanticGraphProjectionCompiler.test.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/semantic-source/OntologyAuthoringShapeRegistry.test.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/semantic-source/ExternalProviderPackageEmitter.test.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/semantic-source/index.ts`
- Modify: `ApplicationShell/frontend/src/semantic-shell/index.ts`
- Modify: `ApplicationShell/docs/superpowers/plans/2026-05-20-semanticshell-semantic-projection-compiler.md`

## Tasks

### Task 1 — Test semantic-source-to-graph projection

- [x] Write a failing Vitest test proving entities and relationships compile to `GraphSurfaceModel` nodes/edges with graph id/type, renderer, modes, parent areas, handles, commands, and shape-derived labels.
- [x] Run the targeted test and confirm it fails because the compiler module is missing.

### Task 2 — Implement projection compiler

- [x] Add generic semantic source, ontology shape, projection, and provider package types.
- [x] Implement an ontology shape registry with duplicate-id protection and no-op lookup behavior.
- [x] Implement `compileSemanticGraphProjection` with deterministic sorting, shape application, area/handle mapping, relation edge mapping, and command/gesture pass-through.
- [x] Export the new module from SemanticShell.
- [x] Run targeted projection tests and confirm PASS.

### Task 3 — Test and implement ontology-specific authoring shapes

- [x] Write a failing test proving ontology-specific shapes control node labels, node types, style hints, handles, area metadata, and default authoring commands.
- [x] Implement missing registry/compiler behavior until the test passes.

### Task 4 — Test and implement external provider package emission

- [x] Write a failing test proving provider packages are emitted from source documents plus registered ontology shapes and provider declarations.
- [x] Implement `emitExternalProviderPackages` with stable package ids, version, source graph metadata, provider descriptors, ontology shape summaries, and required capability lists.
- [x] Run targeted provider package tests and confirm PASS.

### Task 5 — Full verification and close plan

- [x] Run `pnpm --dir ApplicationShell/frontend test`.
- [x] Run `pnpm --dir ApplicationShell/frontend typecheck`.
- [x] Run `pnpm --dir ApplicationShell/frontend lint`.
- [x] Run `pnpm --dir ApplicationShell/frontend lint:style-boundaries`.
- [x] Run `pnpm --dir ApplicationShell/frontend audit`.
- [x] Run `pnpm --dir ApplicationShell/frontend build`.
- [x] Run `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 300`.
- [x] Run `git diff --check`.
- [x] Mark all completed checkboxes and record evidence.


## Implementation evidence

Implemented on 2026-05-20 using test-first workflow. Targeted semantic-source tests initially failed because the compiler, registry, and emitter modules did not exist. After implementation, targeted and full verification passed.

### Verification log

| Command | Result |
|---|---|
| `pnpm --dir ApplicationShell/frontend test -- semantic-source` | PASS: 31 test files, 75 tests in targeted run including new semantic-source tests. |
| `pnpm --dir ApplicationShell/frontend test` | PASS: 31 test files, 75 tests. |
| `pnpm --dir ApplicationShell/frontend typecheck` | PASS. |
| `pnpm --dir ApplicationShell/frontend lint` | PASS. |
| `pnpm --dir ApplicationShell/frontend lint:style-boundaries` | PASS: 100 source files, 4 valid fixtures, 11 invalid fixtures. |
| `pnpm --dir ApplicationShell/frontend audit` | PASS: no known vulnerabilities. |
| `pnpm --dir ApplicationShell/frontend build` | PASS with existing Vite chunk-size warning. |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 300` | PASS: checked 132 notes. |
| `git diff --check` | PASS. |

### Residual warnings

- The selected source review file `ApplicationShell/docs/qa/greenfield-jetv3-semantic-scope-review.md` exists in `/home/anahum/git/appshell` but is not present in this isolated worktree, so it was not edited in this branch.
- Generated external provider packages are emitted as deterministic in-memory descriptors; no filesystem package writer was added because the approved architecture keeps SemanticShell generic and contribution-based.
- Build retains the pre-existing Vite chunk-size advisory.
