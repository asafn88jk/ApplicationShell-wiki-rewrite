import { describe, expect, it } from 'vitest'
import {
  createInitialSpaState,
  createSpaStateStore,
  reduceSpaState,
  type EditorVariantId,
  type ShellActivityId,
} from './spa-state'

describe('SPA state model', () => {
  it('stores active activity in state without route state', () => {
    const state = reduceSpaState(createInitialSpaState(), {
      type: 'setActiveActivity',
      activityId: 'search',
    })

    expect(state.activeActivityId).toBe('search')
    expect('route' in state).toBe(false)
    expect('pathname' in state).toBe(false)
  })

  it('keeps primary tree selection and secondary content selection separate', () => {
    const state = reduceSpaState(
      reduceSpaState(createInitialSpaState(), {
        type: 'selectPrimaryNode',
        nodeId: 'schema/customers',
      }),
      {
        type: 'selectSecondaryContent',
        selection: {
          kind: 'table-row',
          id: 'customer-42',
        },
      },
    )

    expect(state.primarySelection).toEqual({ nodeId: 'schema/customers' })
    expect(state.secondarySelection).toEqual({
      kind: 'table-row',
      id: 'customer-42',
    })
  })

  it('clears secondary selection when primary tree selection changes', () => {
    const state = reduceSpaState(
      {
        ...createInitialSpaState(),
        primarySelection: { nodeId: 'schema/customers' },
        secondarySelection: { kind: 'table-row', id: 'customer-42' },
      },
      {
        type: 'selectPrimaryNode',
        nodeId: 'schema/orders',
      },
    )

    expect(state.primarySelection).toEqual({ nodeId: 'schema/orders' })
    expect(state.secondarySelection).toBeNull()
  })

  it('replaces editor and secondary editor state when editor variant changes', () => {
    const graphVariant: EditorVariantId = 'graph'
    const tableVariant: EditorVariantId = 'table'

    const state = reduceSpaState(
      {
        ...createInitialSpaState(),
        editor: {
          variantId: graphVariant,
          sessionId: 'schema/customers:graph:1',
          state: {
            zoom: 0.8,
          },
        },
        secondarySelection: {
          kind: 'graph-node',
          id: 'customer-address-edge',
        },
        secondaryEditor: {
          variantId: graphVariant,
          state: {
            openPanel: 'edge-details',
          },
        },
      },
      {
        type: 'setEditorVariant',
        variantId: tableVariant,
        editorState: {
          sortBy: 'name',
        },
        secondaryEditorState: {
          activeTab: 'columns',
        },
      },
    )

    expect(state.editor).toEqual({
      variantId: tableVariant,
      sessionId: 'table:1',
      state: {
        sortBy: 'name',
      },
    })
    expect(state.secondarySelection).toBeNull()
    expect(state.secondaryEditor).toEqual({
      variantId: tableVariant,
      state: {
        activeTab: 'columns',
      },
    })
  })

  it('clears dependent selections for invalid activity and missing node ids', () => {
    const store = createSpaStateStore({
      initialState: {
        ...createInitialSpaState(),
        primarySelection: { nodeId: 'schema/customers' },
        secondarySelection: { kind: 'table-row', id: 'customer-42' },
        editor: {
          variantId: 'table',
          sessionId: 'schema/customers:table:1',
          state: null,
        },
        secondaryEditor: {
          variantId: 'table',
          state: null,
        },
      },
      activities: ['explorer', 'search'],
      editorVariants: ['form', 'table'],
      nodeExists: (nodeId) => nodeId === 'schema/customers',
    })

    store.dispatch({
      type: 'setActiveActivity',
      activityId: 'unknown' as ShellActivityId,
    })

    expect(store.getState().activeActivityId).toBe('explorer')

    store.dispatch({
      type: 'selectPrimaryNode',
      nodeId: 'missing-node',
    })

    expect(store.getState().primarySelection).toBeNull()
    expect(store.getState().secondarySelection).toBeNull()
    expect(store.getState().editor).toBeNull()
    expect(store.getState().secondaryEditor).toBeNull()
  })
})
