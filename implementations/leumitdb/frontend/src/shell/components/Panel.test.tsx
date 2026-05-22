import { fireEvent, render, screen, within } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { Panel } from './Panel'

describe('Panel', () => {
  it('activates a panel tab when clicked and renders its content', () => {
    render(
      <Panel
        tabs={[
          { content: <div>Problems content</div>, id: 'problems', label: 'Problems' },
          { content: <div>Output content</div>, id: 'output', label: 'Output' },
        ]}
      />,
    )

    expect(screen.getByText('Problems content')).toBeInTheDocument()
    expect(screen.queryByText('Output content')).not.toBeInTheDocument()

    fireEvent.click(screen.getByRole('tab', { name: 'Output' }))

    expect(screen.getByText('Output content')).toBeInTheDocument()
    expect(screen.queryByText('Problems content')).not.toBeInTheDocument()
    expect(screen.getByRole('tab', { name: 'Output' })).toHaveAttribute('aria-selected', 'true')
    expect(screen.getByRole('tab', { name: 'Problems' })).toHaveAttribute('aria-selected', 'false')
  })

  it('does not activate disabled panel tabs', () => {
    render(
      <Panel
        tabs={[
          { content: <div>Output content</div>, id: 'output', label: 'Output' },
          {
            content: <div>Terminal content</div>,
            disabledReason: 'Terminal is unavailable',
            id: 'terminal',
            label: 'Terminal',
          },
        ]}
      />,
    )

    const tablist = screen.getByRole('tablist', { name: 'Panel tabs' })
    fireEvent.click(within(tablist).getByRole('tab', { name: 'Terminal' }))

    expect(screen.getByText('Output content')).toBeInTheDocument()
    expect(screen.queryByText('Terminal content')).not.toBeInTheDocument()
    expect(screen.getByRole('tab', { name: 'Output' })).toHaveAttribute('aria-selected', 'true')
    expect(screen.getByRole('tab', { name: 'Terminal' })).toHaveAttribute('aria-selected', 'false')
  })

  it('renders active panel content as a tabpanel controlled by the selected tab', () => {
    render(
      <Panel
        tabs={[
          { content: <div>Output content</div>, id: 'output', label: 'Output' },
          { content: <div>Problems content</div>, id: 'problems', label: 'Problems' },
        ]}
      />,
    )

    const selectedTab = screen.getByRole('tab', { name: 'Output' })
    const tabPanel = screen.getByRole('tabpanel')

    expect(tabPanel).toHaveTextContent('Output content')
    expect(selectedTab).toHaveAttribute('aria-controls', tabPanel.id)
    expect(tabPanel).toHaveAttribute('aria-labelledby', selectedTab.id)
  })

  it('collapses and restores panel content through the shell toggle', () => {
    const onCollapseChange = vi.fn()

    const { rerender } = render(
      <Panel
        collapsed={false}
        onCollapseChange={onCollapseChange}
        tabs={[{ content: <div>Output content</div>, id: 'output', label: 'Output' }]}
      />,
    )

    fireEvent.click(screen.getByTestId('shell.panel.toggle'))

    expect(onCollapseChange).toHaveBeenCalledWith(true)

    rerender(
      <Panel
        collapsed
        onCollapseChange={onCollapseChange}
        tabs={[{ content: <div>Output content</div>, id: 'output', label: 'Output' }]}
      />,
    )

    expect(screen.queryByText('Output content')).not.toBeInTheDocument()
    expect(screen.getByTestId('shell.panel.toggle')).toHaveAttribute('aria-expanded', 'false')

    fireEvent.click(screen.getByTestId('shell.panel.toggle'))

    expect(onCollapseChange).toHaveBeenLastCalledWith(false)
  })

  it('resizes the panel with keyboard controls on the separator', () => {
    const onHeightChange = vi.fn()

    render(
      <Panel
        height={280}
        maxHeight={320}
        minHeight={240}
        onHeightChange={onHeightChange}
        tabs={[{ content: <div>Output content</div>, id: 'output', label: 'Output' }]}
      />,
    )

    const separator = screen.getByRole('separator', { name: 'Resize panel' })
    fireEvent.keyDown(separator, { key: 'ArrowUp' })
    fireEvent.keyDown(separator, { key: 'ArrowDown' })
    fireEvent.keyDown(separator, { key: 'End' })
    fireEvent.keyDown(separator, { key: 'Home' })

    expect(onHeightChange).toHaveBeenNthCalledWith(1, 296)
    expect(onHeightChange).toHaveBeenNthCalledWith(2, 264)
    expect(onHeightChange).toHaveBeenNthCalledWith(3, 320)
    expect(onHeightChange).toHaveBeenNthCalledWith(4, 240)
  })
})
