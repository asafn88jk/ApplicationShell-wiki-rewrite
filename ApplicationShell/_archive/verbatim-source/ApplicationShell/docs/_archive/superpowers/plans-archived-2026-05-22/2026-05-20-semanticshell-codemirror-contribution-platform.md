# SemanticShell CodeMirror Contribution Platform Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Build the full CodeMirror implementation-pack architecture as a contribution-based SemanticShell editor platform, with generic frontend core, reusable backend integration packs, no-op-safe extension points, and optional SQL/Calcite/Java/Gauge/HTML/DSL/collaboration modules.

**Architecture:** SemanticShell core owns generic CodeMirror lifecycle, profile/module registration, bridges, no-op fallbacks, theme, accessibility, bidi, protected ranges, cancellation, stale-response handling, and test harnesses. SemanticShell backend packs define integration contracts and backend templates that clients embed in their own backends. Concrete language/domain behavior is delivered by optional SemanticShell modules/plugins; modules are optional at runtime but required in this plan as packaged contribution examples/proofs matching the research packs.

**Tech Stack:** React, TypeScript, Vite/Vitest, CodeMirror 6 packages, Spring Boot Java 21 backend pack templates, Apache Calcite/Avatica integration contracts, JSON Schema contract packs, SemanticShell surface registry.

---

## Source-of-truth packs

- [x] Read CodeMirror implementation pack index: `materials/codemirror-implementation-pack/00_index.md`.
- [x] Read CodeMirror platform architecture: `materials/codemirror-implementation-pack/04_editor_platform_architecture.md`.
- [x] Read CodeMirror SQL/Calcite design: `materials/codemirror-implementation-pack/05_sql_over_calcite_editor_design.md`.
- [x] Read Calcite/Avatica pack index: `materials/calcite-avatica-afsql-implementation-pack/00_index.md`.
- [x] Read Calcite mapping and Avatica sidecar files: `06_l0_l1_to_calcite_mapping.md`, `10_avatica_sidecar_design.md`, `13_phase_plan_for_implementation.md`.
- [x] Confirm local CodeMirror source is available at `/home/anahum/git/codemirror6`.
- [x] Lock architecture stance: generic SemanticShell core + backend packs + optional modules/plugins + deterministic no-op.

## Non-negotiable acceptance boundary

- [x] Every feature area in `materials/codemirror-implementation-pack` has either a generic SemanticShell core implementation, backend pack contract, or optional module/plugin implementation.
- [x] Calcite custom function autocomplete from authored Java functions on the backend classpath is implemented through the Calcite module/backend pack boundary, not hard-coded in SemanticShell core.
- [x] No product-specific LeumitDB truth enters SemanticShell core.
- [x] Missing providers are no-op-safe and never crash the editor surface.
- [x] Backend packs are reusable integration artifacts; clients integrate them into their own backend.
- [x] Optional modules register by contribution API; absence of a module leaves the editor usable through no-op/text-generic fallback.
- [x] All async provider responses include document version/correlation and stale responses are ignored.
- [x] Verification commands pass: frontend tests/typecheck/lint/style-boundaries, backend tests for backend pack templates, contract validators, package audits.

## Parallel lane map

These lanes are designed for parallel execution after Task 0 creates shared contracts/types. Workers must not edit files outside their lane ownership unless a task explicitly says so.

| Lane | Owner role | Write scope | Depends on | Can run in parallel with |
|---|---|---|---|---|
| A — Core frontend platform | frontend worker | `ApplicationShell/frontend/src/semantic-shell/editor-platform/**`, code surface host glue | Task 0 | B, C docs after shared types |
| B — Backend provider packs | backend worker | `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/**`, backend template tests | Task 0 | A, C, D |
| C — Optional module contracts | architect/contract worker | `ApplicationShell/SemanticShell/modules/editor-*/**`, `04-contracts/editor-*` | Task 0 | A, B |
| D — SQL/Calcite/Java provider implementations | fullstack worker | module files and backend pack fixtures only | Tasks 0, B, C contract skeletons | E, F after contract skeletons |
| E — Bidi/HTML/protected ranges | frontend worker | core protected range/bidi + html module | Task 0 | D, F |
| F — Performance/security/a11y/test matrix | QA worker | tests, fixtures, quality docs | all lanes incrementally | all lanes |

