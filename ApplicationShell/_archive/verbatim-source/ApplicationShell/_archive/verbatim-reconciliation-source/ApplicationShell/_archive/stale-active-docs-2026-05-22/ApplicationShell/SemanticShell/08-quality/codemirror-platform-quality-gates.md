---
id: semantic-shell-codemirror-platform-quality-gates
status: draft
kind: quality
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md
  - ApplicationShell/SemanticShell/04-contracts/editor-provider-contract/spec.md
testingDeps:
  - ApplicationShell/frontend/src/semantic-shell/editor-platform
---

# CodeMirror Platform Quality Gates

SemanticShell CodeMirror work is accepted only when these checks are covered by tests, contract docs, or explicit verification output.

## Required checks

- [ ] CodeMirror mounts once and destroys once per surface host lifecycle.
- [ ] Read-only state reconfigures without product code owning the editor instance.
- [ ] Stale completion, diagnostics, and hover responses are ignored by version-aware bridges.
- [ ] Completion providers never leak unauthorized backend symbols.
- [ ] SemanticShell core has no raw product backend calls and no product-specific imports.
- [ ] Hebrew/bidi display policy never mutates stored logical text.
- [ ] Protected ranges reject edits inside semantic anchors unless an explicit privileged command allows the edit.
- [ ] Large document behavior stays within the deterministic no-op/performance budget when providers are absent.
- [ ] Missing completion, diagnostics, hover, profile, and module providers never throw.
- [ ] Optional modules register by contribution API and can be omitted independently.

## Verification commands

```bash
pnpm --dir ApplicationShell/frontend test
pnpm --dir ApplicationShell/frontend typecheck
pnpm --dir ApplicationShell/frontend lint
pnpm --dir ApplicationShell/frontend lint:style-boundaries
pnpm --dir ApplicationShell/frontend audit
python3 ApplicationShell/tools/validate-resource-standard.py --root ApplicationShell/SemanticShell --max-errors 200
git diff --check
```

Any failure must be recorded in the implementation plan with exact command output and classified as in-scope or pre-existing before acceptance can be claimed.


## QA remediation gates — 2026-05-20

- [ ] Completion, diagnostics, and hover stale-response handling is scoped by `documentId + providerId`, not by provider alone.
- [ ] Async provider requests and responses carry and echo `requestId` correlation.
- [ ] Code surface wrapper clicks do not overwrite inner editor selection/range events.
- [ ] `SemanticCodeMirrorHost` wires generic contribution seams without importing optional SQL, Calcite, Java, Gauge, or product modules.
- [ ] Security boundary tests scan actual core/bridge/registry/no-op source files for forbidden product/module imports.
- [ ] Java classpath scanner templates skip unannotated methods and apply permission filtering only to annotated function descriptors.


## QA repair gates — 2026-05-20

- [ ] Diagnostics provider contract includes correlated request and response envelope schemas with required `requestId`.
- [ ] Hover provider contract includes correlated request and response envelope schemas with required `requestId`.
- [ ] CodeMirror host installs `autocompletion` through a generic SemanticShell completion source.
- [ ] CodeMirror host installs `linter` through a generic SemanticShell diagnostics source.
- [ ] CodeMirror host installs `hoverTooltip` through a generic SemanticShell hover source.
- [ ] Host extension tests exercise the same factories installed into CodeMirror state.
