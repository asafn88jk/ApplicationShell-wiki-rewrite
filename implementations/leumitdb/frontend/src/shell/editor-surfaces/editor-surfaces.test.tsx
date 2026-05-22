import { fireEvent, render, screen } from '@testing-library/react'
import { redo, undo } from '@codemirror/commands'
import { EditorState } from '@codemirror/state'
import { describe, expect, it, vi } from 'vitest'
import {
  CodeSurfaceHost,
  EditorSurfaceHost,
  FormDetailsSurfaceHost,
  GraphSurfaceHost,
  TableSurfaceHost,
  createEditorSurfaceRegistry,
  registerBuiltInEditorSurfaceHosts,
} from './index'
import { createGraphLayoutChangedEvent, type GraphCommandStateValue } from './graph-runtime/graphInteractionEvents'
import { createCodeSurfaceExtensions } from './CodeSurfaceHost'
import { graphCommandPayload, relationshipDraftPayloadForConnection } from './GraphSurfaceHost'
import type {
  CodeLanguageContribution,
  CodeSurfaceModel,
  EditorSurfaceDefinition,
  EditorSurfaceHostComponentProps,
  FormSurfaceModel,
  GraphSurfaceAdapter,
  GraphSurfaceModel,
  TableSurfaceModel,
} from './index'

function TestSurface({ definition }: EditorSurfaceHostComponentProps<{ message: string }>) {
  return <div data-testid="custom-surface">{definition.model.message}</div>
}

