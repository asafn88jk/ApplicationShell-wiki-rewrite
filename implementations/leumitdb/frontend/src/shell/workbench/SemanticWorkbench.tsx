import { useEffect, useMemo, useState, type CSSProperties, type ReactNode } from 'react'
import { ActivityBar, ContextMenuHost, CurrentUserMenu, EditorArea, ExplorerPane, OverlayHost, Panel, SecondaryEditor } from '../components'
import type {
  ContextMenuState,
  WorkbenchActivity,
  WorkbenchCommand,
  WorkbenchCommandSource,
  WorkbenchCurrentUserMenuAction,
  WorkbenchEditorSurfaceSet,
  WorkbenchNavigationTarget,
  WorkbenchPanelTab,
  WorkbenchSecondarySelection,
  WorkbenchSelection,
  WorkbenchTreeNode,
  WorkbenchUserManagementConfig,
} from './types'

type SemanticWorkbenchProps = {
  activities: WorkbenchActivity[]
  activeActivityId?: string
  initialActivityId?: string
  onActivityChange?: (activityId: string) => void
  currentUserLabel?: ReactNode
  onCommand?: (command: WorkbenchCommand, selection: WorkbenchSelection) => Promise<void> | void
  onLogout?: () => Promise<void> | void
  overlay?: ReactNode
  panelTabs?: WorkbenchPanelTab[]
  productName?: ReactNode
  productSubtitle?: ReactNode
  title?: ReactNode
  topBar?: ReactNode
  userManagement?: WorkbenchUserManagementConfig
}

function getActivityNodes(activity: WorkbenchActivity | undefined): WorkbenchTreeNode[] {
  return activity?.treeNodes ?? activity?.nodes ?? []
}

function findNodeById(nodes: WorkbenchTreeNode[] | undefined, nodeId: string | undefined): WorkbenchTreeNode | undefined {
  if (!nodeId) {
    return undefined
  }

  for (const node of nodes ?? []) {
    if (node.id === nodeId) {
      return node
    }

    const child = findNodeById(node.children, nodeId)
    if (child) {
      return child
    }
  }

  return undefined
}

function getDefaultNode(activity: WorkbenchActivity | undefined): WorkbenchTreeNode | undefined {
  if (!activity) {
    return undefined
  }

  const nodes = getActivityNodes(activity)
  return findNodeById(nodes, activity.defaultNodeId) ?? nodes[0]
}

function getSelectionForTarget(
  activities: WorkbenchActivity[],
  target: WorkbenchNavigationTarget | undefined,
): WorkbenchSelection | undefined {
  if (!target) {
    return undefined
  }

  const activity = activities.find((candidate) => candidate.id === target.activityId)
  if (!activity) {
    return undefined
  }

  const node = target.nodeId ? findNodeById(getActivityNodes(activity), target.nodeId) : getDefaultNode(activity)
  if (target.nodeId && !node) {
    return undefined
  }

  return {
    activity,
    activityId: activity.id,
    node,
    nodeId: node?.id,
  }
}

type SelectionState = {
  activityId: string
  nodeId?: string
  source: 'default' | 'user'
}

const DEFAULT_PANEL_HEIGHT = 280

function resolvePanelTabs(
  activity: WorkbenchActivity | undefined,
  selection: WorkbenchSelection,
): WorkbenchPanelTab[] {
  const nodeTabs = selection.node?.panelTabs
  if (nodeTabs) {
    return typeof nodeTabs === 'function' ? nodeTabs(selection) : nodeTabs
  }

  const activityTabs = activity?.panelTabs
  if (!activityTabs) {
    return []
  }

  return typeof activityTabs === 'function' ? activityTabs(selection) : activityTabs
}

function resolveSurfaceSet(
  activity: WorkbenchActivity | undefined,
  selection: WorkbenchSelection,
): WorkbenchEditorSurfaceSet | undefined {
  const nodeSurfaceSet = selection.node?.surfaceSet
  if (nodeSurfaceSet) {
    return typeof nodeSurfaceSet === 'function' ? nodeSurfaceSet(selection) : nodeSurfaceSet
  }

  const activitySurfaceSet = activity?.surfaceSet
  if (!activitySurfaceSet) {
    return undefined
  }

  return typeof activitySurfaceSet === 'function' ? activitySurfaceSet(selection) : activitySurfaceSet
}

