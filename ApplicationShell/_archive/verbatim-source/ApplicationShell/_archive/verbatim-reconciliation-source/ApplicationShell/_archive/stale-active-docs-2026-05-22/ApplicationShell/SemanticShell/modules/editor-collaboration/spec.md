---
id: semantic-shell-editor-collaboration
status: draft
kind: optional-editor-module
owner: SemanticShell
implementationDeps:
  - ApplicationShell/SemanticShell/05-frontend/codemirror-contribution-platform.md
testingDeps:
  - ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/collaboration
---

# Collaboration Optional Module

Owns collaboration adapter contracts for central-coordinator and Yjs-style transports. Runtime collaboration is disabled unless an coordination contract is configured.

## Lane C/D boundary

- The module is optional and registers by contribution API.
- Missing backend providers return deterministic no-op behavior and must not crash the editor surface.
- Client products own permissions, persistence, execution, and product truth.
- SemanticShell core must not import this module directly; products or manifests opt in at runtime.

## Provider shape

Providers accept versioned editor requests and return completion, diagnostic, hover, or context results with source metadata. Async backend responses must include document version/correlation so stale responses can be ignored by core bridges.

## Tests

Frontend behavior is covered by Vitest under `ApplicationShell/frontend/src/semantic-shell/editor-platform/modules/**`. Contract examples for docs remain in this module folder.