describe('editor surface hosts', () => {
  it('renders a registered variant by id', () => {
    const registry = createEditorSurfaceRegistry()
    registry.registerHost({ kind: 'custom', component: TestSurface })
    registry.registerSurface({
      id: 'node.details',
      kind: 'custom',
      model: { message: 'Registered host rendered' },
      title: 'Details',
    })

    render(<EditorSurfaceHost registry={registry} surfaceId="node.details" />)

    expect(screen.getByTestId('custom-surface')).toHaveTextContent('Registered host rendered')
  })

  it('renders a blocking unsupported state for an unknown variant without clearing the previous surface', () => {
    const registry = createEditorSurfaceRegistry()
    registry.registerHost({ kind: 'custom', component: TestSurface })
    registry.registerSurface({
      id: 'node.details',
      kind: 'custom',
      model: { message: 'Previous valid editor' },
      title: 'Details',
    })

    const { rerender } = render(<EditorSurfaceHost registry={registry} surfaceId="node.details" />)
    rerender(<EditorSurfaceHost previousValidSurfaceId="node.details" registry={registry} surfaceId="missing.variant" />)

    expect(screen.getByRole('alert')).toHaveTextContent('Unsupported editor surface')
    expect(screen.getByTestId('custom-surface')).toHaveTextContent('Previous valid editor')
  })

  it('registers the built-in table, form, code, and graph host kinds', () => {
    const registry = createEditorSurfaceRegistry()

    registerBuiltInEditorSurfaceHosts(registry)

    expect(registry.getHost('table')?.component).toBe(TableSurfaceHost)
    expect(registry.getHost('form-details')).toBeDefined()
    expect(registry.getHost('code')?.component).toBe(CodeSurfaceHost)
    expect(registry.getHost('graph')?.component).toBe(GraphSurfaceHost)
  })

  it('form-details host renders declarative fieldsets, shell rows, actions, facts, and hints', () => {
    const onChange = vi.fn()
    const onCommand = vi.fn()
    const definition = {
      id: 'connectionProfile.form:profile-prod',
      kind: 'form-details',
      model: {
        data: {
          defaultSchema: 'CLAIMS',
          host: 'prod-as400.local',
          ibmiPassword: '',
          ibmiUsername: 'LEUMITAPP',
          name: 'PROD-AS400',
          tlsEnabled: true,
        },
        fields: [
          { id: 'name', label: 'Name *', required: true, type: 'text' },
          { id: 'host', label: 'Host *', required: true, type: 'text' },
          { id: 'defaultSchema', label: 'Default schema', placeholder: 'Optional', type: 'text' },
          { booleanLabel: 'Uses port 9471; unchecked uses 8471', id: 'tlsEnabled', label: 'TLS enabled', type: 'boolean' },
          { id: 'ibmiUsername', label: 'IBM i username *', required: true, type: 'text' },
          {
            autoComplete: 'new-password',
            id: 'ibmiPassword',
            label: 'IBM i password',
            placeholder: 'Leave blank to keep stored password',
            trailingAction: { disabled: true, id: 'connectionProfile.clearEnteredPassword', label: 'Clear entered password' },
            type: 'password',
          },
        ],
        facts: [
          { id: 'status', label: 'Status', value: 'inactive' },
          { id: 'effectiveJdbcUrl', label: 'Effective JDBC URL', monospace: true, value: 'jdbc:as400://prod-as400.local:9471/CLAIMS' },
        ],
        hints: ['Passwords are saved through the backend secret store and are never echoed in logs.'],
        sections: [{ fieldIds: ['name', 'host', 'defaultSchema', 'tlsEnabled', 'ibmiUsername', 'ibmiPassword'], id: 'profile', title: 'Profile' }],
      },
      title: 'Connection profile: PROD-AS400',
    } satisfies EditorSurfaceDefinition<FormSurfaceModel>

    render(<FormDetailsSurfaceHost definition={definition} onChange={onChange} onCommand={onCommand} />)

    expect(screen.getByRole('group', { name: 'Profile' })).toBeInTheDocument()
    expect(screen.getByLabelText('Name *')).toHaveValue('PROD-AS400')
    expect(screen.getByLabelText('Host *')).toHaveValue('prod-as400.local')
    expect(screen.getByLabelText('Default schema')).toHaveValue('CLAIMS')
    expect(screen.getByLabelText('IBM i password')).toHaveAttribute('type', 'password')
    expect(screen.getByText('Uses port 9471; unchecked uses 8471')).toBeInTheDocument()
    expect(screen.getByText('Effective JDBC URL')).toBeInTheDocument()
    expect(screen.getByText('jdbc:as400://prod-as400.local:9471/CLAIMS')).toBeInTheDocument()
    expect(screen.getByText(/Passwords are saved through the backend secret store/)).toBeInTheDocument()
  })

  it('table host supports columns, action dispatch, filter slot, and secondary row selection', () => {
    const onCommand = vi.fn()
    const onSecondarySelect = vi.fn()
    const filterSlot = (
      <label htmlFor="table-filter">
        Filter
        <input id="table-filter" />
      </label>
    )
    const definition: EditorSurfaceDefinition<TableSurfaceModel> = {
      id: 'table.surface',
      kind: 'table',
      model: {
        columns: [
          { id: 'name', header: 'Name', accessorKey: 'name' },
          { id: 'status', header: 'Status', renderCell: ({ row }) => <strong>{String(row.status)}</strong> },
        ],
        rows: [
          { id: 'row-1', name: 'Jobs', status: 'Ready' },
          { id: 'row-2', name: 'Plans', status: 'Queued' },
        ],
        actions: [{ id: 'refresh', label: 'Refresh' }],
        filterSlot,
      },
      title: 'Objects',
    }

    render(<TableSurfaceHost definition={definition} onCommand={onCommand} onSecondarySelect={onSecondarySelect} />)
    fireEvent.click(screen.getByRole('button', { name: 'Refresh' }))
    fireEvent.click(screen.getByRole('row', { name: /Jobs Ready/ }))

    expect(screen.getByText('Name')).toBeInTheDocument()
    expect(screen.getByText('Ready')).toBeInTheDocument()
    expect(screen.getByLabelText('Filter')).toBeInTheDocument()
    expect(onCommand).toHaveBeenCalledWith({
      commandId: 'refresh',
      surfaceId: 'table.surface',
      payload: undefined,
    })
    expect(onSecondarySelect).toHaveBeenCalledWith({
      id: 'row-1',
      kind: 'table.row',
      payload: { id: 'row-1', name: 'Jobs', status: 'Ready' },
    })
  })

  it('code host wiring enables CodeMirror-local undo and redo without backend commands', () => {
    let state = EditorState.create({
      doc: 'select 1',
      extensions: createCodeSurfaceExtensions({
        accessibilityLabel: 'SQL document editor',
        languageExtensions: [],
      }),
    })
    const dispatch = (transaction: Parameters<NonNullable<Parameters<typeof undo>[0]['dispatch']>>[0]) => {
      state = transaction.state
    }

    dispatch(state.update({ changes: { from: 7, insert: '2' } }))
    expect(state.doc.toString()).toBe('select 21')

    expect(undo({ state, dispatch })).toBe(true)
    expect(state.doc.toString()).toBe('select 1')
    expect(redo({ state, dispatch })).toBe(true)
    expect(state.doc.toString()).toBe('select 21')
  })

  it('code host uses CodeMirror, language contributions, and no textarea scaffold', () => {
    const onChange = vi.fn()
    const sqlLanguage: CodeLanguageContribution = {
      id: 'sql',
      label: 'SQL',
      renderStatus: ({ document }) => `${document.length} chars`,
    }
    const definition: EditorSurfaceDefinition<CodeSurfaceModel> = {
      id: 'code.surface',
      kind: 'code',
      model: {
        document: 'select * from customer',
        languageId: 'sql',
        languages: [sqlLanguage],
      },
      title: 'SQL',
    }

    render(<CodeSurfaceHost definition={definition} onChange={onChange} />)
    const editorRoot = screen.getByTestId('code-editor-root')

    expect(screen.getByTestId('code-surface')).toBeInTheDocument()
    expect(editorRoot).toHaveAttribute('data-language-id', 'sql')
    expect(editorRoot).toHaveAttribute('data-language-profile-id', 'sql')
    expect(editorRoot.querySelector('.cm-editor')).toBeInTheDocument()
    expect(editorRoot.querySelector('textarea')).not.toBeInTheDocument()
    expect(screen.getAllByText('SQL')).toHaveLength(2)
    expect(screen.getByText('22 chars')).toBeInTheDocument()
    expect(onChange).not.toHaveBeenCalled()
  })

  it('code host owns the CodeMirror lifecycle and syncs external document/read-only changes without emitting edits', () => {
    const onChange = vi.fn()
    const definition: EditorSurfaceDefinition<CodeSurfaceModel> = {
      id: 'code.lifecycle',
      isReadOnly: true,
      kind: 'code',
      model: {
        document: 'select 1',
        languageId: 'sql',
      },
      title: 'SQL',
    }

    const { rerender } = render(<CodeSurfaceHost definition={definition} onChange={onChange} />)
    const initialContent = screen.getByTestId('code-editor-root').querySelector('.cm-content')

    expect(initialContent).toHaveAttribute('aria-label', 'SQL document editor')
    expect(initialContent).toHaveAttribute('contenteditable', 'false')
    expect(initialContent).toHaveTextContent('select 1')

    rerender(
      <CodeSurfaceHost
        definition={{
          ...definition,
          isReadOnly: false,
          model: { ...definition.model, document: 'select 2' },
        }}
        onChange={onChange}
      />,
    )

    const updatedContent = screen.getByTestId('code-editor-root').querySelector('.cm-content')
    expect(updatedContent).toHaveAttribute('contenteditable', 'true')
    expect(updatedContent).toHaveTextContent('select 2')
    expect(onChange).not.toHaveBeenCalled()
  })

  it('code host keeps missing Java and Calcite language providers editable through no-op profiles', () => {
    const javaDefinition: EditorSurfaceDefinition<CodeSurfaceModel> = {
      id: 'code.java',
      kind: 'code',
      model: {
        document: 'class Example {}',
        languageId: 'java',
      },
      title: 'Java',
    }

    const { rerender } = render(<CodeSurfaceHost definition={javaDefinition} />)
    const javaRoot = screen.getByTestId('code-editor-root')

    expect(javaRoot).toHaveAttribute('data-language-id', 'java')
    expect(javaRoot).toHaveAttribute('data-language-profile-id', 'noop')
    expect(javaRoot.querySelector('.cm-editor')).toBeInTheDocument()
    expect(javaRoot.querySelector('.cm-content')).toHaveAttribute('contenteditable', 'true')

    const calciteDefinition: EditorSurfaceDefinition<CodeSurfaceModel> = {
      id: 'code.calcite',
      kind: 'code',
      model: {
        document: 'select * from SYSIBM.SYSDUMMY1',
        languageId: 'sql-calcite',
      },
      title: 'Calcite SQL',
    }

    rerender(<CodeSurfaceHost definition={calciteDefinition} />)
    const calciteRoot = screen.getByTestId('code-editor-root')

    expect(calciteRoot).toHaveAttribute('data-language-id', 'sql-calcite')
    expect(calciteRoot).toHaveAttribute('data-language-profile-id', 'sql-calcite')
    expect(calciteRoot.querySelector('.cm-editor')).toBeInTheDocument()
    expect(calciteRoot.querySelector('.cm-content')).toHaveAttribute('contenteditable', 'true')
  })

  it('code host handles Format SQL locally without dispatching a backend command', () => {
    const onChange = vi.fn()
    const onCommand = vi.fn()
    const definition: EditorSurfaceDefinition<CodeSurfaceModel> = {
      actions: [{ id: 'formatL2Sql', label: 'Format SQL' }],
      id: 'code.format',
      kind: 'code',
      model: {
        document: 'select * from claims where claim_id = 1 order by claim_id',
        languageId: 'sql',
      },
      title: 'SQL',
    }

    render(<CodeSurfaceHost definition={definition} onChange={onChange} onCommand={onCommand} />)
    fireEvent.click(screen.getByRole('button', { name: 'Format SQL' }))

    expect(onCommand).not.toHaveBeenCalled()
    expect(onChange).toHaveBeenCalledWith({
      kind: 'code.documentChanged',
      surfaceId: 'code.format',
      value: 'SELECT *\nFROM claims\nWHERE claim_id = 1\nORDER BY claim_id',
    })
  })

  it('graph host delegates rendering to an adapter and emits graph selections', () => {
    const onSecondarySelect = vi.fn()
    const onChange = vi.fn()
    const adapter: GraphSurfaceAdapter = {
      renderCanvas: ({ edges, nodes, onSelect }) => (
        <div>
          <button onClick={() => onSelect({ id: nodes[0].id, kind: 'graph.node', payload: nodes[0] })} type="button">
            {nodes[0].label}
          </button>
          <span>{edges[0].label}</span>
        </div>
      ),
    }
    const definition: EditorSurfaceDefinition<GraphSurfaceModel> = {
      id: 'graph.surface',
      kind: 'graph',
      model: {
        adapter,
        edges: [{ id: 'edge-1', source: 'node-1', target: 'node-2', label: 'connects' }],
        nodes: [
          { id: 'node-1', label: 'Source' },
          { id: 'node-2', label: 'Target' },
        ],
      },
      title: 'Graph',
    }

    render(<GraphSurfaceHost definition={definition} onChange={onChange} onSecondarySelect={onSecondarySelect} />)
    fireEvent.click(screen.getByRole('button', { name: 'Source' }))

    expect(screen.getByText('connects')).toBeInTheDocument()
    expect(onSecondarySelect).toHaveBeenCalledWith({
      id: 'node-1',
      kind: 'graph.node',
      payload: { id: 'node-1', label: 'Source' },
    })
  })

  it('graph host renders the default React Flow surface with stable graph selectors', () => {
    const onSecondarySelect = vi.fn()
    const onChange = vi.fn()
    const definition: EditorSurfaceDefinition<GraphSurfaceModel> = {
      id: 'graph.surface.default',
      kind: 'graph',
      model: {
        edges: [{ id: 'edge-1', source: 'node-1', target: 'node-2', label: 'connects' }],
        nodes: [
          { id: 'node-1', label: 'Source' },
          { id: 'node-2', label: 'Target' },
        ],
      },
      title: 'Graph',
    }

    render(<GraphSurfaceHost definition={definition} onChange={onChange} onSecondarySelect={onSecondarySelect} />)
    fireEvent.click(document.querySelector('[data-testid="shell.graph.node"][data-node-id="node-1"]') as HTMLElement)
    fireEvent.click(document.querySelector('[data-testid="shell.graph.edge"][data-edge-id="edge-1"]') as HTMLElement)

    expect(screen.getByTestId('graph-surface')).toBeInTheDocument()
    expect(screen.getByTestId('graph-canvas')).toBeInTheDocument()
    expect(screen.getAllByText('Source').length).toBeGreaterThan(0)
    expect(onSecondarySelect).toHaveBeenCalledWith({
      id: 'node-1',
      kind: 'graph.node',
      payload: { id: 'node-1', label: 'Source' },
    })
    expect(onSecondarySelect).toHaveBeenCalledWith({
      id: 'edge-1',
      kind: 'graph.edge',
      payload: { id: 'edge-1', source: 'node-1', target: 'node-2', label: 'connects' },
    })
    expect(onChange).toHaveBeenCalledWith(
      expect.objectContaining({
        kind: 'graph.selectionChanged',
        surfaceId: 'graph.surface.default',
        value: expect.objectContaining({ selectedNodeIds: ['node-1'] }),
      }),
    )
    expect(onChange).toHaveBeenCalledWith(
      expect.objectContaining({
        kind: 'graph.selectionChanged',
        surfaceId: 'graph.surface.default',
        value: expect.objectContaining({ selectedEdgeIds: ['edge-1'] }),
      }),
    )
  })


  it('graph command payload uses live command-state node positions instead of stale model nodes', () => {
    const model: GraphSurfaceModel = {
      commandPayload: { databaseId: 'database-1', graphId: 'graph-1', schemaId: 'schema-1' },
      edges: [{ id: 'edge-1', source: 'node-1', target: 'node-2' }],
      nodes: [
        { id: 'node-1', label: 'Source', position: { x: 0, y: 0 } },
        { id: 'node-2', label: 'Target', position: { x: 220, y: 0 } },
      ],
    }
    const commandState: GraphCommandStateValue = {
      canCreateEdgeFromDraft: false,
      canResetLayout: true,
      canSaveLayout: true,
      edgeDraftCount: 0,
      edges: [{ id: 'edge-1', source: 'node-1', target: 'node-2' }],
      hasSelection: false,
      isReadOnly: false,
      layoutDirty: true,
      nodes: [
        { id: 'node-1', label: 'Source', position: { x: 42, y: 84 } },
        { id: 'node-2', label: 'Target', position: { x: 220, y: 0 } },
      ],
      selectedEdgeIds: [],
      selectedNodeIds: [],
    }

    const payload = graphCommandPayload(model, commandState)

    expect(payload).toMatchObject({ databaseId: 'database-1', graphId: 'graph-1', schemaId: 'schema-1' })
    expect(payload).toHaveProperty('nodes', expect.arrayContaining([expect.objectContaining({ id: 'node-1', position: { x: 42, y: 84 } })]))
    expect(payload).toHaveProperty('layout.nodes', expect.arrayContaining([expect.objectContaining({ id: 'node-1', position: { x: 42, y: 84 } })]))
  })

  it('graph host keeps relationship creation disabled when draft edges lack backend relationship identity', async () => {
    const onCommand = vi.fn()
    const definition: EditorSurfaceDefinition<GraphSurfaceModel> = {
      actions: [{ id: 'commands.ibmi.relationship.create', label: 'Create join edge' }],
      id: 'graph.relationship',
      kind: 'graph',
      model: {
        edges: [{ id: 'edge-1', source: 'node-1', target: 'node-2', label: 'connects' }],
        nodes: [
          { id: 'node-1', label: 'Source' },
          { id: 'node-2', label: 'Target' },
        ],
      },
      title: 'Graph',
    }

    render(<GraphSurfaceHost definition={definition} onCommand={onCommand} />)

    const createButton = await screen.findByRole('button', { name: 'Create join edge' })
    expect(createButton).toBeDisabled()
    expect(createButton).toHaveAttribute(
      'title',
      'Relationship creation requires graph nodes with source/target object ids and column-pair metadata.',
    )
    fireEvent.click(createButton)
    expect(onCommand).not.toHaveBeenCalled()
  })

  it('relationship draft payload requires typed endpoint metadata instead of relation-shaped node ids alone', () => {
    expect(
      relationshipDraftPayloadForConnection(
        {
          source: 'relation:claims:claim_id',
          sourceHandle: null,
          target: 'relation:members:member_id',
          targetHandle: null,
        },
        [
          { id: 'relation:claims:claim_id', data: { originalNode: { id: 'relation:claims:claim_id' } } },
          { id: 'relation:members:member_id', data: { originalNode: { id: 'relation:members:member_id' } } },
        ],
      ),
    ).toBeUndefined()

    expect(
      relationshipDraftPayloadForConnection(
        {
          source: 'source-node',
          sourceHandle: 'claim',
          target: 'target-node',
          targetHandle: 'member',
        },
        [
          {
            id: 'source-node',
            data: {
              originalNode: {
                id: 'source-node',
                payload: {
                  relationshipHandles: {
                    claim: { columnId: 'col-claim', kind: 'relationshipEndpoint', objectId: 'obj-claims' },
                  },
                },
              },
            },
          },
          {
            id: 'target-node',
            data: {
              originalNode: {
                id: 'target-node',
                payload: {
                  relationshipHandles: {
                    member: { columnId: 'col-member', kind: 'relationshipEndpoint', objectId: 'obj-members' },
                  },
                },
              },
            },
          },
        ],
      ),
    ).toEqual({
      cardinality: 'MANY_TO_ONE',
      columnPairs: [{ ordinal: 1, sourceColumnId: 'col-claim', targetColumnId: 'col-member' }],
      kind: 'FOREIGN_KEY',
      sourceObjectId: 'obj-claims',
      status: 'draft',
      targetObjectId: 'obj-members',
    })
  })

  it('creates graph layout change events only after a node move is committed', () => {
    const event = createGraphLayoutChangedEvent(
      'graph.surface.default',
      [{ dragging: false, id: 'node-1', position: { x: 42, y: 84 }, type: 'position' }],
      [{ id: 'node-1', data: {}, position: { x: 42, y: 84 } }],
    )

    expect(event).toEqual({
      kind: 'graph.layoutChanged',
      surfaceId: 'graph.surface.default',
      value: { nodes: [{ id: 'node-1', position: { x: 42, y: 84 } }] },
    })
    expect(
      createGraphLayoutChangedEvent(
        'graph.surface.default',
        [{ dragging: true, id: 'node-1', position: { x: 1, y: 2 }, type: 'position' }],
        [{ id: 'node-1', data: {}, position: { x: 1, y: 2 } }],
      ),
    ).toBeNull()
  })

})
