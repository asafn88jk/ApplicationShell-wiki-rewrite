import { render } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import { FormDetailsSurfaceHost } from '../../../../shell/public-api'
import {
  buildConnectionOperationOverlay,
  buildConnectionProfileEditor,
  buildConnectionsActivity,
  buildConnectionsTree,
  canCloseConnectionOperationOverlay,
} from './index'
import type { ConnectionProfileView } from './index'

const prodProfile: ConnectionProfileView = {
  activeRuntimeConnection: true,
  defaultSchema: 'CLAIMS',
  host: 'prod-as400.local',
  ibmiUsername: 'LEUMITAPP',
  id: 'profile-prod',
  name: 'PROD-AS400',
  ownerUserId: 'user-1',
  ownerUsername: 'avuser',
  passwordSet: true,
  tlsEnabled: true,
}

const devProfile: ConnectionProfileView = {
  ...prodProfile,
  activeRuntimeConnection: false,
  defaultSchema: 'DEVLIB',
  host: 'dev-as400.local',
  id: 'profile-dev',
  name: 'DEV-AS400',
  tlsEnabled: false,
}

describe('connections contribution', () => {
  it('declares the Connections activity metadata and profile-only tree nodes', () => {
    const activity = buildConnectionsActivity()
    const tree = buildConnectionsTree([prodProfile, devProfile], 'profile-dev')

    expect(activity).toMatchObject({
      activityId: 'connections.activity',
      explorerId: 'connections.explorer',
      label: 'Connections',
    })
    expect(tree.header).toBe('Connections')
    expect(tree.selectedNodeId).toBe('connectionProfile:profile-dev')
    expect(tree.nodes).toHaveLength(2)
    expect(tree.nodes.every((node) => node.kind === 'connectionProfile')).toBe(true)
    expect(tree.nodes.every((node) => node.children == null)).toBe(true)
    expect(tree.nodes.map((node) => node.labelText)).toEqual(['PROD-AS400', 'DEV-AS400'])
    expect(tree.nodes[0]).not.toMatchObject({
      host: prodProfile.host,
      defaultSchema: prodProfile.defaultSchema,
    })
  })

  it('builds a selected profile contextual form-details editor with command state', () => {
    const editor = buildConnectionProfileEditor({
      draft: prodProfile,
      isDirty: false,
      profile: prodProfile,
    })

    expect(editor.id).toBe('connectionProfile.form:profile-prod')
    expect(editor.kind).toBe('form-details')
    expect(editor.title).toBe('Connection profile: PROD-AS400')
    expect(editor.model.bindingId).toBe('connectionProfile.form')
    expect(editor.model.runtime).toMatchObject({
      activeRuntimeConnection: true,
      derivedJdbcPort: 9471,
      effectiveJdbcUrl: 'jdbc:as400://prod-as400.local:9471/CLAIMS',
    })
    expect(editor.actions?.map((action) => action.id)).toEqual([
      'updateConnectionProfile',
      'commands.ibmi.connection.test',
      'connectConnectionProfile',
      'disconnectConnectionProfile',
      'deleteConnectionProfile',
    ])
    expect(editor.actions?.find((action) => action.id === 'connectConnectionProfile')).toMatchObject({
      disabled: true,
      disabledReason: 'Profile is already active.',
    })
    expect(editor.actions?.find((action) => action.id === 'disconnectConnectionProfile')).toMatchObject({
      disabled: false,
    })
  })

  it('renders validation errors next to the owning profile fields', () => {
    const invalidDraft: ConnectionProfileView = {
      ...prodProfile,
      defaultSchema: '',
      host: '',
      ibmiUsername: '',
      name: '',
      passwordSet: false,
    }
    const editor = buildConnectionProfileEditor({
      draft: invalidDraft,
      isDirty: true,
      profile: prodProfile,
    })

    render(<FormDetailsSurfaceHost definition={editor} />)

    expect(document.querySelector('[data-field-id="name"] [role="alert"]')).toHaveTextContent('Name is required.')
    expect(document.querySelector('[data-field-id="host"] [role="alert"]')).toHaveTextContent('Host is required.')
    expect(document.querySelector('[data-field-id="defaultSchema"] [role="alert"]')).toBeNull()
    expect(document.querySelector('[data-field-id="ibmiUsername"] [role="alert"]')).toHaveTextContent('IBM i username is required.')
    expect(document.querySelector('[data-field-id="ibmiPassword"] [role="alert"]')).toHaveTextContent('IBM i password is required.')
    expect(editor.actions?.find((action) => action.id === 'updateConnectionProfile')).toMatchObject({
      disabled: true,
      disabledReason: 'Fix profile validation errors before saving.',
    })
    expect(editor.actions?.find((action) => action.id === 'commands.ibmi.connection.test')).toMatchObject({
      disabled: true,
      disabledReason: 'Complete required profile fields before testing.',
    })
  })

  it('creates a blocking connection overlay with safe progress and terminal close policy', () => {
    const overlay = buildConnectionOperationOverlay({
      commandId: 'connectConnectionProfile',
      operationId: 'operation-1',
      profile: prodProfile,
      progressLabel: 'Opening socket',
    })

    expect(overlay).toMatchObject({
      activityId: 'connections.activity',
      closePolicy: 'blocked-while-running',
      commandId: 'connectConnectionProfile',
      operationId: 'operation-1',
      running: true,
      title: 'Connect PROD-AS400',
    })
    expect(overlay.description).toBe('prod-as400.local - CLAIMS - TLS - jdbc:as400://prod-as400.local:9471/CLAIMS')
    expect(overlay.progress).toMatchObject({
      label: 'Opening socket',
      value: null,
    })
    expect(overlay.logs.map((entry) => entry.message).join('\n')).not.toMatch(/password|pwd/i)
    expect(canCloseConnectionOperationOverlay(overlay)).toBe(false)
    expect(canCloseConnectionOperationOverlay({ ...overlay, running: false })).toBe(true)
  })
})