## File structure

### Generic SemanticShell frontend core

- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.tsx`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/EditorProfile.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/EditorModule.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/EditorCommand.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/EditorProfileRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/EditorModuleRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/CompletionProviderRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/DiagnosticsProviderRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/HoverProviderRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/CompletionBridge.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/DiagnosticsBridge.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/HoverBridge.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bidi/BidiPolicy.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/protected-ranges/ProtectedRanges.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/theme/EditorTheme.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/noop/noopProviders.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/testing/editorHarness.tsx`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/profiles/text-generic/textGenericProfile.ts`
- Modify: `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx`
- Modify: `ApplicationShell/frontend/src/semantic-shell/surfaces/surfaceTypes.ts`
- Modify: `ApplicationShell/frontend/src/semantic-shell/testing/testIds.ts`
- Modify: `ApplicationShell/frontend/package.json`

### SemanticShell backend packs

- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spec.md`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spring/EditorCompletionController.java.template`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spring/EditorCompletionService.java.template`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spring/EditorDiagnosticsController.java.template`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spring/EditorHoverController.java.template`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/completion-request.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/completion-response.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/diagnostic.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/hover.schema.json`
- Create: examples and tests under `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/**`.

### Optional modules/plugins

- Create: `ApplicationShell/SemanticShell/modules/editor-sql/**`
- Create: `ApplicationShell/SemanticShell/modules/editor-calcite/**`
- Create: `ApplicationShell/SemanticShell/modules/editor-java/**`
- Create: `ApplicationShell/SemanticShell/modules/editor-gauge/**`
- Create: `ApplicationShell/SemanticShell/modules/editor-html-normalized/**`
- Create: `ApplicationShell/SemanticShell/modules/editor-dsl-lezer/**`
- Create: `ApplicationShell/SemanticShell/modules/editor-collaboration/**`
- Create: `ApplicationShell/SemanticShell/modules/editor-repo-source/**`

### Runtime tests and fixtures

- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/**/*.test.ts(x)`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/testing/fixtures/**`
- Create: `ApplicationShell/SemanticShell/modules/**/tests/**`
- Create: `ApplicationShell/SemanticShell/modules/editor-calcite/fixtures/custom-java-functions.json`
- Create: `ApplicationShell/SemanticShell/modules/editor-calcite/fixtures/calcite-sql-context.json`

---

## Task 0: Persist contracts, source mapping, and dependency lock

**Files:**
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/completion-request.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/completion-response.schema.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/examples/valid-completion-request.json`
- Create: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/examples/valid-completion-response.json`
- Create: `ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md`
- Modify: `ApplicationShell/frontend/package.json`

- [x] **Step 0.1: Add CodeMirror dependencies with pinned versions**

Add packages to `ApplicationShell/frontend/package.json` dependencies using exact versions available from local install resolution:

```json
{
  "@codemirror/state": "6.x.x",
  "@codemirror/view": "6.x.x",
  "@codemirror/commands": "6.x.x",
  "@codemirror/language": "6.x.x",
  "@codemirror/autocomplete": "6.x.x",
  "@codemirror/lint": "6.x.x",
  "@codemirror/search": "6.x.x",
  "@codemirror/collab": "6.x.x",
  "@codemirror/merge": "6.x.x",
  "@codemirror/lang-sql": "6.x.x",
  "@codemirror/lang-html": "6.x.x",
  "@codemirror/lang-javascript": "6.x.x",
  "@codemirror/lang-java": "6.x.x"
}
```

Run:

