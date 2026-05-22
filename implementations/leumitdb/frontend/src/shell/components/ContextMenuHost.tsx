import { useCallback, useEffect, useRef } from 'react'
import type { ContextMenuState, WorkbenchCommand, WorkbenchSelection } from '../workbench/types'

type ContextMenuHostProps = {
  onClose: () => void
  onCommand?: (command: WorkbenchCommand, selection: WorkbenchSelection) => Promise<void> | void
  restoreFocus?: (sourceElement: HTMLElement | null | undefined) => void
  state: ContextMenuState | null
}

export function ContextMenuHost({ onClose, onCommand, restoreFocus, state }: ContextMenuHostProps) {
  const menuRef = useRef<HTMLDivElement | null>(null)

  const close = useCallback(() => {
    const sourceElement = state?.sourceElement
    onClose()
    restoreFocus?.(sourceElement)
    sourceElement?.focus()
  }, [onClose, restoreFocus, state])

  useEffect(() => {
    if (!state) {
      return undefined
    }

    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        event.preventDefault()
        close()
      }
    }

    document.addEventListener('keydown', onKeyDown)
    return () => document.removeEventListener('keydown', onKeyDown)
  }, [close, state])

  useEffect(() => {
    if (!state) {
      return undefined
    }

    const onOutsidePointer = (event: PointerEvent | MouseEvent) => {
      const target = event.target

      if (target instanceof Node && menuRef.current?.contains(target)) {
        return
      }

      close()
    }

    document.addEventListener('pointerdown', onOutsidePointer)
    document.addEventListener('mousedown', onOutsidePointer)
    return () => {
      document.removeEventListener('pointerdown', onOutsidePointer)
      document.removeEventListener('mousedown', onOutsidePointer)
    }
  }, [close, state])

  if (!state) {
    return null
  }

  const runCommand = (command: WorkbenchCommand) => {
    if (command.disabled || command.disabledReason) {
      return
    }

    const result = onCommand ? onCommand(command, state.selection) : command.run?.({ command, selection: state.selection })
    void Promise.resolve(result).finally(close).catch(() => undefined)
  }

  return (
    <div
      aria-label={`${state.selection.node?.label ?? state.selection.activity?.label ?? 'Workbench'} context menu`}
      className="shell-contextMenu"
      data-activity-id={state.selection.activityId}
      data-node-id={state.selection.nodeId}
      ref={menuRef}
      role="menu"
      style={{ left: state.x, top: state.y }}
    >
      {state.commands.length > 0 ? (
        state.commands.map((command) => {
          const disabled = Boolean(command.disabled || command.disabledReason)

          return (
            <button
              aria-disabled={disabled}
              className="shell-contextMenu__item"
              data-command-id={command.id}
              data-testid="shell.command.button"
              disabled={disabled}
              key={command.id}
              onClick={() => runCommand(command)}
              role="menuitem"
              title={command.disabledReason ?? command.title ?? command.label}
              type="button"
            >
              {command.icon ? (
                <span aria-hidden="true" className="shell-contextMenu__icon">
                  {command.icon}
                </span>
              ) : null}
              <span className="shell-contextMenu__label">{command.label}</span>
              {command.disabledReason ? (
                <span className="shell-contextMenu__disabledReason">{command.disabledReason}</span>
              ) : null}
            </button>
          )
        })
      ) : (
        <div className="shell-contextMenu__empty" role="menuitem" aria-disabled="true">
          No commands available
        </div>
      )}
    </div>
  )
}
