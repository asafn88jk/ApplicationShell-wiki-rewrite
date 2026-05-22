# CodeMirror QA Remediation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [x]`) syntax for tracking.

**Goal:** Remediate the QA code-review findings against commit `d3a4ece` so the SemanticShell CodeMirror contribution platform has safe multi-document async provider behavior, real host/provider wiring, effective security tests, and backend pack templates that do not fail on ordinary Java classes.

**Architecture:** Keep SemanticShell core generic and contribution-based. Async provider bridges use document-scoped request correlation and stale/abort handling; the CodeMirror host consumes generic registries and provider ids from the code surface model while optional modules remain outside core. Backend packs remain templates for client backends and must be safe-by-default.

**Tech Stack:** React, TypeScript, CodeMirror 6, Vitest, Spring Boot Java template packs, JSON Schema provider contracts, SemanticShell markdown specs.

---

## QA review scope and gate findings

- [x] Finding 1: Completion stale-response protection is keyed only by `providerId`; must be keyed by `documentId + providerId` and carry correlation.
- [x] Finding 2: Provider contracts and TypeScript types do not require response correlation; `requestId` must be required for async provider request/response paths.
- [x] Finding 3: Parent `CodeSurfaceHost` click overwrites inner editor selection with `0:0` because click bubbles.
- [x] Finding 4: `SemanticCodeMirrorHost` mounts `basicSetup` only and does not wire completion, diagnostics, hover/profile/theme contribution seams.
- [x] Finding 5: Security boundary test checks hardcoded strings rather than actual source files.
- [x] Finding 6: Java classpath scanner template throws on unannotated methods instead of filtering them out.
- [x] Verification: full frontend tests/typecheck/lint/style-boundaries/audit/build/resource validation/diff check pass.

## File ownership map for subagents

| Lane | Owner | Write scope | Purpose |
|---|---|---|---|
| A | bridge/contracts worker | `ApplicationShell/frontend/src/semantic-shell/editor-platform/{core,bridges,registries,noop}/**`, `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/**` | request correlation, document-scoped stale handling, provider request/response contracts |
| B | host worker | `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.tsx`, `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx`, `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx` | host contribution wiring and click bubbling fix |
| C | security/backend worker | `ApplicationShell/frontend/src/semantic-shell/editor-platform/testing/securityBoundary.test.ts`, `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/java-functions/**`, backend pack ApplicationShell/docs/tests | real source-scan security test and Java scanner filtering |
| D | QA docs worker | `ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-remediation.md`, `ApplicationShell/SemanticShell/08-quality/codemirror-platform-quality-gates.md`, relevant specs only | keep checkboxes/evidence aligned after controller verification |

Workers must not edit outside their assigned scope unless the controller explicitly integrates a shared type change.

---

## Task 0: Persist this QA remediation plan

**Files:**
- Create: `ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-remediation.md`

- [x] **Step 0.1: Write plan from full QA finding set**

Persist this document with explicit file scopes, task checkboxes, tests, verification, and acceptance criteria for all six findings.

- [x] **Step 0.2: Verify plan is persisted**

Run:

```bash
test -f ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-remediation.md
grep -n "Finding 1" ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-remediation.md
grep -n "Expected final acceptance" ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-remediation.md
```

Expected: all commands exit `0`.

---

## Task 1: Document-scoped request correlation and stale/abort handling

