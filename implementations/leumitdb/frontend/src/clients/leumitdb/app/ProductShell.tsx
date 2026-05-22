import type { AuthenticatedUser } from '../api/auth'
import { SemanticWorkbench } from '../../../shell/public-api'
import { useLeumitWorkbenchModel } from './leumitWorkbenchModel'

type ProductShellProps = {
  currentUser: AuthenticatedUser
  onLogout: () => Promise<void>
}

export function ProductShell({ currentUser, onLogout }: ProductShellProps) {
  const { activities, onCommand, overlay, panelTabs, userManagement } = useLeumitWorkbenchModel({ currentUser })

  return (
    <SemanticWorkbench
      activities={activities}
      currentUserLabel={currentUser.username}
      onCommand={onCommand}
      onLogout={onLogout}
      overlay={overlay}
      panelTabs={panelTabs}
      productName="LeumitDB"
      productSubtitle="SemanticShell workbench"
      userManagement={userManagement}
    />
  )
}
