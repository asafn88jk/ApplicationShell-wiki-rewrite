# CodeMirror QA Repair Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Repair the remaining QA rejection items after commit `c26cf1d`: diagnostic/hover provider contracts must be correlation-aware, and `SemanticCodeMirrorHost` must install real CodeMirror completion, lint, and hover extensions rather than only harness callbacks.

**Architecture:** Keep SemanticShell generic. Contract packs define provider request/response envelopes with `requestId`, `documentVersion`, and `providerId`; item schemas remain reusable inside those envelopes. The React host installs CodeMirror 6 extensions that call generic provider registries/functions while keeping optional SQL/Calcite/Java modules outside the core host.

**Tech Stack:** React, TypeScript, CodeMirror 6 `@codemirror/autocomplete`, `@codemirror/lint`, `@codemirror/view`, Vitest, JSON Schema, SemanticShell markdown specs.

---

## Rejection scope

- [x] QA-R1: Diagnostic provider contract lacks correlated request/response envelope schemas.
- [x] QA-R2: Hover provider contract lacks correlated request/response envelope schemas.
- [x] QA-R3: `SemanticCodeMirrorHost` completion is harness-level only, not installed through CodeMirror `autocompletion`.
- [x] QA-R4: `SemanticCodeMirrorHost` diagnostics are harness/list-level only, not installed through CodeMirror lint extension.
- [x] QA-R5: `SemanticCodeMirrorHost` hover is harness-level only, not installed through a CodeMirror hover tooltip extension.
- [x] QA-R6: Tests and quality docs must prove extension-level wiring and contract correlation.

---

## Task 0: Persist this repair plan

**Files:**
- Create: `ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-repair.md`

- [x] **Step 0.1: Write the repair plan**

Persist this document with exact scope, tasks, commands, and final acceptance criteria.

- [x] **Step 0.2: Verify plan exists**

```bash
test -f ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-repair.md
grep -n "QA-R1" ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-repair.md
grep -n "Expected final acceptance" ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-repair.md
```

Expected: all commands exit `0`.

---

## Task 1: Add correlated diagnostic and hover provider contracts

**Files:**
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/diagnostics-request.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/diagnostics-response.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/hover-request.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/hover-response.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/examples/valid-diagnostics-request.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/examples/valid-diagnostics-response.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/examples/valid-hover-request.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/examples/valid-hover-response.json`
- Modify: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md`
- Modify: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/tests/contract-tests.md`

- [x] **Step 1.1: Add schemas**

Diagnostics request schema requires:

```json
["documentId", "documentVersion", "requestId", "profileId", "providerId", "text", "context"]
```

Diagnostics response schema requires:

```json
["documentVersion", "requestId", "providerId", "diagnostics"]
```

Hover request schema requires:

```json
["documentId", "documentVersion", "requestId", "profileId", "providerId", "offset", "text", "context"]
```

Hover response schema requires:

```json
["documentVersion", "requestId", "providerId", "hover"]
```

- [x] **Step 1.2: Add examples and spec entries**

Examples must echo the same `requestId` from request to response. The spec must distinguish item schemas from provider envelope schemas.

- [x] **Step 1.3: Verify contract docs**

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/editor-provider-contract --max-errors 120
```

Expected: PASS.

---

## Task 2: Install real CodeMirror provider extensions

**Files:**
- Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.tsx`
- Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx`
- Modify if needed: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/EditorTypes.ts`

- [x] **Step 2.1: Write failing extension-level tests**

Add tests that assert the host reports installed extension seams:

```tsx
expect(screen.getByTestId('surface.note.code.code.editor')).toHaveAttribute('data-completion-extension', 'installed')
expect(screen.getByTestId('surface.note.code.code.editor')).toHaveAttribute('data-lint-extension', 'installed')
expect(screen.getByTestId('surface.note.code.code.editor')).toHaveAttribute('data-hover-extension', 'installed')
```

Add assertions that the provider functions are also reachable through the extension factories, not only through harness callbacks. The host may expose test harness methods named `triggerCodeMirrorCompletion`, `triggerCodeMirrorLint`, and `triggerCodeMirrorHover` that call the same CodeMirror extension source/linter/tooltip factories used in `extensions`.

- [x] **Step 2.2: Run RED**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx
```

