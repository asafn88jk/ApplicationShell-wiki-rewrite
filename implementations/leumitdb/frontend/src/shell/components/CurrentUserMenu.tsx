import { useState, type ReactNode } from 'react'
import { Button } from '../ui'
import type { WorkbenchCurrentUserMenuAction } from '../workbench/types'

type CurrentUserMenuProps = {
  actions?: WorkbenchCurrentUserMenuAction[]
  currentUserLabel?: ReactNode
  onAction?: (action: WorkbenchCurrentUserMenuAction) => Promise<void> | void
  onLogout?: () => Promise<void> | void
}

export function CurrentUserMenu({
  actions = [],
  currentUserLabel,
  onAction,
  onLogout,
}: CurrentUserMenuProps) {
  const [isOpen, setIsOpen] = useState(false)
  const label = currentUserLabel ?? 'Current user'

  return (
    <div className="shell-session" data-testid="shell.currentUserMenu">
      <Button
        aria-expanded={isOpen}
        aria-haspopup="menu"
        data-testid="shell.currentUserMenu.button"
        onClick={() => setIsOpen((current) => !current)}
        size="sm"
        variant="secondary"
      >
        {label}
      </Button>
      {isOpen ? (
        <div className="shell-sessionMenu" data-testid="shell.currentUserMenu.menu" role="menu">
          {actions.map((action) => (
            <Button
              commandId={action.id}
              data-testid="shell.command.button"
              disabled={Boolean(action.disabled || action.disabledReason)}
              onClick={() => {
                if (action.disabled || action.disabledReason) {
                  return
                }

                void onAction?.(action)
                setIsOpen(false)
              }}
              role="menuitem"
              size="sm"
              title={action.disabledReason ?? action.title ?? action.label}
              variant="ghost"
              key={action.id}
            >
              {action.icon}
              {action.label}
            </Button>
          ))}
          {onLogout ? (
            <Button
              commandId="shell.auth.signOut"
              data-testid="shell.command.button"
              onClick={() => {
                setIsOpen(false)
                void onLogout()
              }}
              role="menuitem"
              size="sm"
              variant="ghost"
            >
              Sign out
            </Button>
          ) : null}
        </div>
      ) : null}
    </div>
  )
}
