import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import {
  Background,
  Controls,
  ReactFlow,
  addEdge,
  applyEdgeChanges,
  applyNodeChanges,
  type Connection,
  type Edge,
  type EdgeChange,
  type Node,
  type NodeChange,
  type OnSelectionChangeParams,
} from '@xyflow/react'
import '@xyflow/react/dist/style.css'
import { Button } from '../ui'
import { SurfaceHostShell } from './SurfaceHostShell'
import type {
  EditorSurfaceChange,
  EditorSurfaceHostComponentProps,
  EditorSurfaceSecondarySelection,
  GraphSurfaceEdge,
  GraphSurfaceModel,
  GraphSurfaceNode,
} from './types'
import {
  createGraphCommandStateChangedEvent,
  createGraphLayoutChangedEvent,
  createGraphSelectionChangedEvent,
  type GraphCommandStateValue,
} from './graph-runtime/graphInteractionEvents'
import { mapGraphtoolProjectionToReactFlow } from './graph-runtime/graphtool/graphtoolProjectionAdapter'

export function GraphSurfaceHost({
  definition,
  onChange,
  onCommand,
  onSecondarySelect,
}: EditorSurfaceHostComponentProps<GraphSurfaceModel>) {
  const model = definition.model
  const [commandState, setCommandState] = useState<GraphCommandStateValue | null>(null)
  const graphDefinition = useMemo(
    () => ({
      ...definition,
      actions: (definition.actions ?? []).map((action) => {
        if (!commandState) {
          return action
        }
        if (action.id === 'commands.ibmi.graph.saveLayout') {
          return {
            ...action,
            disabled: !commandState.canSaveLayout,
            disabledReason: commandState.canSaveLayout ? undefined : 'Move a graph node before saving layout.',
            payload: graphCommandPayload(model, commandState),
          }
        }
        if (action.id === 'commands.ibmi.graph.resetLayout') {
          return {
            ...action,
            disabled: !commandState.canResetLayout,
            disabledReason: commandState.canResetLayout ? undefined : 'No graph layout changes are pending.',
            payload: graphCommandPayload(model, commandState),
          }
        }
        if (action.id === 'commands.ibmi.relationship.create') {
          const canCreateRelationship = commandState.canCreateEdgeFromDraft && commandState.relationshipDraftPayload !== undefined

          return {
            ...action,
            disabled: !canCreateRelationship,
            disabledReason: canCreateRelationship
              ? undefined
              : 'Relationship creation requires graph nodes with source/target object ids and column-pair metadata.',
            payload: commandState.relationshipDraftPayload,
          }
        }
        if (action.id.startsWith('commands.ibmi.graph.')) {
          return { ...action, payload: graphCommandPayload(model, commandState) }
        }
        return action
      }),
    }),
    [commandState, definition, model],
  )
  const handleChange = useCallback(
    (change: EditorSurfaceChange) => {
      if (change.kind === 'graph.commandStateChanged') {
        setCommandState(change.value as GraphCommandStateValue)
      }
      onChange?.(change)
    },
    [onChange],
  )

  return (
    <SurfaceHostShell definition={graphDefinition} onCommand={onCommand}>
      <div className="editorSurfaceGraph" data-testid="graph-surface">
        {model.adapter ? (
          model.adapter.renderCanvas({
            edges: model.edges,
            nodes: model.nodes,
            onSelect: (selection) => {
              onSecondarySelect?.(selection)
              handleChange({
                kind: 'graph.selectionChanged',
                surfaceId: definition.id,
                value: selection
                  ? {
                      edges: selection.kind === 'graph.edge' ? [{ id: selection.id, payload: selection.payload }] : [],
                      isEmpty: false,
                      nodes: selection.kind === 'graph.node' ? [{ id: selection.id, payload: selection.payload }] : [],
                      selectedEdgeIds: selection.kind === 'graph.edge' ? [selection.id] : [],
                      selectedNodeIds: selection.kind === 'graph.node' ? [selection.id] : [],
                    }
                  : { edges: [], isEmpty: true, nodes: [], selectedEdgeIds: [], selectedNodeIds: [] },
              })
            },
          })
        ) : (
          <DefaultGraphCanvas definition={definition} model={model} onChange={handleChange} onSecondarySelect={onSecondarySelect} />
        )}
      </div>
    </SurfaceHostShell>
  )
}

