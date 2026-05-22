import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import {
  EditorSurfaceHost,
  createEditorSurfaceRegistry,
  registerBuiltInEditorSurfaceHosts,
} from '../../../../shell/public-api'
import type { EditorSurfaceDefinition } from '../../../../shell/public-api'
import {
  VIRTUAL_DATABASES_ACTIVITY_ID,
  VIRTUAL_DATABASE_EDITOR_VARIANTS,
  buildVirtualDatabasePanelModel,
  buildVirtualDatabaseTree,
  createVirtualDatabaseSurfaceDefinitions,
  flattenVirtualDatabaseTreeIds,
  getDefaultVirtualDatabaseVariant,
  toVirtualDatabaseBlockingToasts,
} from './index'
import type { VirtualDatabaseState } from './index'

const state: VirtualDatabaseState = {
  activeRuntimeConnectionId: 'profile-prod',
  currentUserId: 'user-1',
  fieldRanges: {
    targetId: 'l1-claims',
    profileName: 'PROD',
    scannedRowLimit: 10000,
    status: 'success',
    fields: [
      {
        distinctCount: 3,
        fieldName: 'claim_id',
        id: 'claim_id',
        lastRunAt: '2026-05-19 20:15',
        max: '900',
        min: '100',
        sampleValues: ['100', '200', '900'],
        scannedRows: 512,
        sqlType: 'DECIMAL(9,0)',
      },
    ],
  },
  l1Objects: [
    {
      displayName: 'Claims L1 / CLAIMS',
      fields: [
        {
          enumRangeStatus: 'ready',
          exposedField: 'claim_id',
          ibmiNotation: '(P 9,0)',
          id: 'l1-field-claim',
          included: true,
          keyTuple: 'PK(1)',
          nullable: false,
          sourceColumn: 'CLM_ID',
          sqlType: 'DECIMAL(9,0)',
          transform: 'direct',
        },
        {
          enumRangeStatus: 'disabled',
          exposedField: 'plan_id',
          ibmiNotation: '(A 4)',
          id: 'l1-field-plan',
          included: true,
          keyTuple: 'FK(2)',
          nullable: false,
          sourceColumn: 'PLAN_ID',
          sqlType: 'CHAR(4)',
          transform: 'direct',
        },
      ],
      id: 'l1-claims',
      previewSql: 'select CLM_ID as claim_id, PLAN_ID as plan_id from LDBFIX.SQL_CLAIM',
      sourceSqlName: 'LDBFIX.SQL_CLAIM',
      virtualDatabaseId: 'vdb-owned',
    },
  ],
  l2Objects: [
    {
      fields: [
        {
          expression: 'CLAIMS.claim_id',
          id: 'claim_id',
          included: true,
          inputField: 'claim_id',
          inputObject: 'CLAIMS',
          nullable: false,
          outputField: 'claim_id',
          sqlType: 'DECIMAL(9,0)',
        },
      ],
      id: 'l2-claims-enriched',
      inputNames: ['CLAIMS', 'MEMBERS'],
      kind: 'table',
      name: 'CLAIMS_ENRICHED',
      namespaceId: 'ns-billing',
      sql: 'select * from CLAIMS',
    },
  ],
  l3SavedQueries: [
    {
      id: 'l3-claim-summary',
      inputNames: ['CLAIMS_ENRICHED'],
      name: 'CLAIM_SUMMARY',
      namespaceId: 'ns-billing',
      outputFieldCount: 12,
      sql: 'select claim_id, count(*) as claim_count from BILLING.CLAIMS_ENRICHED group by claim_id',
    },
  ],
  previewResults: {
    targetId: 'l2-claims-enriched',
    columns: ['claim_id', 'member_id'],
    returnedRowCount: 2,
    rowCap: 200,
    rows: [
      { claim_id: 100, member_id: 200 },
      { claim_id: 101, member_id: 201 },
    ],
    ranAt: '2026-05-19 20:14',
    sqlSummary: 'select * from BILLING.CLAIMS_ENRICHED fetch first 200 rows only',
    status: 'success',
  },
  schemaNamespaces: [
    {
      id: 'ns-billing',
      name: 'BILLING',
      virtualDatabaseId: 'vdb-owned',
    },
  ],
  virtualDatabases: [
    {
      compileStatus: 'compiled',
      description: 'Claims authoring workbench',
      id: 'vdb-owned',
      l1ObjectIds: ['l1-claims'],
      name: 'Claims VDB',
      ownerUserId: 'user-1',
      publishStatus: 'published',
      schemaNamespaceIds: ['ns-billing'],
      visibility: 'private',
    },
    {
      compileStatus: 'compiled',
      description: 'Visible public workbench',
      id: 'vdb-visible',
      l1ObjectIds: [],
      name: 'Public Billing VDB',
      ownerUserId: 'user-2',
      publishStatus: 'published',
      schemaNamespaceIds: [],
      visibility: 'public',
    },
  ],
}

