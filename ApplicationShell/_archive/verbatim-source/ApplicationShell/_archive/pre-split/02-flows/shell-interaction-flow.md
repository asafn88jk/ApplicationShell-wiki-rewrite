# Shell Interaction Flow

## Purpose

Show how user input moves through shell UI, state, commands, and backend calls.

```mermaid
sequenceDiagram
  actor User
  participant UI as Shell component
  participant Runtime as Workbench runtime
  participant Store as Shell store
  participant Query as Server state
  participant Bus as Event bus
  participant Backend as Backend API

  User->>UI: click / type / select
  UI->>Runtime: command / selection / activity request
  Runtime->>Store: update shell state when needed
  Runtime->>Bus: emit shell event when needed
  UI->>Backend: typed service call when data needed
  Backend-->>Query: return data / result
  Query-->>UI: refresh subscribed view
```

## Rules

- UI state changes stay local when they only affect layout or focus.
- Backend calls happen through typed client functions, not raw calls inside components.
- Events announce something happened. They do not replace normal data loading.
- Components render from props, shell store, and server-state hooks.
