import { fireEvent, render, screen, within } from '@testing-library/react'
import React from 'react'
import { describe, expect, it, vi } from 'vitest'
import { SemanticWorkbench } from './SemanticWorkbench'
import type { WorkbenchActivity } from './types'

const activityLabels = [
  ['connections.activity', 'Connections', '🔌'],
  ['metadataCatalog.activity', 'Metadata Catalog', '▦'],
  ['virtualDatabases.activity', 'Virtual Databases', 'DB'],
  ['functionPacks.activity', 'Function Packs', 'ƒ'],
  ['management.activity', 'Management', '⚙'],
] as const

function createActivities(onCommand = vi.fn()): WorkbenchActivity[] {
  return activityLabels.map(([id, label, icon]) => ({
    id,
    label,
    icon: <span aria-hidden="true">{icon}</span>,
    nodes: [
      {
        id: `${id}.root`,
        label,
        commands: [
          { id: `${id}.refresh`, label: `Refresh ${label}`, run: onCommand },
        ],
        children:
          id === 'connections.activity'
            ? [
                {
                  id: 'connection.profile.prod',
                  label: 'Production profile',
                  commands: [
                    { id: 'connection.test', label: 'Test connection', run: onCommand },
                    {
                      disabledReason: 'Requires owner role',
                      id: 'connection.delete',
                      label: 'Delete connection',
                      run: onCommand,
                    },
                  ],
                },
              ]
            : [],
      },
    ],
    renderEditor: ({ selection }) => <div>Selected: {selection.node?.label ?? label}</div>,
    panelTabs: [
      {
        content: <div>{label} output</div>,
        id: `${id}.output`,
        label: 'Output',
      },
    ],
  }))
}