export function graphCommandPayload(model: GraphSurfaceModel, commandState: GraphCommandStateValue): Record<string, unknown> {
  return {
    ...(model.commandPayload ?? {}),
    edges: commandState.edges,
    layout: { dirty: commandState.layoutDirty, nodes: commandState.nodes.map((node) => ({ id: node.id, position: node.position })) },
    nodes: commandState.nodes,
    selection: {
      selectedEdgeIds: commandState.selectedEdgeIds,
      selectedNodeIds: commandState.selectedNodeIds,
    },
  }
}

function DefaultGraphCanvas({
  definition,
  model,
  onChange,
  onSecondarySelect,
}: Pick<EditorSurfaceHostComponentProps<GraphSurfaceModel>, 'definition' | 'onChange' | 'onSecondarySelect'> & {
  model: GraphSurfaceModel
}) {
  const projected = useMemo(() => mapGraphtoolProjectionToReactFlow(model), [model])
  const [nodes, setNodes] = useState(projected.nodes)
  const [edges, setEdges] = useState(projected.edges)
  const nodesRef = useRef(projected.nodes)
  const edgesRef = useRef(projected.edges)
  const selectionRef = useRef<Pick<GraphCommandStateValue, 'selectedEdgeIds' | 'selectedNodeIds'>>({
    selectedEdgeIds: [],
    selectedNodeIds: [],
  })
  const layoutDirtyRef = useRef(false)
  const edgeDraftCountRef = useRef(0)
  const edgeDraftSequenceRef = useRef(0)
  const isReadOnly = definition.isReadOnly === true

  useEffect(() => {
    nodesRef.current = projected.nodes
    edgesRef.current = projected.edges
    layoutDirtyRef.current = false
    edgeDraftCountRef.current = 0
    edgeDraftSequenceRef.current = 0
    selectionRef.current = { selectedEdgeIds: [], selectedNodeIds: [] }
    setNodes(projected.nodes)
    setEdges(projected.edges)
  }, [projected])

  const commandState = useCallback(
    (overrides: Partial<GraphCommandStateValue> = {}): GraphCommandStateValue => {
      const selectedNodeIds = overrides.selectedNodeIds ?? selectionRef.current.selectedNodeIds
      const selectedEdgeIds = overrides.selectedEdgeIds ?? selectionRef.current.selectedEdgeIds
      const layoutDirty = overrides.layoutDirty ?? layoutDirtyRef.current
      const edgeDraftCount = overrides.edgeDraftCount ?? edgeDraftCountRef.current
      const hasSelection = selectedNodeIds.length > 0 || selectedEdgeIds.length > 0

      const nextState: GraphCommandStateValue = {
        canCreateEdgeFromDraft: !isReadOnly && edgeDraftCount > 0,
        canResetLayout: !isReadOnly && layoutDirty,
        canSaveLayout: !isReadOnly && layoutDirty,
        edgeDraftCount,
        edges: serializeGraphEdges(edgesRef.current),
        hasSelection,
        isReadOnly,
        layoutDirty,
        nodes: serializeGraphNodes(nodesRef.current),
        selectedEdgeIds,
        selectedNodeIds,
        ...overrides,
      }

      nextState.canCreateEdgeFromDraft = nextState.canCreateEdgeFromDraft && nextState.relationshipDraftPayload !== undefined
      return nextState
    },
    [isReadOnly],
  )

  const emitChange = useCallback(
    (change: EditorSurfaceChange | null) => {
      if (change) {
        onChange?.(change)
      }
    },
    [onChange],
  )

  const emitCommandState = useCallback(
    (overrides: Partial<GraphCommandStateValue> = {}) => {
      emitChange(createGraphCommandStateChangedEvent(definition.id, commandState(overrides)))
    },
    [commandState, definition.id, emitChange],
  )

  useEffect(() => {
    emitCommandState()
  }, [emitCommandState])

  const handleNodesChange = useCallback(
    (changes: NodeChange<Node>[]) => {
      const nextNodes = applyNodeChanges(changes, nodesRef.current)
      nodesRef.current = nextNodes
      setNodes(nextNodes)

      const layoutChangedEvent = isReadOnly ? null : createGraphLayoutChangedEvent(definition.id, changes, nextNodes)
      if (layoutChangedEvent) {
        layoutDirtyRef.current = true
        emitChange(layoutChangedEvent)
        emitCommandState({ layoutDirty: true })
      }
    },
    [definition.id, emitChange, emitCommandState, isReadOnly],
  )

  const handleEdgesChange = useCallback((changes: EdgeChange<Edge>[]) => {
    const nextEdges = applyEdgeChanges(changes, edgesRef.current)
    edgesRef.current = nextEdges
    setEdges(nextEdges)
  }, [])

  const handleConnect = useCallback(
    (connection: Connection) => {
      if (isReadOnly) {
        return
      }

      const draftId = `graph-edge-draft-${++edgeDraftSequenceRef.current}`
      const relationshipDraftPayload = relationshipDraftPayloadForConnection(connection, nodesRef.current)
      const draftEdge: Edge = {
        ...connection,
        id: draftId,
        data: {
          draft: true,
          originalEdge: {
            id: draftId,
            source: connection.source,
            sourceHandle: connection.sourceHandle,
            target: connection.target,
            targetHandle: connection.targetHandle,
          },
        },
        label: 'Draft relationship',
      }
      const nextEdges = addEdge(draftEdge, edgesRef.current)
      edgesRef.current = nextEdges
      setEdges(nextEdges)
      edgeDraftCountRef.current += 1

      emitChange({
        kind: 'graph.edgeDraftCreated',
        surfaceId: definition.id,
        value: {
          edge: draftEdge.data?.originalEdge,
          edgeId: draftId,
          source: connection.source,
          sourceHandle: connection.sourceHandle,
          target: connection.target,
          targetHandle: connection.targetHandle,
        },
      })
      emitCommandState({
        edgeDraftCount: edgeDraftCountRef.current,
        edges: serializeGraphEdges(nextEdges),
        relationshipDraftPayload,
      })
    },
    [definition.id, emitChange, emitCommandState, isReadOnly],
  )

  const handleSelectionChange = useCallback(
    (selection: OnSelectionChangeParams<Node, Edge>) => {
      const selectionEvent = createGraphSelectionChangedEvent(definition.id, selection)
      const value = selectionEvent.value as { selectedEdgeIds: string[]; selectedNodeIds: string[] }
      selectionRef.current = {
        selectedEdgeIds: value.selectedEdgeIds,
        selectedNodeIds: value.selectedNodeIds,
      }
      emitChange(selectionEvent)
      emitCommandState(selectionRef.current)
    },
    [definition.id, emitChange, emitCommandState],
  )

  const handleNodeSelect = useCallback(
    (node: Node) => {
      const selection = toNodeSelection(node)
      onSecondarySelect?.(selection)
      emitChange({
        kind: 'graph.selectionChanged',
        surfaceId: definition.id,
        value: {
          edges: [],
          isEmpty: false,
          nodes: [{ id: selection.id, payload: selection.payload }],
          selectedEdgeIds: [],
          selectedNodeIds: [selection.id],
        },
      })
      selectionRef.current = { selectedEdgeIds: [], selectedNodeIds: [selection.id] }
      emitCommandState(selectionRef.current)
    },
    [definition.id, emitChange, emitCommandState, onSecondarySelect],
  )

  const handleEdgeSelect = useCallback(
    (edge: Edge) => {
      const selection = toEdgeSelection(edge)
      onSecondarySelect?.(selection)
      emitChange({
        kind: 'graph.selectionChanged',
        surfaceId: definition.id,
        value: {
          edges: [{ id: selection.id, payload: selection.payload }],
          isEmpty: false,
          nodes: [],
          selectedEdgeIds: [selection.id],
          selectedNodeIds: [],
        },
      })
      selectionRef.current = { selectedEdgeIds: [selection.id], selectedNodeIds: [] }
      emitCommandState(selectionRef.current)
    },
    [definition.id, emitChange, emitCommandState, onSecondarySelect],
  )

  if (nodes.length === 0) {
    return <div className="editorSurface__state">No graph nodes available.</div>
  }

  return (
    <div className="editorSurfaceGraph__reactFlow" data-testid="graph-canvas">
      <ReactFlow
        edges={edges}
        edgesFocusable={!isReadOnly}
        edgesReconnectable={!isReadOnly}
        fitView
        nodes={nodes}
        nodesConnectable={!isReadOnly}
        nodesDraggable={!isReadOnly}
        nodesFocusable
        onConnect={handleConnect}
        onEdgeClick={(_, edge) => handleEdgeSelect(edge)}
        onEdgesChange={handleEdgesChange}
        onNodeClick={(_, node) => handleNodeSelect(node)}
        onNodesChange={handleNodesChange}
        onSelectionChange={handleSelectionChange}
      >
        <Background />
        <Controls showInteractive={!isReadOnly} />
      </ReactFlow>
      <div className="editorSurfaceGraph__a11yList" aria-label="Graph nodes and edges">
        <div className="editorSurfaceGraph__nodes" aria-label="Graph nodes">
          {model.nodes.map((node) => (
            <Button
              data-node-id={node.id}
              data-testid="shell.graph.node"
              key={node.id}
              onClick={() => handleNodeSelect(toReactFlowNode(node, nodes))}
              size="sm"
              variant="outline"
            >
              {node.label ?? node.id}
            </Button>
          ))}
        </div>
        <div className="editorSurfaceGraph__edges" aria-label="Graph edges">
          {model.edges.map((edge) => (
            <button
              className="editorSurfaceGraph__edge"
              data-edge-id={edge.id}
              data-testid="shell.graph.edge"
              key={edge.id}
              onClick={() => handleEdgeSelect(toReactFlowEdge(edge, edges))}
              type="button"
            >
              {edge.label ?? `${edge.source} -> ${edge.target}`}
            </button>
          ))}
        </div>
      </div>
    </div>
  )
}