```bash
pnpm --dir ApplicationShell/frontend add @codemirror/state @codemirror/view @codemirror/commands @codemirror/language @codemirror/autocomplete @codemirror/lint @codemirror/search @codemirror/collab @codemirror/merge @codemirror/lang-sql @codemirror/lang-html @codemirror/lang-javascript @codemirror/lang-java
```

Then pin exact installed versions in `package.json` and run:

```bash
pnpm --dir ApplicationShell/frontend install --lockfile-only
pnpm --dir ApplicationShell/frontend audit
```

Expected: lockfile updates, no known vulnerabilities.

- [x] **Step 0.2: Write provider contract schemas**

`completion-request.schema.json` must require:

```json
{
  "documentId": "string",
  "documentVersion": "integer",
  "profileId": "string",
  "providerId": "string",
  "cursorOffset": "integer",
  "text": "string",
  "context": "object"
}
```

`completion-response.schema.json` must require:

```json
{
  "documentVersion": "integer",
  "providerId": "string",
  "from": "integer",
  "options": [
    {
      "label": "string",
      "kind": "keyword|function|table|column|schema|snippet|class|method|step|anchor|text",
      "apply": "string",
      "detail": "string",
      "info": "string",
      "source": "local|backend|calcite|java-classpath|fixture|noop"
    }
  ]
}
```

Acceptance: request/response examples validate and include stale-response fields.

- [x] **Step 0.3: Write platform architecture doc**

Create `codemirror-contribution-platform.md` with sections:

- generic SemanticShell frontend ownership;
- SemanticShell backend pack ownership;
- optional modules/plugins;
- no-op behavior;
- CodeMirror implementation pack coverage table;
- Calcite/Avatica implementation pack coverage table;
- custom Java function autocomplete from backend classpath.

- [x] **Step 0.4: Verify Task 0**

Run:

```bash
pnpm --dir ApplicationShell/frontend install --lockfile-only
pnpm --dir ApplicationShell/frontend audit
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md --max-errors 80
```

Expected: no audit vulnerabilities; resource standard passes or only pre-existing non-strict findings documented.

---

## Task 1: Core types, module/profile registries, and no-op providers

**Files:**
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/EditorProfile.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/EditorModule.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/EditorProfileRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/EditorModuleRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/CompletionProviderRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/noop/noopProviders.ts`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/EditorRegistry.test.ts`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/noop/noopProviders.test.ts`

- [x] **Step 1.1: Write failing registry tests**

Test behavior:

```ts
import { describe, expect, it } from 'vitest'
import { createEditorModuleRegistry } from './EditorModuleRegistry'
import { createEditorProfileRegistry } from './EditorProfileRegistry'
import { createCompletionProviderRegistry } from './CompletionProviderRegistry'

describe('editor registries', () => {
  it('registers modules and profiles without product-specific assumptions', () => {
    const modules = createEditorModuleRegistry()
    modules.register({ id: 'editor-sql', profiles: [{ id: 'sql-calcite', displayName: 'SQL Calcite' }] })
    expect(modules.get('editor-sql')?.profiles[0]?.id).toBe('sql-calcite')
  })

  it('returns no-op completion provider when provider is missing', async () => {
    const registry = createCompletionProviderRegistry()
    const result = await registry.complete('missing.provider', {
      documentId: 'doc-1', documentVersion: 1, profileId: 'text-generic', providerId: 'missing.provider', cursorOffset: 4, text: 'abcd', context: {}, signal: new AbortController().signal,
    })
    expect(result).toMatchObject({ providerId: 'missing.provider', documentVersion: 1, from: 4, options: [] })
  })
})
```

- [x] **Step 1.2: Run RED**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/registries/EditorRegistry.test.ts src/semantic-shell/editor-platform/noop/noopProviders.test.ts
```

Expected: FAIL because files/functions do not exist.

- [x] **Step 1.3: Implement minimal registries and no-op**

Required public API:

