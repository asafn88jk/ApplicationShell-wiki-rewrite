import { useEffect, useRef, useState, type ReactNode } from 'react'
import { SettingsModal } from '../settings'
import { Dialog } from '../ui'
import { ThemeProvider } from '../theme'
import type { WorkbenchUserManagementConfig } from '../workbench/types'

type OverlayHostProps = {
  children?: ReactNode
  userManagement?: WorkbenchUserManagementConfig
}

export function OverlayHost({ children, userManagement }: OverlayHostProps) {
  const hostRef = useRef<HTMLDivElement | null>(null)
  const [isSettingsOpen, setIsSettingsOpen] = useState(false)
  const [isUserManagementOpen, setIsUserManagementOpen] = useState(false)
  const [rootElement, setRootElement] = useState<HTMLElement | null>(null)

  useEffect(() => {
    setRootElement(hostRef.current?.closest<HTMLElement>('.shell-root') ?? null)
  }, [])

  useEffect(() => {
    const onDocumentClick = (event: MouseEvent) => {
      const target = event.target

      if (!(target instanceof Element)) {
        return
      }

      if (target.closest('.shell-settingsButton')) {
        setIsSettingsOpen(true)
      }

      if (target.closest('.shell-userManagementButton')) {
        setIsUserManagementOpen(true)
      }
    }

    document.addEventListener('click', onDocumentClick)
    return () => document.removeEventListener('click', onDocumentClick)
  }, [])

  useEffect(() => {
    if (!isSettingsOpen && !isUserManagementOpen) {
      return undefined
    }

    const onKeyDown = (event: KeyboardEvent) => {
      if (event.key === 'Escape') {
        setIsSettingsOpen(false)
        setIsUserManagementOpen(false)
      }
    }

    document.addEventListener('keydown', onKeyDown)
    return () => document.removeEventListener('keydown', onKeyDown)
  }, [isSettingsOpen, isUserManagementOpen])

  return (
    <ThemeProvider rootElement={rootElement}>
      <div
        className="shell-overlayHost"
        data-blocking={isSettingsOpen || isUserManagementOpen}
        data-testid="shell.overlayHost"
        aria-live="polite"
        ref={hostRef}
      >
        {children}
        {isUserManagementOpen && userManagement?.canManageUsers ? (
          <Dialog
            closeLabel="Close user management"
            contentClassName="shell-userManagementDialog"
            data-testid="shell.userManagement.overlay"
            description={userManagement.description ?? 'Manage shell user accounts, access state, and administrator privileges.'}
            onOpenChange={setIsUserManagementOpen}
            open={isUserManagementOpen}
            title={userManagement.title ?? userManagement.label ?? 'User management'}
          >
            {userManagement.content}
          </Dialog>
        ) : null}
        {isSettingsOpen ? (
          <div className="shell-settingsOverlay" data-testid="shell.settingsOverlay">
            <button
              aria-label="Close settings"
              className="shell-settingsOverlay__backdrop"
              data-testid="shell.settingsOverlay.backdrop"
              onClick={() => setIsSettingsOpen(false)}
              type="button"
            />
            <SettingsModal onClose={() => setIsSettingsOpen(false)} />
          </div>
        ) : null}
      </div>
    </ThemeProvider>
  )
}