function serializeGraphNodes(nodes: Node[]): GraphCommandStateValue['nodes'] {
  return nodes.map((node) => ({
    id: node.id,
    label: typeof node.data?.label === 'string' ? node.data.label : undefined,
    payload: node.data?.originalNode,
    position: node.position,
  }))
}

function serializeGraphEdges(edges: Edge[]): GraphCommandStateValue['edges'] {
  return edges.map((edge) => ({
    id: edge.id,
    label: typeof edge.label === 'string' ? edge.label : undefined,
    payload: edge.data?.originalEdge,
    source: edge.source,
    target: edge.target,
  }))
}

export function relationshipDraftPayloadForConnection(
  connection: Pick<Connection, 'source' | 'sourceHandle' | 'target' | 'targetHandle'>,
  nodes: Array<Pick<Node, 'data' | 'id'>>,
): GraphCommandStateValue['relationshipDraftPayload'] {
  const sourcePayload = readRelationshipEndpointPayload(nodes, connection.source, connection.sourceHandle)
  const targetPayload = readRelationshipEndpointPayload(nodes, connection.target, connection.targetHandle)

  if (!sourcePayload || !targetPayload || sourcePayload.columnId === targetPayload.columnId) {
    return undefined
  }

  return {
    cardinality: 'MANY_TO_ONE',
    columnPairs: [{ ordinal: 1, sourceColumnId: sourcePayload.columnId, targetColumnId: targetPayload.columnId }],
    kind: 'FOREIGN_KEY',
    sourceObjectId: sourcePayload.objectId,
    status: 'draft',
    targetObjectId: targetPayload.objectId,
  }
}