```ts
export type EditorCompletionRequest = {
  documentId: string
  documentVersion: number
  profileId: string
  providerId: string
  cursorOffset: number
  text: string
  context: Record<string, unknown>
  signal: AbortSignal
}

export type EditorCompletionOption = {
  label: string
  kind: 'keyword' | 'function' | 'table' | 'column' | 'schema' | 'snippet' | 'class' | 'method' | 'step' | 'anchor' | 'text'
  apply?: string
  detail?: string
  info?: string
  source: 'local' | 'backend' | 'calcite' | 'java-classpath' | 'fixture' | 'noop'
}

export type EditorCompletionResponse = {
  providerId: string
  documentVersion: number
  from: number
  options: EditorCompletionOption[]
  reason?: string
}
```

- [x] **Step 1.4: Run GREEN**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/registries/EditorRegistry.test.ts src/semantic-shell/editor-platform/noop/noopProviders.test.ts
```

Expected: PASS.

---

## Task 2: SemanticCodeMirrorHost lifecycle and text-generic profile

**Files:**
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.tsx`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/profiles/text-generic/textGenericProfile.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/theme/EditorTheme.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/testing/editorHarness.tsx`
- Modify: `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx`
- Modify: `ApplicationShell/frontend/src/semantic-shell/testing/testIds.ts`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx`

- [x] **Step 2.1: Write failing host tests**

Test behavior:

```tsx
it('mounts a CodeMirror editor once and renders text-generic content', () => {
  const onSecondarySelectionChange = vi.fn()
  render(<SemanticCodeMirrorHost surfaceId="note.code" model={{ text: 'hello', profileId: 'text-generic', documentId: 'doc-1', documentVersion: 1 }} readOnly={false} onSecondarySelectionChange={onSecondarySelectionChange} />)
  expect(screen.getByTestId('surface.note.code.editor')).toHaveAttribute('data-profile-id', 'text-generic')
  expect(screen.getByText('hello')).toBeInTheDocument()
})

it('uses no-op providers when no module is registered', async () => {
  const completion = await requestCompletionFromHarness({ providerId: 'missing.provider', text: 'sel', cursorOffset: 3 })
  expect(completion.options).toEqual([])
})
```

- [x] **Step 2.2: Run RED**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx
```

Expected: FAIL because host does not exist.

- [x] **Step 2.3: Implement host**

Host responsibilities from the pack:

- create `EditorView` once;
- destroy once;
- configure compartments for profile, theme, read-only, diagnostics, completion, bidi, and attributes;
- expose `data-testid="surface.<surfaceId>.code.editor"`;
- map selection to `codeRange`;
- never call product backend directly;
- fall back to text-generic/no-op.

- [x] **Step 2.4: Run GREEN**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx
```

Expected: PASS.

---

## Task 3: Completion, diagnostics, hover bridges with stale-response protection

**Files:**
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/CompletionBridge.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/DiagnosticsBridge.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/HoverBridge.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/DiagnosticsProviderRegistry.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/registries/HoverProviderRegistry.ts`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/CompletionBridge.test.ts`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/DiagnosticsBridge.test.ts`

- [x] **Step 3.1: Write failing stale completion tests**

```ts
it('ignores stale backend completion responses', async () => {
  const bridge = createCompletionBridge()
  const slow = bridge.request({ documentVersion: 1, providerId: 'p', text: 'a', cursorOffset: 1 }, () => delayResponse(20, { documentVersion: 1, options: [{ label: 'OLD', kind: 'text', source: 'backend' }] }))
  const fast = bridge.request({ documentVersion: 2, providerId: 'p', text: 'ab', cursorOffset: 2 }, () => delayResponse(1, { documentVersion: 2, options: [{ label: 'NEW', kind: 'text', source: 'backend' }] }))
  await expect(fast).resolves.toMatchObject({ options: [{ label: 'NEW' }] })
  await expect(slow).resolves.toMatchObject({ stale: true })
})
```

- [x] **Step 3.2: Run RED**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/bridges/CompletionBridge.test.ts src/semantic-shell/editor-platform/bridges/DiagnosticsBridge.test.ts
```