**Files:**
- Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/EditorTypes.ts`
- Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/CompletionBridge.ts`
- Create/Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/DiagnosticsBridge.ts`
- Create/Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/HoverBridge.ts`
- Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/CompletionBridge.test.ts`
- Add tests: `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/DiagnosticsBridge.test.ts`, `ApplicationShell/frontend/src/semantic-shell/editor-platform/bridges/HoverBridge.test.ts`
- Modify: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/completion-request.schema.json`
- Modify: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/schemas/completion-response.schema.json`
- Modify: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/examples/valid-completion-request.json`
- Modify: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/examples/valid-completion-response.json`
- Modify: `ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md`

- [x] **Step 1.1: Write failing bridge tests**

Add tests that prove:

```ts
it('does not mark another document stale when the same provider responds later', async () => {
  const bridge = createCompletionBridge()
  const docA = bridge.request({ documentId: 'doc-a', documentVersion: 1, requestId: 'a-1', providerId: 'p', cursorOffset: 1, text: 'a' }, () => delayResponse(20, { providerId: 'p', documentVersion: 1, requestId: 'a-1', options: [{ label: 'A', kind: 'text', source: 'backend' }] }))
  const docB = bridge.request({ documentId: 'doc-b', documentVersion: 2, requestId: 'b-1', providerId: 'p', cursorOffset: 1, text: 'b' }, () => delayResponse(1, { providerId: 'p', documentVersion: 2, requestId: 'b-1', options: [{ label: 'B', kind: 'text', source: 'backend' }] }))
  await expect(docB).resolves.toMatchObject({ options: [{ label: 'B' }] })
  await expect(docA).resolves.toMatchObject({ options: [{ label: 'A' }], stale: undefined })
})

it('marks same-document superseded responses stale by requestId', async () => {
  const bridge = createCompletionBridge()
  const slow = bridge.request({ documentId: 'doc-a', documentVersion: 1, requestId: 'a-1', providerId: 'p', cursorOffset: 1, text: 'a' }, () => delayResponse(20, { providerId: 'p', documentVersion: 1, requestId: 'a-1', options: [{ label: 'OLD', kind: 'text', source: 'backend' }] }))
  const fast = bridge.request({ documentId: 'doc-a', documentVersion: 2, requestId: 'a-2', providerId: 'p', cursorOffset: 2, text: 'ab' }, () => delayResponse(1, { providerId: 'p', documentVersion: 2, requestId: 'a-2', options: [{ label: 'NEW', kind: 'text', source: 'backend' }] }))
  await expect(fast).resolves.toMatchObject({ options: [{ label: 'NEW' }] })
  await expect(slow).resolves.toMatchObject({ stale: true, reason: 'stale-response' })
})
```

Diagnostics and hover tests must prove same document/provider/request correlation and stale handling.

- [x] **Step 1.2: Run RED**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/bridges
```

Expected before implementation: FAIL because `documentId`/`requestId` metadata is not implemented across bridge types.

- [x] **Step 1.3: Implement correlation types and bridges**

Required TypeScript shape:

```ts
export type EditorRequestCorrelation = {
  documentId: string
  documentVersion: number
  requestId: string
  providerId: string
}
```

Required behavior:

- latest request map key is `${documentId}::${providerId}`;
- response is current only when both `requestId` and `documentVersion` match the latest entry for the key;
- stale response returns typed stale/no-op result, not provider data;
- previous `AbortController` for same document/provider is aborted when a new request is issued;
- different documents using the same provider do not affect each other.

- [x] **Step 1.4: Update JSON schemas and examples**

Required contract changes:

- `completion-request.schema.json` required array includes `requestId`.
- `completion-response.schema.json` required array includes `requestId`.
- response schema has `requestId` string property.
- examples include the same `requestId` in request/response.
- spec states all async provider responses must echo the request correlation.

- [x] **Step 1.5: Run GREEN**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/bridges
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/04-contracts/editor-provider-contract --max-errors 120
```

Expected: PASS.

---

## Task 2: Wire CodeMirror host to generic contribution providers and fix click bubbling

**Files:**
- Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.tsx`
- Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx`
- Modify: `ApplicationShell/frontend/src/semantic-shell/surfaces/code/CodeSurfaceHost.tsx`
- Modify if needed: `ApplicationShell/frontend/src/semantic-shell/surfaces/surfaceTypes.ts`

- [x] **Step 2.1: Write failing host integration tests**

Add tests proving:

```tsx
it('does not let the wrapper click overwrite an inner editor code range selection', () => {
  const onSecondarySelectionChange = vi.fn()
  render(<CodeSurfaceHost ... model={{ text: 'hello world', profileId: 'text-generic' }} onSecondarySelectionChange={onSecondarySelectionChange} />)
  fireEvent.click(screen.getByTestId('surface.query.code.code.editor'))
  expect(onSecondarySelectionChange).toHaveBeenLastCalledWith({ kind: 'codeRange', id: '0:0' })
  expect(onSecondarySelectionChange).toHaveBeenCalledTimes(1)
})
```

Add tests proving `SemanticCodeMirrorHost` can consume generic provider registries:

- completion provider registered by id is invoked with `documentId`, `documentVersion`, `requestId`, `providerId`, `text`, `cursorOffset`, `context`;
- diagnostics provider output renders at least one diagnostic marker/list item or is exposed through a test callback;
- host installs `createSemanticEditorTheme()` and profile attributes without importing optional SQL/Java/Calcite modules.

- [x] **Step 2.2: Run RED**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx
```

