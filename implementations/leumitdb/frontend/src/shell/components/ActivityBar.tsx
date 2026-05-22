import type { ReactNode } from 'react'
import { ShellSettingsIcon } from '../icons'
import type { WorkbenchActivity } from '../workbench/types'

type ActivityBarProps = {
  activeActivityId?: string
  activities?: WorkbenchActivity[]
  children?: ReactNode
  onActivitySelect?: (activityId: string) => void
  onSettingsClick?: () => void
  settingsLabel?: string
}

function fallbackActivityIcon(label: string) {
  return label
    .split(/\s+/)
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase())
    .join('')
}

export function ActivityBar({
  activeActivityId,
  activities = [],
  children,
  onActivitySelect,
  onSettingsClick,
  settingsLabel = 'Settings',
}: ActivityBarProps) {
  return (
    <nav className="shell-activityBar" data-testid="shell.activityBar" aria-label="Activities">
      <div className="shell-regionLabel" aria-hidden="true">
        AB
      </div>
      <div className="shell-regionBody shell-activityButtons">
        {activities.length > 0
          ? activities.map((activity) => {
              const selected = activity.id === activeActivityId

              return (
                <button
                  aria-current={selected ? 'page' : undefined}
                  aria-label={activity.label}
                  aria-pressed={selected}
                  className="shell-iconButton shell-activityButton"
                  data-activity-id={activity.id}
                  data-selected={selected ? 'true' : 'false'}
                  data-testid="shell.activity.button"
                  key={activity.id}
                  onClick={() => onActivitySelect?.(activity.id)}
                  title={activity.title ?? activity.label}
                  type="button"
                >
                  <span aria-hidden="true" className="shell-activityIcon">
                    {activity.icon ?? fallbackActivityIcon(activity.label)}
                  </span>
                </button>
              )
            })
          : children}
      </div>
      <button
        className="shell-iconButton shell-settingsButton"
        data-testid="shell.settings.button"
        onClick={onSettingsClick}
        title={settingsLabel}
        type="button"
        aria-label={settingsLabel}
      >
        <ShellSettingsIcon aria-hidden="true" size={16} />
      </button>
    </nav>
  )
}