export function SemanticWorkbench({
  activities,
  activeActivityId,
  currentUserLabel,
  initialActivityId,
  onActivityChange,
  onCommand,
  onLogout,
  overlay,
  panelTabs: globalPanelTabs = [],
  productName,
  productSubtitle,
  title = 'SemanticShell',
  topBar,
  userManagement,
}: SemanticWorkbenchProps) {
  const visibleActivities = useMemo(() => activities.filter((activity) => activity.visible !== false), [activities])
  const [internalActivityId, setInternalActivityId] = useState(initialActivityId ?? visibleActivities[0]?.id ?? '')
  const currentActivityId = activeActivityId ?? internalActivityId
  const activeActivity = useMemo(
    () => visibleActivities.find((activity) => activity.id === currentActivityId) ?? visibleActivities[0],
    [visibleActivities, currentActivityId],
  )
  const [selectionState, setSelectionState] = useState<SelectionState>(() => ({
    activityId: activeActivity?.id ?? '',
    nodeId: getDefaultNode(activeActivity)?.id,
    source: 'default',
  }))
  const [contextMenuState, setContextMenuState] = useState<ContextMenuState | null>(null)
  const [secondarySelection, setSecondarySelection] = useState<WorkbenchSecondarySelection | null>(null)
  const [isPanelCollapsed, setIsPanelCollapsed] = useState(false)
  const [panelHeight, setPanelHeight] = useState(DEFAULT_PANEL_HEIGHT)

  useEffect(() => {
    if (!activeActivity) {
      setSelectionState({ activityId: '', nodeId: undefined, source: 'default' })
      return
    }

    setSelectionState((current) => {
      const defaultNodeId = getDefaultNode(activeActivity)?.id
      const currentNode = findNodeById(getActivityNodes(activeActivity), current.nodeId)
      const activityChanged = current.activityId !== activeActivity.id

      if (activityChanged) {
        setSecondarySelection(null)
        return { activityId: activeActivity.id, nodeId: defaultNodeId, source: 'default' }
      }

      if (current.source === 'user' && currentNode) {
        return current
      }

      if (!currentNode || current.nodeId !== defaultNodeId) {
        setSecondarySelection(null)
        return { activityId: activeActivity.id, nodeId: defaultNodeId, source: 'default' }
      }

      return current
    })
  }, [activeActivity])

  const selectedNode = findNodeById(getActivityNodes(activeActivity), selectionState.nodeId) ?? getDefaultNode(activeActivity)
  const selection: WorkbenchSelection = {
    activity: activeActivity,
    activityId: activeActivity?.id ?? '',
    node: selectedNode,
    nodeId: selectedNode?.id,
    secondarySelection,
  }
  const surfaceSet = resolveSurfaceSet(activeActivity, selection)
  const activeSurfaceId = surfaceSet?.activeSurfaceId ?? surfaceSet?.variants?.[0]?.surfaceIds?.[0]
  const currentUserMenuActions = visibleActivities.flatMap((activity) => activity.currentUserMenuActions ?? [])
  const panelTabs = [...resolvePanelTabs(activeActivity, selection), ...globalPanelTabs]
  const hasPanel = panelTabs.length > 0
  const displayTitle = productName ?? title

  const selectActivity = (activityId: string) => {
    setContextMenuState(null)
    setSecondarySelection(null)
    if (activeActivityId === undefined) {
      setInternalActivityId(activityId)
    }
    onActivityChange?.(activityId)
  }

  const selectNode = (node: WorkbenchTreeNode) => {
    setSecondarySelection(null)
    setSelectionState({ activityId: activeActivity?.id ?? '', nodeId: node.id, source: 'user' })
  }

  const selectTarget = (target: WorkbenchNavigationTarget | undefined): WorkbenchSelection | undefined => {
    const targetSelection = getSelectionForTarget(visibleActivities, target)
    if (!targetSelection?.activity) {
      return undefined
    }

    selectActivity(targetSelection.activity.id)
    setSecondarySelection(null)
    setSelectionState({
      activityId: targetSelection.activity.id,
      nodeId: targetSelection.nodeId,
      source: 'user',
    })

    return targetSelection
  }

  const dispatchCommand = (
    command: WorkbenchCommand,
    commandSelection: WorkbenchSelection,
    sourceRegion?: WorkbenchCommandSource,
  ) => {
    if (command.disabled || command.disabledReason) {
      return undefined
    }

    const commandWithSource = sourceRegion ? { ...command, sourceRegion } : command
    const context = { command: commandWithSource, selection: commandSelection }
    return onCommand
      ? onCommand(commandWithSource, commandSelection)
      : (commandWithSource.onExecute ?? commandWithSource.run)?.(context)
  }

  const dispatchSelectedCommand = (command: WorkbenchCommand, sourceRegion?: WorkbenchCommandSource) =>
    dispatchCommand(command, selection, sourceRegion)

  const dispatchCurrentUserMenuAction = (action: WorkbenchCurrentUserMenuAction) => {
    const targetSelection = selectTarget(action.navigationTarget)
    if (action.navigationTarget && !targetSelection) {
      return undefined
    }

    const actionSelection = targetSelection ?? selection
    return dispatchCommand(action, actionSelection, 'currentUserMenu')
  }

  return (
    <div
      className={hasPanel ? 'shell-root' : 'shell-root shell-root--withoutPanel'}
      data-testid="shell.app"
      style={{ '--shell-panel-height': isPanelCollapsed ? '2.5rem' : `${panelHeight}px` } as CSSProperties}
    >
      <header className="shell-topBar" data-testid="shell.topBar">
        <div className="shell-title">
          <span>{displayTitle}</span>
          {productSubtitle ? <span className="shell-title__subtitle">{productSubtitle}</span> : null}
        </div>
        <div className="shell-topBar__content">
          {topBar}
          {userManagement?.canManageUsers ? (
            <button
              aria-label={userManagement.label ?? 'Manage users'}
              className="shell-topBarIconButton shell-userManagementButton"
              data-testid="shell.userManagement.button"
              title={userManagement.label ?? 'Manage users'}
              type="button"
            >
              {userManagement.icon ?? 'Users'}
            </button>
          ) : null}
        </div>
        {currentUserLabel || onLogout || currentUserMenuActions.length > 0 ? (
          <CurrentUserMenu
            actions={currentUserMenuActions}
            currentUserLabel={currentUserLabel}
            onAction={dispatchCurrentUserMenuAction}
            onLogout={onLogout}
          />
        ) : null}
      </header>

      <div className={activeActivity?.secondarySideBar ? 'shell-workbench' : 'shell-workbench shell-workbench--withoutSecondary'}>
        <ActivityBar activities={visibleActivities} activeActivityId={activeActivity?.id} onActivitySelect={selectActivity} />
        <ExplorerPane
          activity={activeActivity}
          onOpenContextMenu={setContextMenuState}
          onSelectNode={selectNode}
          selectedNodeId={selectedNode?.id}
        />
        <EditorArea
          activeSurfaceId={activeSurfaceId}
          activity={activeActivity}
          dispatchCommand={dispatchSelectedCommand}
          onSecondarySelect={setSecondarySelection}
          selection={selection}
          surfaceSet={surfaceSet}
        />
        {activeActivity?.secondarySideBar ? <SecondaryEditor>{activeActivity.secondarySideBar}</SecondaryEditor> : null}
      </div>

      <Panel
        collapsed={isPanelCollapsed}
        height={panelHeight}
        onCollapseChange={setIsPanelCollapsed}
        onHeightChange={setPanelHeight}
        tabs={panelTabs}
        selection={selection}
      />

      <OverlayHost userManagement={userManagement}>
        {overlay}
        <ContextMenuHost
          onClose={() => setContextMenuState(null)}
          onCommand={(command, commandSelection) => dispatchCommand(command, commandSelection, 'contextMenu')}
          state={contextMenuState}
        />
      </OverlayHost>
    </div>
  )
}