Expected: FAIL.

- [x] **Step 3.3: Implement bridges**

Required behavior:

- every request has `documentVersion` and `requestId`;
- abort previous request per provider/document when superseded;
- stale result is ignored and not rendered;
- diagnostics map `from/to/severity/message/source/code` to CodeMirror lint diagnostics;
- hover returns null through no-op.

- [x] **Step 3.4: Run GREEN**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/bridges
```

Expected: PASS.

---

## Task 4: SemanticShell backend provider pack templates

**Files:**
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spec.md`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spring/EditorCompletionController.java.template`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spring/EditorCompletionService.java.template`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spring/EditorDiagnosticsController.java.template`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spring/EditorHoverController.java.template`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/tests/contract-tests.md`

- [x] **Step 4.1: Write backend pack spec**

Spec must state:

- clients copy/integrate templates into their backend;
- provider endpoints are version-aware, cancellable by request id where supported, permission-filtered, and never return unauthorized symbols;
- provider unavailable returns typed unavailable/no-op result;
- backend truth remains client-owned.

- [x] **Step 4.2: Add Spring templates**

Templates must include these interfaces:

```java
public interface EditorCompletionService {
    EditorCompletionResponse complete(EditorCompletionRequest request, EditorProviderPrincipal principal);
}
```

and controller shape:

```java
@PostMapping("/api/semantic-shell/editor/completions/{providerId}")
public EditorCompletionResponse complete(@PathVariable String providerId, @RequestBody EditorCompletionRequest request) {
    return completionService.complete(request.withProviderId(providerId), principal());
}
```

- [x] **Step 4.3: Verify backend pack docs**

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/06-backend/editor-provider-pack --max-errors 120
```

Expected: PASS or documented non-strict findings.

---

## Task 5: SQL module as optional contribution

**Files:**
- Create: `ApplicationShell/SemanticShell/modules/editor-sql/spec.md`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/sql/sqlModule.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/sql/sqlDialectRegistry.ts`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/sql/sqlModule.test.ts`

- [x] **Step 5.1: Write failing dialect tests**

```ts
it('registers SQL dialects without requiring Calcite', () => {
  const registry = createSqlDialectRegistry()
  registry.register({ id: 'ansi', displayName: 'ANSI SQL', keywords: ['select', 'from'] })
  expect(registry.get('ansi')?.keywords).toContain('select')
})
```

- [x] **Step 5.2: Implement SQL module**

Required behavior:

- registers CodeMirror SQL language support;
- registers dialect metadata;
- provides local keyword/snippet completion provider;
- does not know Calcite schemas/functions.

