export type ShellActivityId = string
export type TreeNodeId = string
export type EditorVariantId = string

export type PrimarySelection = {
  nodeId: TreeNodeId
}

export type SecondarySelection = {
  kind: string
  id: string
  payload?: unknown
}

export type EditorSessionState = {
  variantId: EditorVariantId
  sessionId: string
  state: unknown
}

export type SecondaryEditorState = {
  variantId: EditorVariantId
  state: unknown
}

export type SpaState = {
  activeActivityId: ShellActivityId
  primarySelection: PrimarySelection | null
  secondarySelection: SecondarySelection | null
  editor: EditorSessionState | null
  secondaryEditor: SecondaryEditorState | null
}

export type SpaStateAction =
  | {
      type: 'setActiveActivity'
      activityId: ShellActivityId
    }
  | {
      type: 'selectPrimaryNode'
      nodeId: TreeNodeId | null
    }
  | {
      type: 'selectSecondaryContent'
      selection: SecondarySelection | null
    }
  | {
      type: 'setEditorVariant'
      variantId: EditorVariantId
      editorState?: unknown
      secondaryEditorState?: unknown
      sessionId?: string
    }
  | {
      type: 'clearEditor'
    }
  | {
      type: 'clearPrimarySelection'
    }

export type SpaStateStore = {
  getState: () => SpaState
  dispatch: (action: SpaStateAction) => SpaState
  subscribe: (listener: SpaStateListener) => () => void
}

export type SpaStateListener = (state: SpaState) => void

export type SpaStateStoreOptions = {
  initialState?: SpaState
  activities?: readonly ShellActivityId[]
  defaultActivityId?: ShellActivityId
  editorVariants?: readonly EditorVariantId[]
  nodeExists?: (nodeId: TreeNodeId) => boolean
}

const DEFAULT_ACTIVITY_ID = 'explorer'

export function createInitialSpaState(overrides: Partial<SpaState> = {}): SpaState {
  return {
    activeActivityId: DEFAULT_ACTIVITY_ID,
    primarySelection: null,
    secondarySelection: null,
    editor: null,
    secondaryEditor: null,
    ...overrides,
  }
}

export function reduceSpaState(state: SpaState, action: SpaStateAction): SpaState {
  switch (action.type) {
    case 'setActiveActivity':
      return {
        ...state,
        activeActivityId: action.activityId,
      }

    case 'selectPrimaryNode':
      return {
        ...state,
        primarySelection: action.nodeId ? { nodeId: action.nodeId } : null,
        secondarySelection: null,
      }

    case 'selectSecondaryContent':
      return {
        ...state,
        secondarySelection: action.selection,
      }

    case 'setEditorVariant':
      return {
        ...state,
        editor: {
          variantId: action.variantId,
          sessionId: action.sessionId ?? `${action.variantId}:1`,
          state: action.editorState ?? null,
        },
        secondarySelection: null,
        secondaryEditor: {
          variantId: action.variantId,
          state: action.secondaryEditorState ?? null,
        },
      }

    case 'clearEditor':
      return {
        ...state,
        secondarySelection: null,
        editor: null,
        secondaryEditor: null,
      }

    case 'clearPrimarySelection':
      return {
        ...state,
        primarySelection: null,
        secondarySelection: null,
        editor: null,
        secondaryEditor: null,
      }
  }
}

export function createSpaStateStore(options: SpaStateStoreOptions = {}): SpaStateStore {
  const activities = options.activities ?? [DEFAULT_ACTIVITY_ID]
  const defaultActivityId = options.defaultActivityId ?? activities[0] ?? DEFAULT_ACTIVITY_ID
  const listeners = new Set<SpaStateListener>()
  let state = options.initialState ?? createInitialSpaState({ activeActivityId: defaultActivityId })

  function dispatch(action: SpaStateAction): SpaState {
    const nextAction = normalizeAction(action, {
      activities,
      defaultActivityId,
      editorVariants: options.editorVariants,
      nodeExists: options.nodeExists,
    })

    state = reduceSpaState(state, nextAction)
    listeners.forEach((listener) => listener(state))
    return state
  }

  return {
    getState: () => state,
    dispatch,
    subscribe: (listener) => {
      listeners.add(listener)

      return () => {
        listeners.delete(listener)
      }
    },
  }
}

function normalizeAction(
  action: SpaStateAction,
  options: Required<Pick<SpaStateStoreOptions, 'activities' | 'defaultActivityId'>> &
    Pick<SpaStateStoreOptions, 'editorVariants' | 'nodeExists'>,
): SpaStateAction {
  switch (action.type) {
    case 'setActiveActivity':
      return options.activities.includes(action.activityId)
        ? action
        : {
            type: 'setActiveActivity',
            activityId: options.defaultActivityId,
          }

    case 'selectPrimaryNode':
      return action.nodeId && options.nodeExists?.(action.nodeId) === false
        ? {
            type: 'clearPrimarySelection',
          }
        : action

    case 'setEditorVariant':
      return options.editorVariants && !options.editorVariants.includes(action.variantId)
        ? {
            type: 'clearEditor',
          }
        : action

    default:
      return action
  }
}
