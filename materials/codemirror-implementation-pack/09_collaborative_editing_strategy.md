# Collaborative Editing Strategy

## Recommendation

Do not enable true collaboration in Phase 1.

Prepare an adapter boundary now:

```ts
interface CollabAdapter {
  connect(session: EditorSessionDescriptor): Promise<CollabConnection>
  extensions(connection: CollabConnection): Extension[]
  disconnect(): Promise<void>
}
```

Default future implementation: **Yjs**.  
Secondary implementation: **`@codemirror/collab`** central authority.

## Phase model

### Phase 1 — single-user draft/save

- Local editor state.
- Backend save/validate endpoints.
- No remote cursors.
- No concurrent editing contract.

### Phase 2 — shared review session

- Presence/read-only viewers.
- Comments anchored to document ranges.
- Single writer or explicit lock.
- Backend session identity.

### Phase 3 — true collaborative editing

- Yjs document or central authority versions.
- Presence cursors.
- Permissions.
- Comment/review stream separate from document text.
- Snapshot/commit flow into backend canonical artifact.

## Yjs fit

Use Yjs when JETv3 needs:

- remote cursors;
- awareness/presence;
- offline-capable editing;
- provider choice;
- multi-user simultaneous edits;
- CRDT merge semantics.

## `@codemirror/collab` fit

Use CodeMirror collab when JETv3 needs:

- simple central-authority operation ordering;
- deterministic versioned changes;
- server-owned history;
- no offline-first requirement.

## Document authority rule

Collaboration state is not canonical project truth until committed through backend domain APIs.

```text
collab session draft -> backend validate -> review -> commit/save canonical artifact
```

## Comment/review state

Comments should not be inserted into document text.

Store comments as:

```ts
type ReviewComment = {
  commentId: string
  sessionId: string
  documentId: string
  range: { from: number; to: number; revision: string }
  author: string
  body: string
  status: "open" | "resolved"
}
```

## Tests

- Two-client edit propagation.
- Remote cursor display.
- Undo behavior local vs remote.
- Reconnect after disconnect.
- Protected ranges still enforced.
- Commit validates against backend before save.