- [x] **Step 5.3: Verify SQL module**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/modules/sql/sqlModule.test.ts
```

Expected: PASS.

---

## Task 6: Calcite module with custom Java function autocomplete from backend classpath

**Files:**
- Create: `ApplicationShell/SemanticShell/modules/editor-calcite/spec.md`
- Create: `ApplicationShell/SemanticShell/modules/editor-calcite/schemas/calcite-sql-context.schema.json`
- Create: `ApplicationShell/SemanticShell/modules/editor-calcite/schemas/calcite-function-catalog.schema.json`
- Create: `ApplicationShell/SemanticShell/modules/editor-calcite/examples/custom-java-functions-completion.json`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/calcite/calciteModule.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/calcite/calciteCompletionProvider.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/calcite/calciteFunctionCatalog.ts`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/calcite/calciteCompletionProvider.test.ts`

- [x] **Step 6.1: Write failing custom Java function autocomplete test**

```ts
it('completes Calcite custom functions discovered from authored Java functions on backend classpath', async () => {
  const provider = createCalciteCompletionProvider({
    functions: [
      {
        sqlName: 'LDB_CLAIM_YEAR',
        className: 'functions.ClaimsFunctions',
        methodName: 'claimYear',
        returnSqlType: 'INTEGER',
        argSqlTypes: ['DATE'],
        deterministic: true,
        origin: 'java-classpath',
        functionPackVersionId: '00000000-0000-4000-8000-000000000101',
      },
    ],
  })
  const result = await provider.complete({ documentId: 'sql-1', documentVersion: 7, profileId: 'sql-calcite', providerId: 'semantic-shell.calcite', cursorOffset: 8, text: 'select L', context: { dialectId: 'calcite' }, signal: new AbortController().signal })
  expect(result.options).toContainEqual(expect.objectContaining({ label: 'LDB_CLAIM_YEAR', kind: 'function', source: 'java-classpath', detail: 'INTEGER LDB_CLAIM_YEAR(DATE)' }))
})
```

- [x] **Step 6.2: Implement function catalog contract**

`calcite-function-catalog.schema.json` must model:

- Calcite built-in functions/operators;
- authored Java functions available on backend classpath;
- published function pack version id;
- class/method source;
- SQL name;
- argument SQL types;
- return SQL type;
- deterministic flag;
- availability/capability flags;
- doc string/snippet/category.

- [x] **Step 6.3: Implement Calcite completion provider**

Required completion sections:

1. alias/current statement;
2. current schema;
3. Calcite resolved;
4. L1/L2 projection;
5. relationship/join hints;
6. entity/Jena labels;
7. functions/operators, including backend classpath Java functions;
8. snippets;
9. keywords.

- [x] **Step 6.4: Verify Calcite module**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/modules/calcite/calciteCompletionProvider.test.ts
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/modules/editor-calcite --max-errors 120
```

Expected: PASS.

---

## Task 7: Java module and backend classpath function catalog pack

**Files:**
- Create: `ApplicationShell/SemanticShell/modules/editor-java/spec.md`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/java-functions/JavaFunctionClasspathScanner.java.template`
- Create: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/java-functions/CalciteFunctionCatalogService.java.template`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/java/javaModule.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/java/javaFunctionCompletionProvider.ts`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/java/javaFunctionCompletionProvider.test.ts`

- [x] **Step 7.1: Write failing Java provider test**

```ts
it('suggests only bounded function-pack Java APIs', async () => {
  const result = await completeJavaFunctionPackSource('public class C { @')
  expect(result.options.map((option) => option.label)).toContain('SemanticFunction')
  expect(result.options.map((option) => option.label)).not.toContain('Runtime.getRuntime')
})
```

- [x] **Step 7.2: Implement Java module**

Required behavior:

- registers `@codemirror/lang-java`;
- provides snippets for approved exported-function annotations/classes;
- maps backend compiler diagnostics to CodeMirror diagnostics;
- does not compile in browser;
- does not expose arbitrary classpath symbols in frontend.

- [x] **Step 7.3: Implement backend pack templates**

Templates must show how clients expose authored Java functions on the backend classpath to Calcite completion:

```java
public interface CalciteFunctionCatalogService {
    List<CalciteFunctionDescriptor> functionsAvailableTo(EditorProviderPrincipal principal, String virtualCatalogId);
}
```

The scanner template must reject non-approved packages/classes and must include permission filtering.

- [x] **Step 7.4: Verify Java module**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/modules/java/javaFunctionCompletionProvider.test.ts
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/modules/editor-java --max-errors 120
```

Expected: PASS.

---

## Task 8: Bidi policy, Hebrew fixtures, protected ranges, normalized HTML module

**Files:**
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bidi/BidiPolicy.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/protected-ranges/ProtectedRanges.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/html-normalized/htmlNormalizedModule.ts`
- Create: `ApplicationShell/SemanticShell/modules/editor-html-normalized/spec.md`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bidi/BidiPolicy.test.ts`
- Test: `ApplicationShell/frontend/src/semantic-shell/editor-platform/protected-ranges/ProtectedRanges.test.ts`

- [x] **Step 8.1: Write failing bidi/protected range tests**

```ts
it('changes visual direction without mutating document value', () => {
  const text = 'select * from לקוחות where id = 1'
  expect(applyBidiPolicy(text, { direction: 'rtl' }).text).toBe(text)
})