type RelationshipEndpointMetadata = {
  columnId: string
  kind: 'relationshipEndpoint'
  objectId: string
}

type RelationshipEndpointContainer = {
  relationshipEndpoint?: unknown
  relationshipHandles?: Record<string, unknown>
}

function readRelationshipEndpointPayload(
  nodes: Array<Pick<Node, 'data' | 'id'>>,
  nodeId: string,
  handleId: string | null | undefined,
): { columnId: string; objectId: string } | null {
  const node = nodes.find((candidate) => candidate.id === nodeId)
  const originalNode = node?.data?.originalNode
  const candidates = [
    readRelationshipHandleEndpoint(originalNode, handleId),
    readRelationshipHandleEndpoint(readPayloadContainer(originalNode), handleId),
    readRelationshipNodeEndpoint(originalNode),
    readRelationshipNodeEndpoint(readPayloadContainer(originalNode)),
  ]
  const endpoint = candidates.find((candidate): candidate is RelationshipEndpointMetadata => candidate !== null)

  if (!endpoint) {
    return null
  }

  return { columnId: endpoint.columnId, objectId: endpoint.objectId }
}

function readPayloadContainer(value: unknown): unknown {
  return isRecord(value) ? value.payload : undefined
}

function readRelationshipHandleEndpoint(value: unknown, handleId: string | null | undefined): RelationshipEndpointMetadata | null {
  if (!handleId || !isRelationshipEndpointContainer(value)) {
    return null
  }

  return toRelationshipEndpointMetadata(value.relationshipHandles?.[handleId])
}