Expected before implementation: FAIL on wrapper overwrite/provider wiring assertions.

- [x] **Step 2.3: Implement host wiring**

Required host behavior:

- accepts optional `completionRegistry`, `diagnosticsRegistry`, `hoverRegistry`, or provider functions through props for generic tests;
- creates stable request ids using document id/version/provider/counter;
- invokes completion provider through the generic registry on explicit harness trigger or CodeMirror completion source;
- invokes diagnostics provider and exposes diagnostics via CodeMirror lint extension or deterministic `data-testid` diagnostics list;
- includes `createSemanticEditorTheme()` in extensions;
- does not import optional module paths under `editor-platform/modules/**`.

Required click fix:

```tsx
onClick={(event) => {
  if (event.target !== event.currentTarget) return
  props.onSecondarySelectionChange({ kind: 'codeRange', id: '0:0' })
}}
```

or remove the outer click if existing surface tests are updated to click the inner editor.

- [x] **Step 2.4: Run GREEN**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/core/SemanticCodeMirrorHost.test.tsx src/semantic-shell/surfaces/EditorSurfaceHost.test.tsx
```

Expected: PASS.

---

## Task 3: Replace fake security boundary test and fix Java scanner template

**Files:**
- Modify: `ApplicationShell/frontend/src/semantic-shell/editor-platform/testing/securityBoundary.test.ts`
- Modify: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/java-functions/JavaFunctionClasspathScanner.java.template`
- Modify: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/tests/contract-tests.md`
- Modify: `ApplicationShell/SemanticShell/06-backend/editor-provider-pack/spec.md`

- [x] **Step 3.1: Write failing security/source-scan test**

Replace hardcoded import list with a real file scan using Node APIs. If `@types/node` is not configured, avoid Node typing by using `vi` or declare minimal globals; preferred is adding `@types/node` only if project conventions support it.

Test behavior:

```ts
const files = sourceFiles('src/semantic-shell/editor-platform', ['core', 'bridges', 'registries', 'noop'])
const source = files.map((file) => readFileSync(file, 'utf8')).join('\n')
expect(source).not.toContain('/leumitdb/')
expect(source).not.toContain('LeumitDB')
expect(source).not.toContain('../modules/')
```

- [x] **Step 3.2: Write scanner template regression evidence**

Update ApplicationShell/docs/tests to state mixed Java classes with annotated and unannotated methods are accepted; unannotated methods are skipped, not fatal.

- [x] **Step 3.3: Run RED**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/testing/securityBoundary.test.ts
```

Expected before implementation: FAIL if the hardcoded test remains or if Node typings/source scan are not implemented.

- [x] **Step 3.4: Implement source scan and scanner filtering**

Required scanner behavior:

```java
.flatMap(type -> java.util.Arrays.stream(type.getDeclaredMethods())
        .filter(method -> method.isAnnotationPresent(SemanticFunction.class))
        .map(method -> descriptor(type, method)))
```

Do not throw for unannotated methods encountered by the stream.

- [x] **Step 3.5: Run GREEN**

```bash
pnpm --dir ApplicationShell/frontend test -- src/semantic-shell/editor-platform/testing/securityBoundary.test.ts
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell/06-backend/editor-provider-pack --max-errors 120
```