Expected before implementation: FAIL because the extension attributes/factory harnesses do not exist.

- [x] **Step 2.3: Implement extensions**

Required implementation:

- import `autocompletion` and `CompletionContext` from `@codemirror/autocomplete`;
- import `linter` from `@codemirror/lint`;
- import `hoverTooltip` from `@codemirror/view`;
- create a completion source returning `{ from, options }` from generic completion provider responses;
- create a lint source returning CodeMirror diagnostics from generic diagnostics providers;
- create a hover tooltip source returning a tooltip DOM node from generic hover providers;
- install these extensions in `EditorState.create({ extensions: [...] })`;
- keep optional modules outside this file.

- [x] **Step 2.4: Run GREEN**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx
```

Expected: PASS.

---

## Task 3: Update quality docs and verify all gates

**Files:**
- Modify: `ApplicationShell/SemanticShell/08-quality/codemirror-platform-quality-gates.md`
- Modify: `ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-repair.md`

- [x] **Step 3.1: Update quality gates**

Add checks for:

- diagnostic and hover request/response correlation envelopes;
- real CodeMirror `autocompletion`, `linter`, and `hoverTooltip` extension installation;
- no optional module imports inside `SemanticCodeMirrorHost`.

- [x] **Step 3.2: Run full verification**

```bash
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend audit
pnpm --dir ApplicationShell/frontend build
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 200
git diff --check
```

Expected: all pass. Build may continue to emit the existing Vite chunk-size warning.

- [x] **Step 3.3: Check all completed boxes and add evidence**

Only after verification passes, check this plan and add a `Verification evidence` table.

---

## Expected final acceptance

- [x] Diagnostic request/response envelope schemas require and echo `requestId`.
- [x] Hover request/response envelope schemas require and echo `requestId`.
- [x] Existing diagnostic and hover item schemas remain available as item contracts.
- [x] `SemanticCodeMirrorHost` installs a real CodeMirror completion source via `autocompletion`.
- [x] `SemanticCodeMirrorHost` installs a real CodeMirror lint source via `linter`.
- [x] `SemanticCodeMirrorHost` installs a real CodeMirror hover source via `hoverTooltip`.
- [x] Tests prove extension-level provider factories are used.
- [x] Security boundary remains clean: no product or optional module imports in the core host.
- [x] Full verification passes.


## Verification evidence — 2026-05-20 repair

All repair checkboxes above were checked after fresh verification.

| Command | Evidence |
|---|---|
| `pnpm --dir ApplicationShell/frontend test` | Passed: 28 files / 71 tests. |
| `pnpm --dir ApplicationShell/frontend typecheck` | Passed with exit code 0. |
| `pnpm --dir ApplicationShell/frontend lint` | Passed with exit code 0. |
| `pnpm --dir ApplicationShell/frontend lint:style-boundaries` | Passed: style-boundaries ok, 95 source files, 4 valid fixtures, 11 invalid fixtures. |
| `pnpm --dir ApplicationShell/frontend audit` | Passed: no known vulnerabilities found. |
| `pnpm --dir ApplicationShell/frontend build` | Passed; Vite emitted the existing chunk-size warning. |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 200` | Passed: checked 131 notes. |
| `git diff --check` | Passed with exit code 0. |

Repair summary:

- Added diagnostics and hover correlated provider envelope schemas plus examples.
- Updated provider contract spec/tests to distinguish item schemas from async provider envelopes.
- Installed CodeMirror `autocompletion`, `linter`, and `hoverTooltip` extensions in `SemanticCodeMirrorHost` using generic SemanticShell provider seams.
- Added extension-level tests through harness methods that invoke the same factories installed in CodeMirror state.