describe('SemanticWorkbench', () => {
  it('renders SemanticShell regions with stable selectors', () => {
    render(<SemanticWorkbench activities={createActivities()} title="LeumitDB" />)

    expect(screen.getByTestId('shell.app')).toBeInTheDocument()
    expect(screen.getByTestId('shell.topBar')).toHaveTextContent('LeumitDB')
    expect(screen.getByTestId('shell.activityBar')).toBeInTheDocument()
    expect(screen.getByTestId('shell.explorerPane')).toBeInTheDocument()
    expect(screen.getByTestId('shell.editorArea')).toHaveTextContent('Selected: Connections')
    expect(screen.getByTestId('shell.panel')).toHaveTextContent('Connections output')
    expect(screen.getByTestId('shell.overlayHost')).toBeInTheDocument()
  })

  it('renders icon-only activity buttons with IDs, labels, titles, and selected state', () => {
    render(<SemanticWorkbench activities={createActivities()} initialActivityId="connections.activity" />)

    const buttons = screen.getAllByTestId('shell.activity.button')
    expect(buttons).toHaveLength(activityLabels.length)

    for (const [id, label] of activityLabels) {
      const button = screen.getByRole('button', { name: label })
      expect(button).toHaveAttribute('data-activity-id', id)
      expect(button).toHaveAttribute('title', label)
      expect(button).not.toHaveTextContent(label)
    }

    expect(screen.getByRole('button', { name: 'Connections' })).toHaveAttribute('aria-pressed', 'true')
    expect(screen.getByRole('button', { name: 'Connections' })).toHaveAttribute('data-selected', 'true')
    expect(screen.getByRole('button', { name: 'Management' })).toHaveAttribute('aria-pressed', 'false')
    expect(screen.getByTestId('shell.settings.button')).toHaveAttribute('title', 'Settings')
  })

  it('renders recursive explorer tree rows and selects a node on click', () => {
    render(<SemanticWorkbench activities={createActivities()} initialActivityId="connections.activity" />)

    const tree = screen.getByRole('tree', { name: 'Connections tree' })
    const rootRow = within(tree).getByRole('treeitem', { name: 'Connections' })
    const childRow = within(tree).getByRole('treeitem', { name: 'Production profile' })

    expect(rootRow).toHaveAttribute('data-node-id', 'connections.activity.root')
    expect(childRow).toHaveAttribute('data-node-id', 'connection.profile.prod')
    expect(rootRow).toHaveAttribute('aria-level', '1')
    expect(childRow).toHaveAttribute('aria-level', '2')

    fireEvent.click(childRow)

    expect(childRow).toHaveAttribute('aria-selected', 'true')
    expect(screen.getByTestId('shell.editorArea')).toHaveTextContent('Selected: Production profile')
  })

  it('reconciles stale default selection when async activity tree data arrives', () => {
    const loadingActivity: WorkbenchActivity = {
      id: 'connections.activity',
      label: 'Connections',
      defaultNodeId: 'connections.root',
      treeNodes: [{ id: 'connections.root', label: 'Connections' }],
      renderEditor: ({ selection }) => <div>Selected: {selection.node?.label}</div>,
    }
    const loadedActivity: WorkbenchActivity = {
      ...loadingActivity,
      defaultNodeId: 'connection.profile.prod',
      treeNodes: [
        {
          id: 'connections.root',
          label: 'Connections',
          children: [{ id: 'connection.profile.prod', label: 'Production profile' }],
        },
      ],
    }

    const { rerender } = render(<SemanticWorkbench activities={[loadingActivity]} initialActivityId="connections.activity" />)
    expect(screen.getByTestId('shell.editorArea')).toHaveTextContent('Selected: Connections')

    rerender(<SemanticWorkbench activities={[loadedActivity]} initialActivityId="connections.activity" />)

    expect(screen.getByRole('treeitem', { name: 'Production profile' })).toHaveAttribute('aria-selected', 'true')
    expect(screen.getByTestId('shell.editorArea')).toHaveTextContent('Selected: Production profile')
  })

  it('opens a ContextMenuHost menu for a tree row on right-click', () => {
    render(<SemanticWorkbench activities={createActivities()} initialActivityId="connections.activity" />)

    fireEvent.contextMenu(screen.getByRole('treeitem', { name: 'Production profile' }), {
      clientX: 42,
      clientY: 64,
    })

    const menu = screen.getByRole('menu')
    expect(menu).toHaveAttribute('data-node-id', 'connection.profile.prod')
    expect(menu).toHaveStyle({ left: '42px', top: '64px' })

    const testItem = within(menu).getByRole('menuitem', { name: 'Test connection' })
    expect(testItem).toHaveAttribute('data-command-id', 'connection.test')

    const disabledItem = within(menu).getByRole('menuitem', { name: /Delete connection/ })
    expect(disabledItem).toHaveAttribute('data-command-id', 'connection.delete')
    expect(disabledItem).toHaveAttribute('aria-disabled', 'true')
    expect(disabledItem).toHaveAttribute('title', 'Requires owner role')
    expect(disabledItem).toHaveTextContent('Requires owner role')
  })

  it('opens a ContextMenuHost menu for a focused tree row on Shift+F10', () => {
    render(<SemanticWorkbench activities={createActivities()} initialActivityId="connections.activity" />)

    const childRow = screen.getByRole('treeitem', { name: 'Production profile' })
    childRow.focus()
    fireEvent.keyDown(childRow, { key: 'F10', shiftKey: true })

    const menu = screen.getByRole('menu')
    expect(menu).toHaveAttribute('data-node-id', 'connection.profile.prod')
    expect(within(menu).getByRole('menuitem', { name: 'Test connection' })).toHaveAttribute(
      'data-command-id',
      'connection.test',
    )
  })

  it('renders product-contributed current-user menu actions and navigates to their target', () => {
    const activities: WorkbenchActivity[] = [
      ...createActivities().filter((activity) => activity.id !== 'management.activity'),
      {
        currentUserMenuActions: [
          {
            id: 'product.users.open',
            label: 'Manage users',
            navigationTarget: {
              activityId: 'management.activity',
              nodeId: 'management.users',
            },
          },
        ],
        defaultNodeId: 'management.maintenance',
        id: 'management.activity',
        label: 'Management',
        nodes: [
          {
            id: 'management.root',
            label: 'Administration',
            children: [
              {
                id: 'management.users',
                label: 'Users',
                renderEditor: () => <div>User management</div>,
              },
              {
                id: 'management.maintenance',
                label: 'Maintenance',
                renderEditor: () => <div>Maintenance</div>,
              },
            ],
          },
        ],
      },
    ]

    render(<SemanticWorkbench activities={activities} currentUserLabel="admin" initialActivityId="connections.activity" />)

    fireEvent.click(screen.getByTestId('shell.currentUserMenu.button'))
    const menu = screen.getByTestId('shell.currentUserMenu.menu')
    expect(within(menu).getByRole('menuitem', { name: 'Manage users' })).toHaveAttribute(
      'data-command-id',
      'product.users.open',
    )

    fireEvent.click(within(menu).getByRole('menuitem', { name: 'Manage users' }))

    expect(screen.getByRole('button', { name: 'Management' })).toHaveAttribute('aria-pressed', 'true')
    expect(screen.getByRole('treeitem', { name: 'Users' })).toHaveAttribute('aria-selected', 'true')
    expect(screen.getByTestId('shell.editorArea')).toHaveTextContent('User management')
  })


  it('opens shell-owned user management from an admin-only top-bar icon without navigating activities', () => {
    render(
      <SemanticWorkbench
        activities={createActivities()}
        currentUserLabel="admin"
        initialActivityId="connections.activity"
        userManagement={{
          canManageUsers: true,
          content: <div data-testid="userManagement.root">User management modal body</div>,
          label: 'Manage users',
          title: 'User management',
        }}
      />,
    )

    expect(screen.getByRole('button', { name: 'Connections' })).toHaveAttribute('aria-pressed', 'true')
    fireEvent.click(screen.getByTestId('shell.userManagement.button'))

    expect(screen.getByTestId('shell.userManagement.overlay')).toBeInTheDocument()
    expect(screen.getByTestId('userManagement.root')).toHaveTextContent('User management modal body')
    expect(screen.getByRole('button', { name: 'Connections', hidden: true })).toHaveAttribute('aria-pressed', 'true')
  })

  it('hides shell-owned user management top-bar icon for non-admin users', () => {
    render(
      <SemanticWorkbench
        activities={createActivities()}
        currentUserLabel="reader"
        userManagement={{
          canManageUsers: false,
          content: <div data-testid="userManagement.root">Forbidden</div>,
          label: 'Manage users',
        }}
      />,
    )

    expect(screen.queryByTestId('shell.userManagement.button')).not.toBeInTheDocument()
  })

  it('does not render the Panel when no tabs or content are contributed', () => {
    const activities: WorkbenchActivity[] = [
      {
        id: 'empty.activity',
        label: 'Empty',
        nodes: [{ id: 'empty.node', label: 'Empty node', renderEditor: () => <div>Empty editor</div> }],
      },
    ]

    render(<SemanticWorkbench activities={activities} />)

    expect(screen.queryByTestId('shell.panel')).not.toBeInTheDocument()
    expect(screen.getByTestId('shell.app')).toHaveClass('shell-root--withoutPanel')
  })

  it('collapses and restores contributed panel tabs without changing activity selection', () => {
    render(<SemanticWorkbench activities={createActivities()} initialActivityId="connections.activity" />)

    expect(screen.getByTestId('shell.panel')).toHaveTextContent('Connections output')
    expect(screen.getByRole('button', { name: 'Connections' })).toHaveAttribute('aria-pressed', 'true')

    fireEvent.click(screen.getByTestId('shell.panel.toggle'))

    expect(screen.getByTestId('shell.panel')).toHaveAttribute('data-collapsed', 'true')
    expect(screen.queryByText('Connections output')).not.toBeInTheDocument()
    expect(screen.getByRole('button', { name: 'Connections' })).toHaveAttribute('aria-pressed', 'true')

    fireEvent.click(screen.getByTestId('shell.panel.toggle'))

    expect(screen.getByTestId('shell.panel')).toHaveAttribute('data-collapsed', 'false')
    expect(screen.getByTestId('shell.panel')).toHaveTextContent('Connections output')
  })


  it('does not dispatch or navigate when a current-user menu target node is missing', () => {
    const onCommand = vi.fn()
    const activities: WorkbenchActivity[] = [
      {
        currentUserMenuActions: [
          {
            id: 'product.users.open',
            label: 'Manage users',
            navigationTarget: { activityId: 'management.activity', nodeId: 'missing.users' },
          },
        ],
        defaultNodeId: 'management.maintenance',
        id: 'management.activity',
        label: 'Management',
        nodes: [{ id: 'management.maintenance', label: 'Maintenance', renderEditor: () => <div>Maintenance</div> }],
      },
    ]

    render(<SemanticWorkbench activities={activities} currentUserLabel="admin" onCommand={onCommand} />)

    fireEvent.click(screen.getByTestId('shell.currentUserMenu.button'))
    fireEvent.click(screen.getByRole('menuitem', { name: 'Manage users' }))

    expect(onCommand).not.toHaveBeenCalled()
    expect(screen.getByRole('treeitem', { name: 'Maintenance' })).toHaveAttribute('aria-selected', 'true')
  })

})