Expected: PASS.

---

## Task 4: Plan/docs checklist updates and quality gate reconciliation

**Files:**
- Modify: `ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-remediation.md`
- Modify: `ApplicationShell/SemanticShell/08-quality/codemirror-platform-quality-gates.md`
- Modify if needed: `ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md`

- [x] **Step 4.1: Update quality gate doc**

Add explicit checks for:

- document/provider-scoped stale response protection;
- required `requestId` echo in async provider responses;
- actual source-scan security tests;
- wrapper click does not overwrite inner editor selection;
- Java classpath scanner skips unannotated methods.

- [x] **Step 4.2: Keep checkboxes unchecked until verification**

Do not mark final acceptance boxes until controller has run all verification commands.

- [x] **Step 4.3: Validate docs**

```bash
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 200
git diff --check
```

Expected: PASS.

---

## Task 5: Final verification and commit

**Files:**
- Modify: `ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-remediation.md`

- [x] **Step 5.1: Run full verification**

```bash
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend audit
pnpm --dir ApplicationShell/frontend build
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 200
git diff --check
git status --short
```

Expected: all pass. `build` may emit existing Vite chunk-size warning; record it if present.

- [x] **Step 5.2: Check all completed boxes and add evidence table**

Add a `Verification evidence` section with exact command outputs summarized.

- [x] **Step 5.3: Commit remediation**

```bash
git add ApplicationShell/docs/superpowers/plans/2026-05-20-codemirror-qa-remediation.md ApplicationShell/SemanticShell ApplicationShell/frontend
git commit -m "fix(semantic-shell): remediate codemirror qa findings"
```

Expected: commit succeeds on `feat/semanticshell-graph-greenfield`.

---

## Expected final acceptance

- [x] Completion bridge is document/provider scoped and correlation-aware.
- [x] Diagnostics and hover bridges have typed stale/correlation handling or explicit no-op-safe current-result semantics with tests.
- [x] Provider request/response schemas require `requestId` where async stale protection depends on it.
- [x] TypeScript editor request/response types include `requestId`.
- [x] Code surface wrapper click cannot overwrite inner editor range selection.
- [x] `SemanticCodeMirrorHost` wires generic contribution seams for completion/diagnostics/theme/profile without importing optional modules.
- [x] Security boundary test scans actual SemanticShell core source files.
- [x] Java scanner template skips unannotated methods and keeps permission filtering.
- [x] Quality gate docs mention all fixed QA findings.
- [x] Full verification passes and remediation is committed.


## Verification evidence — 2026-05-20 remediation

All remediation checkboxes above were checked after subagent implementation and controller verification.

| Command | Evidence |
|---|---|
| `pnpm --dir ApplicationShell/frontend test` | Passed: 28 files / 70 tests. |
| `pnpm --dir ApplicationShell/frontend typecheck` | Passed with exit code 0. |
| `pnpm --dir ApplicationShell/frontend lint` | Passed with exit code 0. |
| `pnpm --dir ApplicationShell/frontend lint:style-boundaries` | Passed: style-boundaries ok, 95 source files, 4 valid fixtures, 11 invalid fixtures. |
| `pnpm --dir ApplicationShell/frontend audit` | Passed: no known vulnerabilities found. |
| `pnpm --dir ApplicationShell/frontend build` | Passed; Vite emitted existing chunk-size warning for a >500 kB bundle. |
| `python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 200` | Passed: checked 131 notes. |
| `git diff --check` | Passed with exit code 0. |

Subagent execution summary:

- Worker A remediated request correlation, document/provider-scoped stale handling, diagnostics/hover bridge stale handling, and provider contract schemas/examples.
- Worker B remediated CodeMirror host generic provider seams, diagnostics exposure, theme marker, and click bubbling overwrite.
- Worker C remediated real source-scan security boundary tests and Java classpath scanner filtering for unannotated methods.
- Controller integrated `requestId` into optional module tests/providers, no-op provider, editor harness, and performance budget request fixtures so the strict correlation type is consistently enforced.