it('rejects edits inside protected ranges', () => {
  expect(canApplyEdit({ from: 5, to: 9 }, [{ from: 0, to: 10, reason: 'semantic-anchor' }])).toBe(false)
})
```

- [x] **Step 8.2: Implement policy and module**

Required behavior from pack:

- Unicode logical text remains unchanged;
- CCSID and bidi metadata are display policy, not storage mutation;
- protected semantic anchors cannot be modified without explicit command;
- HTML sanitizer diagnostics map to editor diagnostics.

- [x] **Step 8.3: Verify**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/bidi src/semantic-shell/editor-platform/protected-ranges
```

Expected: PASS.

---

## Task 9: Gauge, DSL/Lezer, repo-source, collaboration modules

**Files:**
- Create: `ApplicationShell/SemanticShell/modules/editor-gauge/spec.md`
- Create: `ApplicationShell/SemanticShell/modules/editor-dsl-lezer/spec.md`
- Create: `ApplicationShell/SemanticShell/modules/editor-repo-source/spec.md`
- Create: `ApplicationShell/SemanticShell/modules/editor-collaboration/spec.md`
- Create frontend module skeletons/tests under `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/{gauge,dsl-lezer,repo-source,collaboration}/`

- [x] **Step 9.1: Write module registration tests**

Each module must register as optional and no-op safe. Absence of backend authority must not enable production collaboration or unrestricted repo LSP.

- [x] **Step 9.2: Implement module skeletons**

Required behavior:

- Gauge: step completion contract and unresolved-step diagnostic shape.
- DSL/Lezer: package layout and minimal projection grammar fixture.
- Repo-source: TypeScript/Java repo-context provider boundary, no generic unrestricted LSP by default.
- Collaboration: Yjs and central-authority adapter interfaces, disabled unless authority contract exists.

- [x] **Step 9.3: Verify modules**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/modules/gauge src/semantic-shell/editor-platform/modules/dsl-lezer src/semantic-shell/editor-platform/modules/repo-source src/semantic-shell/editor-platform/modules/collaboration
```

Expected: PASS.

---

## Task 10: Quality gates, performance budget, security tests, and final docs

**Files:**
- Create: `ApplicationShell/SemanticShell/08-quality/codemirror-platform-quality-gates.md`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/testing/performanceBudget.test.ts`
- Create: `ApplicationShell/frontend/src/semantic-shell/editor-platform/testing/securityBoundary.test.ts`
- Modify: `ApplicationShell/SemanticShell/05-frontend/editor-surface-hosts.md`
- Modify: `ApplicationShell/SemanticShell/04-contracts/code-editor-surface-contract.md`

- [x] **Step 10.1: Add quality gate doc**

Must include pack-required checks:

- mount once/destroy once;
- read-only reconfigure without remount;
- stale completion/diagnostic responses ignored;
- no unauthorized symbol leakage;
- no raw product backend calls in SemanticShell core;
- Hebrew/bidi value immutability;
- protected range edit rejection;
- large document budget;
- no-op providers never throw.

- [x] **Step 10.2: Add performance/security tests**

Performance tests should use deterministic fixtures from `materials/codemirror-implementation-pack/fixtures/**`, not external services.

Security tests must assert:

```ts
expect(semanticShellCoreImports).not.toContain('/leumitdb/')
expect(noopCompletionProvider(...)).resolves.not.toThrow
expect(unauthorizedFunctionCatalog).not.toContain('LDB_ADMIN_ONLY_FUNCTION')
```

- [x] **Step 10.3: Run final verification**

```bash
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend audit
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 200
git diff --check
```

Expected: all pass, or any pre-existing validator findings are documented in the plan status section with exact command output.

---

## Plan status checklist

