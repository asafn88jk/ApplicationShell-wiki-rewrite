import type { Edge, Node, XYPosition } from '@xyflow/react'
import type { GraphSurfaceEdge, GraphSurfaceModel, GraphSurfaceNode } from '../../types'

export type GraphtoolProjection = {
  edges: GraphSurfaceEdge[]
  nodes: GraphSurfaceNode[]
}

const DEFAULT_X_SPACING = 220
const DEFAULT_Y_SPACING = 120

export function mapGraphtoolProjectionToReactFlow(model: GraphtoolProjection | GraphSurfaceModel): {
  edges: Edge[]
  nodes: Node[]
} {
  return {
    edges: model.edges.map(mapEdge),
    nodes: model.nodes.map(mapNode),
  }
}

function mapNode(node: GraphSurfaceNode, index: number): Node {
  const column = index % 3
  const row = Math.floor(index / 3)

  return {
    id: node.id,
    data: {
      label: String(node.label ?? node.id),
      originalNode: node,
      testId: `graph-node-${node.id}`,
    },
    position: readNodePosition(node) ?? {
      x: column * DEFAULT_X_SPACING,
      y: row * DEFAULT_Y_SPACING,
    },
  }
}

function readNodePosition(node: GraphSurfaceNode): XYPosition | null {
  if (isXYPosition(node.position)) {
    return node.position
  }

  if (typeof node.x === 'number' && typeof node.y === 'number') {
    return { x: node.x, y: node.y }
  }

  return null
}

function isXYPosition(value: unknown): value is XYPosition {
  return (
    typeof value === 'object' &&
    value !== null &&
    typeof (value as { x?: unknown }).x === 'number' &&
    typeof (value as { y?: unknown }).y === 'number'
  )
}

function mapEdge(edge: GraphSurfaceEdge): Edge {
  return {
    id: edge.id,
    data: {
      originalEdge: edge,
      testId: `graph-edge-${edge.id}`,
    },
    label: edge.label ? String(edge.label) : undefined,
    source: edge.source,
    target: edge.target,
  }
}