describe('virtual databases contribution', () => {
  it('declares the activity tree with L1 mappings separated from L2/L3 schema authoring', () => {
    const tree = buildVirtualDatabaseTree(state, 'vdb-owned')
    const ids = flattenVirtualDatabaseTreeIds(tree.nodes)

    expect(VIRTUAL_DATABASES_ACTIVITY_ID).toBe('virtualDatabases.activity')
    expect(tree.header).toBe('Virtual Databases')
    expect(tree.selectedNodeId).toBe('virtualDatabase:vdb-owned')
    expect(ids).toContain('group:myVdbs')
    expect(ids).toContain('virtualDatabase:vdb-owned')
    expect(ids).toContain('group:vdb-owned:l1Mappings')
    expect(ids).toContain('l1Object:vdb-owned:l1-claims')
    expect(ids).toContain('group:vdb-owned:augmentedSchemas')
    expect(ids).toContain('vdbSchemaNamespace:vdb-owned:ns-billing')
    expect(ids).toContain('l2Object:vdb-owned:ns-billing:l2-claims-enriched')
    expect(ids).toContain('l3SavedQuery:vdb-owned:ns-billing:l3-claim-summary')
    expect(ids).toContain('group:visibleVdbs')
    expect(ids).toContain('virtualDatabase:vdb-visible')
    expect(ids).not.toContain('group:vdb-visible:l1Mappings')
  })

  it('registers schema namespace L2/L3 variants and keeps dense table variants available beside graph variants', () => {
    const registry = createRegistry(
      createVirtualDatabaseSurfaceDefinitions(state, {
        kind: 'vdbSchemaNamespace',
        namespaceId: 'ns-billing',
        virtualDatabaseId: 'vdb-owned',
      }),
    )
    const objectsSurface = registry.getSurface('vdbSchemaNamespace.objectsTable')
    const fieldsSurface = registry.getSurface('vdbSchemaNamespace.fieldsTable')
    const graphSurface = registry.getSurface('vdbSchemaNamespace.graph')

    expect(getDefaultVirtualDatabaseVariant({ kind: 'l2Object' })).toBe('l2Object.fieldsTable')
    expect(VIRTUAL_DATABASE_EDITOR_VARIANTS.l2Object.map((variant) => variant.id)).toEqual([
      'l2Object.fieldsTable',
      'l2Object.graph',
      'l2Object.sql',
      'l2Object.preview',
    ])
    expect(objectsSurface?.kind).toBe('table')
    expect(fieldsSurface?.kind).toBe('table')
    expect(graphSurface?.kind).toBe('graph')
    expect(objectsSurface?.model).toMatchObject({
      rows: [
        expect.objectContaining({ layer: 'L2', name: 'CLAIMS_ENRICHED' }),
        expect.objectContaining({ layer: 'L3', name: 'CLAIM_SUMMARY' }),
      ],
    })
  })

  it('models preview results and blocking failures in panel/toast output instead of console-only state', () => {
    const successPanel = buildVirtualDatabasePanelModel(state)

    expect(successPanel.tabs.find((tab) => tab.id === 'panel.previewResults')).toMatchObject({
      columns: ['#', 'claim_id', 'member_id'],
      status: 'success',
      statusLine: 'Preview capped at 200 rows - 2 returned - 2026-05-19 20:14',
    })
    expect(successPanel.tabs.find((tab) => tab.id === 'panel.fieldRanges')).toMatchObject({
      status: 'success',
      statusLine: 'Discovery complete - 1 field - active profile PROD',
    })

    const errorState: VirtualDatabaseState = {
      ...state,
      blockingIssues: [
        {
          id: 'preview-failed',
          message: 'SQL0204 CLAIMX in BILLING type *FILE not found.',
          severity: 'error',
          source: 'preview',
          targetId: 'l2-claims-enriched',
        },
      ],
      previewResults: {
        targetId: 'l2-claims-enriched',
        errorMessage: 'SQL0204 CLAIMX in BILLING type *FILE not found.',
        rowCap: 200,
        status: 'error',
      },
    }
    const errorPanel = buildVirtualDatabasePanelModel(errorState)

    expect(errorPanel.tabs.find((tab) => tab.id === 'panel.previewResults')).toMatchObject({
      blocking: true,
      errorMessage: 'SQL0204 CLAIMX in BILLING type *FILE not found.',
      status: 'error',
    })
    expect(toVirtualDatabaseBlockingToasts(errorState.blockingIssues)).toEqual([
      expect.objectContaining({
        blocking: true,
        message: 'SQL0204 CLAIMX in BILLING type *FILE not found.',
        tone: 'error',
      }),
    ])
  })

  it('renders declarative L1 table surface and dispatches canonical Preview query with concrete payload', () => {
    const onCommand = vi.fn()
    const registry = createRegistry(
      createVirtualDatabaseSurfaceDefinitions(state, {
        kind: 'l1Object',
        l1ObjectId: 'l1-claims',
        virtualDatabaseId: 'vdb-owned',
      }),
    )

    render(<EditorSurfaceHost onCommand={onCommand} registry={registry} surfaceId="l1Object.fieldsTable" />)

    expect(screen.getByRole('columnheader', { name: 'Source column' })).toBeInTheDocument()
    expect(screen.getByText('L1 mapping - source L0 object LDBFIX.SQL_CLAIM - not exposed in Avatica')).toBeInTheDocument()

    fireEvent.click(screen.getByRole('button', { name: 'Preview 200' }))

    expect(onCommand).toHaveBeenCalledWith({
      commandId: 'commands.ibmi.sqlView.previewQuery',
      payload: {
        databaseId: 'vdb-owned',
        rowLimit: 200,
        sql: 'select CLM_ID as claim_id, PLAN_ID as plan_id from LDBFIX.SQL_CLAIM',
        targetId: 'l1-claims',
        targetKind: 'l1Object',
      },
      surfaceId: 'l1Object.fieldsTable',
    })
  })

  it('renders preview actions disabled before click when no active runtime connection can run them', () => {
    const onCommand = vi.fn()
    const disconnectedState: VirtualDatabaseState = {
      ...state,
      activeRuntimeConnectionId: null,
    }
    const registry = createRegistry(
      createVirtualDatabaseSurfaceDefinitions(disconnectedState, {
        kind: 'l2Object',
        l2ObjectId: 'l2-claims-enriched',
        namespaceId: 'ns-billing',
        virtualDatabaseId: 'vdb-owned',
      }),
    )

    render(<EditorSurfaceHost onCommand={onCommand} registry={registry} surfaceId="l2Object.sql" />)

    const previewButton = screen.getByRole('button', { name: 'Preview 200' })
    expect(previewButton).toBeDisabled()
    expect(previewButton).toHaveAttribute('title', 'Connect to a profile first')
    fireEvent.click(previewButton)
    expect(onCommand).not.toHaveBeenCalled()
  })

  it('emits shell-hosted form changes and secondary selections from declarative surfaces', () => {
    const onChange = vi.fn()
    const onSecondarySelect = vi.fn()
    const formRegistry = createRegistry(
      createVirtualDatabaseSurfaceDefinitions(state, {
        kind: 'virtualDatabase',
        virtualDatabaseId: 'vdb-owned',
      }),
    )

    const { rerender } = render(
      <EditorSurfaceHost
        onChange={onChange}
        registry={formRegistry}
        surfaceId="virtualDatabase.form"
      />,
    )

    fireEvent.change(document.querySelector('[data-testid="shell.form.field"][data-field-id="name"]') as HTMLInputElement, { target: { value: 'Edited Claims VDB' } })

    expect(onChange).toHaveBeenCalledWith(
      expect.objectContaining({
        kind: 'form.fieldChanged',
        surfaceId: 'virtualDatabase.form',
        value: expect.objectContaining({ name: 'Edited Claims VDB' }),
      }),
    )

    const l2Registry = createRegistry(
      createVirtualDatabaseSurfaceDefinitions(state, {
        kind: 'l2Object',
        l2ObjectId: 'l2-claims-enriched',
        namespaceId: 'ns-billing',
        virtualDatabaseId: 'vdb-owned',
      }),
    )

    rerender(
      <EditorSurfaceHost
        onSecondarySelect={onSecondarySelect}
        registry={l2Registry}
        surfaceId="l2Object.fieldsTable"
      />,
    )
    fireEvent.click(document.querySelector('[data-testid="shell.table.row"][data-row-id="claim_id"]') as HTMLElement)

    expect(screen.getByRole('row', { name: /claim_id/ })).toBeInTheDocument()
    expect(onSecondarySelect).toHaveBeenCalledWith(
      expect.objectContaining({ id: 'claim_id', kind: 'table.row' }),
    )

    rerender(
      <EditorSurfaceHost
        onSecondarySelect={onSecondarySelect}
        registry={l2Registry}
        surfaceId="l2Object.graph"
      />,
    )
    fireEvent.click(document.querySelector('[data-testid="shell.graph.node"][data-node-id="input:CLAIMS"]') as HTMLElement)

    expect(document.querySelector('[data-testid="shell.graph.node"][data-node-id="input:CLAIMS"]') as HTMLElement).toBeInTheDocument()
    expect(onSecondarySelect).toHaveBeenCalledWith(
      expect.objectContaining({ id: 'input:CLAIMS', kind: 'graph.node' }),
    )
  })

})

function createRegistry(definitions: EditorSurfaceDefinition[]) {
  const registry = createEditorSurfaceRegistry()
  registerBuiltInEditorSurfaceHosts(registry)
  definitions.forEach((definition) => registry.registerSurface(definition))
  return registry
}
