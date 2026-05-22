# Saved State Persistence Rules

- Manual saved states cover LeumitDB saved application data.
- They do not include active JDBC client sessions.
- They do not include IBM i external state.
- They do not include hidden automatic revision behavior.
- They must not persist IBM i passwords or Avatica passwords in operation logs, manifests, or export metadata.
- `saveState`, `restoreState`, and `deleteSavedState` are command-runtime operations unless a future explicit CRUD API is specified.

Exact SQL DDL is not specified in this contract pack because the current specs do not declare a storage engine or table shape.
