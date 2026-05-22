import { describe, expect, it, vi } from 'vitest'
import {
  assertRegisteredCommandId,
  buildConnectionProfileCommands,
  createLeumitCommandDispatcher,
  isRegisteredCommandId,
  type LeumitCommandDescriptor,
} from './commandRuntime'

describe('LeumitDB command runtime', () => {
  it('accepts registered command IDs before dispatching valid commands', async () => {
    const feedback = vi.fn()
    const run = vi.fn(async () => 'Refresh requested.')
    const dispatch = createLeumitCommandDispatcher({ onFeedback: feedback })

    expect(isRegisteredCommandId('refreshConnectionProfiles')).toBe(true)
    expect(() => assertRegisteredCommandId('refreshConnectionProfiles')).not.toThrow()

    await dispatch({
      id: 'refreshConnectionProfiles',
      label: 'Refresh',
      run,
      sourceRegion: 'explorer.contextMenu',
    })

    expect(run).toHaveBeenCalledOnce()
    expect(feedback).toHaveBeenCalledWith({
      commandId: 'refreshConnectionProfiles',
      message: 'Refresh requested.',
      tone: 'success',
    })
  })

  it('rejects unregistered command IDs before running handlers or reporting success', async () => {
    const feedback = vi.fn()
    const run = vi.fn(async () => 'Unexpected success.')
    const dispatch = createLeumitCommandDispatcher({ onFeedback: feedback })

    expect(isRegisteredCommandId('unknown.command')).toBe(false)
    await expect(
      dispatch({
        id: 'unknown.command',
        label: 'Unknown command',
        run,
        sourceRegion: 'editor.commandBar',
      }),
    ).rejects.toThrow('Unregistered LeumitDB command id: unknown.command')

    expect(run).not.toHaveBeenCalled()
    expect(feedback).not.toHaveBeenCalledWith(
      expect.objectContaining({ tone: 'success' }),
    )
  })

  it('builds only registered connection profile commands', () => {
    const profile = {
      activeRuntimeConnection: false,
      id: 'profile-prod',
      name: 'PROD-AS400',
    }

    const commands = buildConnectionProfileCommands({
      profile,
      sourceRegion: 'editor.commandBar',
    })

    expect(commands.map((command) => command.id)).toEqual([
      'commands.ibmi.connection.test',
      'connectConnectionProfile',
      'disconnectConnectionProfile',
      'deleteConnectionProfile',
    ])
    expect(commands.every((command) => isRegisteredCommandId(command.id))).toBe(true)
    expect(() => commands.forEach((command) => assertRegisteredCommandId(command.id))).not.toThrow()
  })

  it('uses identical connection profile command IDs for context menus and editor command bars', () => {
    const profile = {
      activeRuntimeConnection: false,
      id: 'profile-prod',
      name: 'PROD-AS400',
    }

    const contextMenuIds = buildConnectionProfileCommands({
      profile,
      sourceRegion: 'explorer.contextMenu',
    }).map((command) => command.id)
    const commandBarIds = buildConnectionProfileCommands({
      profile,
      sourceRegion: 'editor.commandBar',
    }).map((command) => command.id)

    expect(commandBarIds).toEqual([
      'commands.ibmi.connection.test',
      'connectConnectionProfile',
      'disconnectConnectionProfile',
      'deleteConnectionProfile',
    ])
    expect(contextMenuIds).toEqual(commandBarIds)
  })

  it('dispatches command handlers and rejects registered commands that lack executable bindings', async () => {
    const feedback = vi.fn()
    const run = vi.fn(async () => 'Connection test passed.')
    const dispatch = createLeumitCommandDispatcher({ onFeedback: feedback })
    const handledCommand: LeumitCommandDescriptor = {
      id: 'commands.ibmi.connection.test',
      label: 'Test',
      run,
      sourceRegion: 'editor.commandBar',
    }
    const unboundCommand: LeumitCommandDescriptor = {
      id: 'functionPacks.install',
      label: 'Install function pack',
      sourceRegion: 'editor.commandBar',
    }

    await dispatch(handledCommand)
    await expect(dispatch(unboundCommand)).rejects.toThrow(
      'Registered LeumitDB command "functionPacks.install" has no executable binding.',
    )

    expect(run).toHaveBeenCalledOnce()
    expect(feedback).toHaveBeenCalledWith({
      commandId: 'commands.ibmi.connection.test',
      message: 'Connection test passed.',
      tone: 'success',
    })
  })

  it('does not run disabled commands and surfaces the disabled reason', async () => {
    const feedback = vi.fn()
    const run = vi.fn()
    const dispatch = createLeumitCommandDispatcher({ onFeedback: feedback })

    await dispatch({
      disabledReason: 'Command is inactive for the selected surface.',
      id: 'functionPacks.install',
      label: 'Install function pack',
      run,
      sourceRegion: 'editor.commandBar',
    })

    expect(run).not.toHaveBeenCalled()
    expect(feedback).toHaveBeenCalledWith({
      commandId: 'functionPacks.install',
      message: 'Command is inactive for the selected surface.',
      tone: 'warning',
    })
  })
})
