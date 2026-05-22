import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import {
  EditorSurfaceHost,
  createEditorSurfaceRegistry,
  registerBuiltInEditorSurfaceHosts,
} from '../../../../shell/public-api'
import type { EditorSurfaceDefinition } from '../../../../shell/public-api'
import {
  METADATA_CATALOG_ACTIVITY_ID,
  METADATA_SET_EDITOR_VARIANTS,
  buildMetadataCatalogTree,
  buildMetadataObjectsTableModel,
  createMetadataCatalogSurfaceDefinitions,
  createMetadataSetSurfaceDefinition,
  flattenMetadataCatalogTreeIds,
} from './index'
import type { MetadataCatalogState } from './index'

const state: MetadataCatalogState = {
  activeConnectionId: null,
  metadataSets: [
    {
      id: 'default',
      inputSqlNames: ['CRM.CUSTOMER', 'CRM.INVOICE_IX'],
      objectIds: ['customer', 'invoice', 'customer_ix'],
      ownerUserId: 'admin',
      status: 'default',
      title: 'Default L0 catalog',
    },
    {
      id: 'draft-a',
      inputSqlNames: ['FIN.ACCOUNT'],
      objectIds: ['account'],
      ownerUserId: 'user-1',
      status: 'draft',
      title: 'My Drafts Catalog',
    },
    {
      id: 'published-a',
      inputSqlNames: ['CRM.CUSTOMER', 'CRM.ORDER'],
      objectIds: ['customer', 'order'],
      ownerUserId: 'user-2',
      status: 'published',
      title: 'Published Customer Catalog',
    },
  ],
  objects: [
    {
      columnCount: 126,
      description: 'Customer master record',
      id: 'customer',
      kind: 'table',
      namespaceId: 'sales',
      sqlName: 'CRM.CUSTOMER',
      status: 'ready',
    },
    {
      columnCount: 42,
      description: 'Invoice summary view',
      id: 'invoice',
      kind: 'view',
      namespaceId: 'sales',
      sqlName: 'CRM.INVOICE_SUMMARY',
      status: 'stale',
    },
    {
      columnCount: 0,
      description: 'Index imported as table key tuple detail',
      id: 'customer_ix',
      kind: 'index',
      namespaceId: 'sales',
      sqlName: 'CRM.CUSTOMER_IX',
      status: 'ready',
    },
    {
      columnCount: 18,
      description: 'Order staging table without namespace',
      id: 'order',
      kind: 'table',
      sqlName: 'CRM.ORDER_STAGING',
      status: 'blocked',
    },
    {
      columnCount: 12,
      description: 'Account lookup',
      id: 'account',
      kind: 'table',
      namespaceId: 'finance',
      sqlName: 'FIN.ACCOUNT',
      status: 'ready',
    },
  ],
  relationships: [{ id: 'rel-1', label: 'customer to invoice', sourceObjectId: 'customer', targetObjectId: 'invoice' }],
  schemaNamespaces: [
    { id: 'sales', name: 'Sales', setId: 'default' },
    { id: 'finance', name: 'Finance', setId: 'draft-a' },
  ],
}