- [x] Plan created from CodeMirror implementation pack and Calcite/Avatica implementation pack.
- [x] Architecture changed from product-specific implementation to contribution-based SemanticShell platform.
- [x] No-op behavior is explicit and required.
- [x] Calcite custom function autocomplete from authored Java functions on backend classpath is included as Task 6/7 acceptance.
- [x] Task 0 implemented and checked.
- [x] Task 1 implemented and checked.
- [x] Task 2 implemented and checked.
- [x] Task 3 implemented and checked.
- [x] Task 4 implemented and checked.
- [x] Task 5 implemented and checked.
- [x] Task 6 implemented and checked.
- [x] Task 7 implemented and checked.
- [x] Task 8 implemented and checked.
- [x] Task 9 implemented and checked.
- [x] Task 10 implemented and checked.

## Parallel execution protocol

1. Controller starts Task 0 locally because all lanes depend on shared contracts and package decisions.
2. After Task 0 is green, dispatch parallel workers:
   - Worker A: Tasks 1–3 core frontend.
   - Worker B: Task 4 backend provider pack.
   - Worker C: Tasks 5–7 SQL/Calcite/Java modules.
   - Worker D: Tasks 8–9 bidi/html/gauge/dsl/repo/collab modules.
   - Worker E: Task 10 quality gates; starts tests as soon as files exist.
3. Each worker must run its lane tests before returning.
4. Controller integrates, resolves conflicts, runs full verification, then checks the task boxes in this plan.
5. No task is marked checked until its verification command has passed or a documented pre-existing blocker has an explicit follow-up issue.

## Expected final acceptance

- [x] Generic SemanticShell CodeMirror platform replaces the current `<pre><code>` stub for opted-in code surfaces.
- [x] SemanticShell core imports no LeumitDB product code and no Calcite/Java/Gauge module code directly.
- [x] Optional modules can be registered or omitted independently.
- [x] Text-generic profile works with all no-op providers.
- [x] SQL module works without Calcite.
- [x] Calcite module provides schema/table/column/function completion and includes custom Java functions discovered from backend classpath.
- [x] Java module provides bounded authoring completions and compiler diagnostic mapping shape without browser compilation.
- [x] Backend provider pack gives client backends concrete integration templates.
- [x] Bidi/Hebrew policy does not mutate stored text.
- [x] Normalized HTML protected ranges prevent unsafe edits.
- [x] Gauge/DSL/repo/collaboration modules are present as optional contribution modules with safe disabled/no-op defaults.
- [x] Full frontend and contract verification passes.


## Verification evidence — 2026-05-20 implementation

All plan checkboxes above were checked after fresh verification in the isolated worktree `semanticshell-graph-greenfield`.

| Command | Evidence |
|---|---|
| `pnpm --dir ApplicationShell/frontend test` | Passed: 26 files / 61 tests. |
| `pnpm --dir ApplicationShell/frontend typecheck` | Passed with exit code 0. |
| `pnpm --dir ApplicationShell/frontend lint` | Passed with exit code 0. |
| `pnpm --dir ApplicationShell/frontend lint:style-boundaries` | Passed: style-boundaries ok, 95 source files, 4 valid fixtures, 11 invalid fixtures. |
| `pnpm --dir ApplicationShell/frontend audit` | Passed: no known vulnerabilities found. |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 200` | Passed: checked 131 notes. |
| `git diff --check` | Passed with exit code 0. |

Implemented acceptance notes:

- SemanticShell frontend now has a contribution-based CodeMirror platform with lifecycle host, profiles/modules, provider registries, no-op providers, bridges, bidi policy, protected ranges, theme, harnesses, and tests.
- Backend provider packs now include reusable Spring template contracts plus Java-function classpath/catalog templates for client backend integration.
- Optional SQL, Calcite, Java, Gauge, normalized HTML, DSL/Lezer, repo-source, and collaboration modules are present as optional contributions.
- Calcite custom function completion is implemented through backend-published Java classpath descriptors at the optional Calcite/backend pack boundary.
