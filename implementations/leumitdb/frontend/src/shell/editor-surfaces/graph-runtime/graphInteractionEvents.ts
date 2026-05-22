import type { Edge, Node, NodeChange, OnSelectionChangeParams, XYPosition } from '@xyflow/react'
import type { EditorSurfaceChange, EditorSurfaceId, GraphSurfaceEdge, GraphSurfaceNode } from '../types'

export type GraphLayoutNodeChange = {
  id: string
  position: XYPosition
}

export type GraphSelectionChangeValue = {
  edges: Array<{ id: string; payload?: unknown }>
  isEmpty: boolean
  nodes: Array<{ id: string; payload?: unknown }>
  selectedEdgeIds: string[]
  selectedNodeIds: string[]
}

export type GraphCommandNodePayload = Pick<GraphSurfaceNode, 'id' | 'payload'> & {
  label?: string
  position: XYPosition
}

export type GraphCommandEdgePayload = Pick<GraphSurfaceEdge, 'id' | 'payload' | 'source' | 'target'> & {
  label?: string
}

export type GraphRelationshipDraftPayload = {
  cardinality: string
  columnPairs: Array<{ ordinal: number; sourceColumnId: string; targetColumnId: string }>
  kind: string
  sourceObjectId: string
  status: string
  targetObjectId: string
}

export type GraphCommandStateValue = {
  canCreateEdgeFromDraft: boolean
  canResetLayout: boolean
  canSaveLayout: boolean
  edgeDraftCount: number
  hasSelection: boolean
  edges: GraphCommandEdgePayload[]
  isReadOnly: boolean
  layoutDirty: boolean
  nodes: GraphCommandNodePayload[]
  relationshipDraftPayload?: GraphRelationshipDraftPayload
  selectedEdgeIds: string[]
  selectedNodeIds: string[]
}

export function createGraphLayoutChangedEvent(
  surfaceId: EditorSurfaceId,
  changes: NodeChange<Node>[],
  nodesAfterChange: Node[],
): EditorSurfaceChange | null {
  const changedIds = new Set<string>()
  changes.forEach((change) => {
    if (change.type === 'position' && change.position && change.dragging === false) {
      changedIds.add(change.id)
    }
  })

  if (changedIds.size === 0) {
    return null
  }

  const movedNodes = nodesAfterChange
    .filter((node) => changedIds.has(node.id))
    .map<GraphLayoutNodeChange>((node) => ({ id: node.id, position: node.position }))

  if (movedNodes.length === 0) {
    return null
  }

  return {
    kind: 'graph.layoutChanged',
    surfaceId,
    value: { nodes: movedNodes },
  }
}

export function createGraphSelectionChangedEvent(
  surfaceId: EditorSurfaceId,
  selection: OnSelectionChangeParams<Node, Edge>,
): EditorSurfaceChange {
  const nodes = selection.nodes.map((node) => ({ id: node.id, payload: node.data?.originalNode }))
  const edges = selection.edges.map((edge) => ({ id: edge.id, payload: edge.data?.originalEdge }))

  return {
    kind: 'graph.selectionChanged',
    surfaceId,
    value: {
      edges,
      isEmpty: nodes.length === 0 && edges.length === 0,
      nodes,
      selectedEdgeIds: edges.map((edge) => edge.id),
      selectedNodeIds: nodes.map((node) => node.id),
    } satisfies GraphSelectionChangeValue,
  }
}

export function createGraphCommandStateChangedEvent(
  surfaceId: EditorSurfaceId,
  state: GraphCommandStateValue,
): EditorSurfaceChange {
  return {
    kind: 'graph.commandStateChanged',
    surfaceId,
    value: state,
  }
}