describe('metadata catalog contribution', () => {
  it('projects metadata sets and one-level namespaces while excluding input names and indexes', () => {
    const tree = buildMetadataCatalogTree(state)
    const ids = flattenMetadataCatalogTreeIds(tree)

    expect(tree.map((node) => node.id)).toEqual(['group:default', 'group:drafts', 'group:published'])
    expect(ids).toContain('metadataSet:default')
    expect(ids).toContain('schemaNamespace:default:sales')
    expect(ids).toContain('importedObject:default:customer')
    expect(ids).toContain('importedObject:default:invoice')
    expect(ids).not.toContain('inputSqlName:default:CRM.CUSTOMER')
    expect(ids).not.toContain('importedObject:default:customer_ix')
    expect(ids).toContain('importedObject:published-a:order')
  })

  it('keeps input SQL names in metadata set editor descriptions and disables import or refresh without a connection', () => {
    const definition = createMetadataSetSurfaceDefinition(state, 'default', 'metadataSet.graph')

    expect(definition.id).toBe('metadataSet.graph')
    expect(definition.kind).toBe('graph')
    expect(definition.description).toContain('Inputs: CRM.CUSTOMER, CRM.INVOICE_IX')
    expect(definition.actions?.find((action) => action.id === 'commands.ibmi.metadata.import')).toMatchObject({
      disabled: true,
      disabledReason: 'Connect to an active runtime connection before importing metadata.',
    })
    expect(definition.actions?.find((action) => action.id === 'refreshMetadata')).toMatchObject({
      disabled: true,
      disabledReason: 'Connect to an active runtime connection before refreshing metadata.',
    })
  })

  it('builds a filterable wide-record objects table model', () => {
    const model = buildMetadataObjectsTableModel(state, 'default', {
      kind: 'table',
      namespaceId: 'sales',
      query: 'customer master',
      sort: 'name',
    })

    expect(model.rows).toEqual([
      expect.objectContaining({
        columnCount: 126,
        description: 'Customer master record',
        id: 'customer',
        namespaceName: 'Sales',
        sqlName: 'CRM.CUSTOMER',
      }),
    ])
    expect(model.columns.map((column) => column.id)).toEqual([
      'sqlName',
      'kind',
      'namespaceName',
      'status',
      'columnCount',
      'description',
    ])
    expect(model.filters).toEqual([
      expect.objectContaining({ id: 'searchObjects', value: 'customer master' }),
      expect.objectContaining({ id: 'kind', value: 'table' }),
      expect.objectContaining({ id: 'namespace', value: 'sales' }),
      expect.objectContaining({ id: 'status', value: 'all' }),
      expect.objectContaining({ id: 'namespaceOptions', value: ['all', 'unassigned', 'sales'] }),
    ])
  })

  it('registers graph and objects editor variants without shared shell edits', () => {
    const registry = createRegistry(createMetadataCatalogSurfaceDefinitions(state))

    expect(METADATA_CATALOG_ACTIVITY_ID).toBe('metadataCatalog.activity')
    expect(METADATA_SET_EDITOR_VARIANTS).toEqual([
      { id: 'metadataSet.graph', kind: 'graph', label: 'Graph' },
      { id: 'metadataSet.objectsTable', kind: 'table', label: 'Objects' },
    ])
    expect(registry.getSurface('metadataSet.graph')?.kind).toBe('graph')
    expect(registry.getSurface('metadataSet.objectsTable')?.kind).toBe('table')
  })

  it('renders declarative graph and object surfaces through shell hosts', () => {
    const onCommand = vi.fn()
    const registry = createRegistry(createMetadataCatalogSurfaceDefinitions(state, 'default'))

    const { rerender } = render(
      <EditorSurfaceHost onCommand={onCommand} registry={registry} surfaceId="metadataSet.graph" />,
    )

    expect(screen.getByTestId('graph-surface')).toBeInTheDocument()
    expect(screen.getAllByText('CRM.CUSTOMER').length).toBeGreaterThan(0)

    rerender(<EditorSurfaceHost onCommand={onCommand} registry={registry} surfaceId="metadataSet.objectsTable" />)

    expect(screen.getByRole('columnheader', { name: 'Columns' })).toBeInTheDocument()
    fireEvent.click(screen.getByRole('button', { name: 'Import metadata' }))
    expect(onCommand).not.toHaveBeenCalled()
  })
})

function createRegistry(definitions: EditorSurfaceDefinition[]) {
  const registry = createEditorSurfaceRegistry()
  registerBuiltInEditorSurfaceHosts(registry)
  definitions.forEach((definition) => registry.registerSurface(definition))
  return registry
}
