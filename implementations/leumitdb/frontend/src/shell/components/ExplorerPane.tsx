import type { CSSProperties, KeyboardEvent, MouseEvent, ReactNode } from 'react'
import type { ContextMenuState, WorkbenchActivity, WorkbenchSelection, WorkbenchTreeNode } from '../workbench/types'

type ExplorerPaneProps = {
  activity?: WorkbenchActivity
  children?: ReactNode
  emptyState?: ReactNode
  nodes?: WorkbenchTreeNode[]
  onOpenContextMenu?: (state: ContextMenuState) => void
  onSelectNode?: (node: WorkbenchTreeNode) => void
  selectedNodeId?: string
}

function buildSelection(activity: WorkbenchActivity, node: WorkbenchTreeNode): WorkbenchSelection {
  return {
    activity,
    activityId: activity.id,
    node,
    nodeId: node.id,
  }
}

function resolveNodeCommands(activity: WorkbenchActivity, node: WorkbenchTreeNode) {
  const selection = buildSelection(activity, node)
  const nodeCommands = typeof node.commands === 'function' ? node.commands(selection) : node.commands
  const activityCommands = typeof activity.commands === 'function' ? activity.commands(selection) : activity.commands

  return nodeCommands ?? activityCommands ?? []
}

function TreeNodeRow({
  activity,
  level,
  node,
  onOpenContextMenu,
  onSelectNode,
  selectedNodeId,
}: {
  activity: WorkbenchActivity
  level: number
  node: WorkbenchTreeNode
  onOpenContextMenu?: (state: ContextMenuState) => void
  onSelectNode?: (node: WorkbenchTreeNode) => void
  selectedNodeId?: string
}) {
  const children = node.children ?? []
  const selected = node.id === selectedNodeId
  const treeItemStyle = { '--shell-tree-level': level - 1 } as CSSProperties

  const openContextMenu = (x: number, y: number, sourceElement: HTMLElement | null) => {
    onSelectNode?.(node)
    onOpenContextMenu?.({
      commands: resolveNodeCommands(activity, node),
      selection: buildSelection(activity, node),
      sourceElement,
      x,
      y,
    })
  }

  const handleContextMenu = (event: MouseEvent<HTMLDivElement>) => {
    event.preventDefault()
    openContextMenu(event.clientX, event.clientY, event.currentTarget)
  }

  const handleKeyDown = (event: KeyboardEvent<HTMLDivElement>) => {
    if ((event.shiftKey && event.key === 'F10') || event.key === 'ContextMenu') {
      event.preventDefault()
      const rect = event.currentTarget.getBoundingClientRect()
      openContextMenu(rect.left + 8, rect.top + 8, event.currentTarget)
      return
    }

    if (event.key === 'Enter' || event.key === ' ') {
      event.preventDefault()
      onSelectNode?.(node)
    }
  }

  return (
    <div role="none" className="shell-treeNode">
      <div
        aria-expanded={children.length > 0 ? true : undefined}
        aria-level={level}
        aria-selected={selected}
        className="shell-treeItem"
        data-node-id={node.id}
        onClick={() => onSelectNode?.(node)}
        onContextMenu={handleContextMenu}
        onKeyDown={handleKeyDown}
        role="treeitem"
        style={treeItemStyle}
        tabIndex={0}
      >
        <span aria-hidden="true" className="shell-treeItem__indent" />
        {node.icon ? (
          <span aria-hidden="true" className="shell-treeItem__icon">
            {node.icon}
          </span>
        ) : null}
        <span className="shell-treeItem__label">{node.label}</span>
      </div>
      {children.length > 0 ? (
        <div className="shell-treeGroup" role="group">
          {children.map((child) => (
            <TreeNodeRow
              activity={activity}
              key={child.id}
              level={level + 1}
              node={child}
              onOpenContextMenu={onOpenContextMenu}
              onSelectNode={onSelectNode}
              selectedNodeId={selectedNodeId}
            />
          ))}
        </div>
      ) : null}
    </div>
  )
}

export function ExplorerPane({
  activity,
  children,
  emptyState = 'No explorer items available.',
  nodes,
  onOpenContextMenu,
  onSelectNode,
  selectedNodeId,
}: ExplorerPaneProps) {
  const treeNodes = nodes ?? activity?.treeNodes ?? activity?.nodes ?? []

  return (
    <aside className="shell-explorerPane" data-testid="shell.explorerPane" aria-label="Explorer">
      <div className="shell-paneHeader">{activity?.treeLabel ?? activity?.label ?? 'Explorer'}</div>
      <div className="shell-paneBody">
        {activity ? (
          treeNodes.length > 0 ? (
            <div aria-label={`${activity.treeLabel ?? activity.label} tree`} className="shell-tree" role="tree">
              {treeNodes.map((node) => (
                <TreeNodeRow
                  activity={activity}
                  key={node.id}
                  level={1}
                  node={node}
                  onOpenContextMenu={onOpenContextMenu}
                  onSelectNode={onSelectNode}
                  selectedNodeId={selectedNodeId}
                />
              ))}
            </div>
          ) : (
            <div className="shell-emptyState" role="status">
              {emptyState}
            </div>
          )
        ) : (
          children
        )}
      </div>
    </aside>
  )
}