function readRelationshipNodeEndpoint(value: unknown): RelationshipEndpointMetadata | null {
  if (!isRelationshipEndpointContainer(value)) {
    return null
  }

  return toRelationshipEndpointMetadata(value.relationshipEndpoint)
}

function isRelationshipEndpointContainer(value: unknown): value is RelationshipEndpointContainer {
  return isRecord(value)
}

function toRelationshipEndpointMetadata(value: unknown): RelationshipEndpointMetadata | null {
  if (
    isRecord(value) &&
    value.kind === 'relationshipEndpoint' &&
    typeof value.objectId === 'string' &&
    value.objectId.length > 0 &&
    typeof value.columnId === 'string' &&
    value.columnId.length > 0
  ) {
    return {
      columnId: value.columnId,
      kind: 'relationshipEndpoint',
      objectId: value.objectId,
    }
  }

  return null
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null
}

function toReactFlowNode(node: GraphSurfaceNode, nodes: Node[]): Node {
  return (
    nodes.find((candidate) => candidate.id === node.id) ?? {
      id: node.id,
      data: { label: String(node.label ?? node.id), originalNode: node },
      position: { x: 0, y: 0 },
    }
  )
}

function toReactFlowEdge(edge: GraphSurfaceEdge, edges: Edge[]): Edge {
  return (
    edges.find((candidate) => candidate.id === edge.id) ?? {
      id: edge.id,
      data: { originalEdge: edge },
      label: edge.label ? String(edge.label) : undefined,
      source: edge.source,
      target: edge.target,
    }
  )
}

function toNodeSelection(node: Node): EditorSurfaceSecondarySelection {
  return {
    id: node.id,
    kind: 'graph.node',
    payload: node.data.originalNode,
  }
}

function toEdgeSelection(edge: Edge): EditorSurfaceSecondarySelection {
  return {
    id: edge.id,
    kind: 'graph.edge',
    payload: edge.data?.originalEdge,
  }
}

export function createGraphNodeTestId(node: GraphSurfaceNode) {
  return `graph-node-${node.id}`
}

export function createGraphEdgeTestId(edge: GraphSurfaceEdge) {
  return `graph-edge-${edge.id}`
}
