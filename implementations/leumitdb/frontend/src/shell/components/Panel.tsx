import { useEffect, useId, useState, type KeyboardEvent, type ReactNode } from 'react'
import type { WorkbenchPanelTab, WorkbenchSelection } from '../workbench/types'

type PanelProps = {
  activeTabId?: string
  collapsed?: boolean
  children?: ReactNode
  height?: number
  maxHeight?: number
  minHeight?: number
  onActiveTabChange?: (tabId: string) => void
  onCollapseChange?: (collapsed: boolean) => void
  onHeightChange?: (height: number) => void
  selection?: WorkbenchSelection
  tabs?: WorkbenchPanelTab[]
}

function getSelectableTab(tabs: WorkbenchPanelTab[], tabId?: string): WorkbenchPanelTab | undefined {
  const requestedTab = tabs.find((tab) => tab.id === tabId && !tab.disabledReason)
  return requestedTab ?? tabs.find((tab) => !tab.disabledReason) ?? tabs[0]
}

function clampHeight(height: number, minHeight: number, maxHeight: number) {
  return Math.min(Math.max(height, minHeight), maxHeight)
}

export function Panel({
  activeTabId,
  children,
  collapsed = false,
  height = 280,
  maxHeight = 520,
  minHeight = 180,
  onActiveTabChange,
  onCollapseChange,
  onHeightChange,
  selection,
  tabs = [],
}: PanelProps) {
  const [selectedTabId, setSelectedTabId] = useState(() => getSelectableTab(tabs, activeTabId)?.id)
  const panelId = useId()

  useEffect(() => {
    setSelectedTabId((currentTabId) => getSelectableTab(tabs, activeTabId ?? currentTabId)?.id)
  }, [activeTabId, tabs])

  if (tabs.length === 0 && children == null) {
    return null
  }

  const activeTab = getSelectableTab(tabs, selectedTabId)
  const activeContent = activeTab ? (activeTab.content ?? (selection ? activeTab.render?.(selection) : null)) : null
  const tabPanelId = `${panelId}-tabpanel`
  const activeTabControlId = activeTab ? `${panelId}-tab-${activeTab.id}` : undefined
  const resolvedHeight = clampHeight(height, minHeight, maxHeight)

  const changeHeight = (nextHeight: number) => {
    onHeightChange?.(clampHeight(nextHeight, minHeight, maxHeight))
  }

  const startResize = (clientY: number) => {
    const startY = clientY
    const startHeight = resolvedHeight

    const onPointerMove = (event: PointerEvent) => {
      event.preventDefault()
      changeHeight(startHeight + (startY - event.clientY))
    }

    const onPointerUp = () => {
      window.removeEventListener('pointermove', onPointerMove)
      window.removeEventListener('pointerup', onPointerUp)
    }

    window.addEventListener('pointermove', onPointerMove)
    window.addEventListener('pointerup', onPointerUp)
  }

  const resizeWithKeyboard = (event: KeyboardEvent<HTMLButtonElement>) => {
    if (event.key === 'ArrowUp') {
      event.preventDefault()
      changeHeight(resolvedHeight + 16)
    } else if (event.key === 'ArrowDown') {
      event.preventDefault()
      changeHeight(resolvedHeight - 16)
    } else if (event.key === 'Home') {
      event.preventDefault()
      changeHeight(minHeight)
    } else if (event.key === 'End') {
      event.preventDefault()
      changeHeight(maxHeight)
    }
  }

  return (
    <footer
      aria-label="Panel"
      className={collapsed ? 'shell-panel shell-panel--collapsed' : 'shell-panel'}
      data-collapsed={collapsed ? 'true' : 'false'}
      data-testid="shell.panel"
    >
      <button
        aria-label="Resize panel"
        aria-orientation="horizontal"
        aria-valuemax={maxHeight}
        aria-valuemin={minHeight}
        aria-valuenow={resolvedHeight}
        className="shell-panelResizeHandle"
        data-testid="shell.panel.resizeHandle"
        disabled={collapsed}
        onKeyDown={resizeWithKeyboard}
        onPointerDown={(event) => {
          event.preventDefault()
          startResize(event.clientY)
        }}
        role="separator"
        title="Drag or use arrow keys to resize the panel"
        type="button"
      />
      <div className="shell-panelTabs" role={tabs.length > 0 ? 'tablist' : undefined} aria-label="Panel tabs">
        {tabs.map((tab) => {
          const selected = tab.id === activeTab?.id

          return (
            <button
              aria-controls={selected ? tabPanelId : undefined}
              aria-disabled={Boolean(tab.disabledReason)}
              aria-selected={selected}
              className="shell-panelTab"
              data-panel-id={tab.id}
              data-testid="shell.panel.tab"
              disabled={Boolean(tab.disabledReason)}
              id={`${panelId}-tab-${tab.id}`}
              key={tab.id}
              onClick={() => {
                if (tab.disabledReason) {
                  return
                }

                setSelectedTabId(tab.id)
                onActiveTabChange?.(tab.id)
              }}
              role="tab"
              title={tab.disabledReason ?? tab.label}
              type="button"
            >
              <span>{tab.label}</span>
              {tab.badge ? <span className="shell-panelTab__badge">{tab.badge}</span> : null}
            </button>
          )
        })}
        <button
          aria-expanded={!collapsed}
          aria-label={collapsed ? 'Show panel' : 'Hide panel'}
          className="shell-panelToggle"
          data-testid="shell.panel.toggle"
          onClick={() => onCollapseChange?.(!collapsed)}
          title={collapsed ? 'Show panel' : 'Hide panel'}
          type="button"
        >
          {collapsed ? 'Show' : 'Hide'}
        </button>
      </div>
      {collapsed ? null : (
        <div
          aria-labelledby={activeTabControlId}
          className="shell-panelBody"
          data-testid="shell.panel.body"
          id={tabPanelId}
          role={tabs.length > 0 ? 'tabpanel' : undefined}
        >
          {activeContent ?? children}
        </div>
      )}
    </footer>
  )
}
