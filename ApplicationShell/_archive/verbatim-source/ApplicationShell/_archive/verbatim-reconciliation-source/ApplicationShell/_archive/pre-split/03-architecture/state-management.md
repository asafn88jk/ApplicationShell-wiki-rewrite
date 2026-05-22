# State Management

## Purpose

Define where state lives.

## JETv3 Baseline

Current JETv3 uses:

- Zustand for workbench runtime state;
- TanStack Query for server state;
- shell store for in-app navigation state;
- component state for local UI state.

## Selection State

ApplicationShell uses two selection levels.

| Selection | Meaning | Drives |
|---|---|---|
| Primary selection | selected explorer node | editor surface and primary commands |
| Secondary selection | selected item inside editor | secondary side bar |

Changing primary selection clears secondary selection.

## State Buckets

| Bucket | Examples | Owner |
|---|---|---|
| Component state | input text, open menu, hover, temporary field value | component |
| Shell store | active activity, primary selection, secondary selection, layout sizes | frontend shell |
| Server state | loaded resources, command results, diagnostics | query client |
| Saved data | product data, saved settings | backend |

## Rules

- Keep component state local until another surface needs it.
- Use shell store only for cross-shell UI state.
- Use query client for backend data and refresh.
- Do not duplicate server data into shell store.
- Backend changes go through commands or typed service calls.

## Mermaid View

```mermaid
flowchart LR
  Explorer[Explorer tree] --> Primary[Primary selection]
  Primary --> Editor[Editor surface]
  Primary --> Commands[Primary commands]
  Editor --> Secondary[Secondary selection]
  Secondary --> Sidebar[Secondary side bar]
  Query[Server state hooks] --> Editor
  Commands --> Backend[Backend]
  Backend --> Query
```

## SPA Navigation Rule

ApplicationShell is a SPA-internal workbench.

The browser URL does not drive workbench state in v1.

Workbench navigation lives in shell store:

- active activity;
- primary selection;
- secondary selection;
- layout state;
- panel state.

Deep links and URL restore are out of scope until explicitly added.
