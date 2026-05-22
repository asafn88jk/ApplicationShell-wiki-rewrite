# Collaboration Session Contract Sketch

## Session descriptor

```ts
type EditorSessionDescriptor = {
  sessionId: string
  documentId: string
  documentKind: "sql-query" | "normalized-html" | "gauge-spec" | "jet-dsl"
  baseRevision: string
  profileId: string
  permissions: {
    read: boolean
    write: boolean
    comment: boolean
    commit: boolean
  }
}
```

## Adapter interface

```ts
interface CollabAdapter {
  connect(session: EditorSessionDescriptor): Promise<CollabConnection>
  extensions(connection: CollabConnection): Extension[]
  disconnect(connection: CollabConnection): Promise<void>
}
```

## Commit flow

```text
collab live draft
  -> create snapshot
  -> backend validate
  -> produce review diff
  -> commit/save canonical artifact
```

## Review comments

```ts
type ReviewComment = {
  commentId: string
  sessionId: string
  documentId: string
  range: { from: number; to: number; revision: string }
  authorId: string
  body: string
  status: "open" | "resolved"
}
```

## Rules

- Comments are not document text.
- Presence is not persisted truth.
- Collaboration draft is not canonical truth.
- Protected ranges remain protected during collaboration.
