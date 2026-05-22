import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it, vi } from 'vitest'
import { OperationDialog, type ShellOperationDialogModel } from './OperationDialog'

const operation: ShellOperationDialogModel = {
  actionLabel: 'IBM i test operation',
  description: 'IBMI_CONNECTION_UNREACHABLE',
  diagnosticsTarget: 'ibmi://pub400.com/ASAFN881',
  facts: [
    { label: 'Host', value: 'pub400.com' },
    { label: 'IBM i user', value: 'ASAFN88' },
  ],
  id: 'operation-1',
  logs: [{ id: 'log-1', level: 'error', message: 'JT400 socket open failed', source: 'jt400' }],
  message: 'IBM i connection failed. Check host, TLS, and network.',
  properties: [
    {
      entries: {
        password: '<redacted>',
        user: 'ASAFN88',
      },
      id: 'jdbc',
      title: 'Effective JDBC properties',
    },
  ],
  status: 'FAILED',
  steps: [{ elapsedMs: 12, id: 'step-1', message: 'Driver loaded', phase: 'driver-load', status: 'SUCCEEDED' }],
  testId: 'dialog.ibmi.connect.progress',
  title: 'TEST · PUB400',
  tone: 'error',
  closePolicy: 'blocked-while-running',
}

describe('OperationDialog', () => {
  it('is reusable SemanticShell infrastructure with operation output slots', () => {
    render(<OperationDialog operation={operation} onClose={vi.fn()} />)

    const dialog = screen.getByTestId('shell.operationDialog')
    expect(dialog).toHaveAttribute('role', 'dialog')
    expect(dialog).toHaveAttribute('aria-modal', 'true')
    expect(dialog).toHaveAttribute('data-operation-testid', 'dialog.ibmi.connect.progress')
    expect(dialog).toHaveTextContent('TEST · PUB400')
    expect(dialog).toHaveTextContent('JT400 socket open failed')
    expect(dialog).toHaveTextContent('password: <redacted>')
  })

  it('blocks close requests while a blocked operation is running', () => {
    const onClose = vi.fn()
    const runningOperation: ShellOperationDialogModel = {
      ...operation,
      closePolicy: 'blocked-while-running',
      status: 'RUNNING',
      message: 'Connection check is running.',
      tone: 'info',
    }

    render(<OperationDialog closeCommandId="leumitdb.connect.cancel" operation={runningOperation} onClose={onClose} />)

    const closeButtons = screen.getAllByRole('button', { name: 'Close' })
    expect(closeButtons[0]).toBeDisabled()
    expect(closeButtons[1]).toBeDisabled()

    fireEvent.click(closeButtons[0])
    fireEvent.click(closeButtons[1])

    expect(onClose).not.toHaveBeenCalled()
  })

  it('enables close requests after a blocked operation reaches a terminal status', () => {
    const onClose = vi.fn()
    const terminalOperation: ShellOperationDialogModel = {
      ...operation,
      status: 'SUCCEEDED',
      message: 'Connection check completed.',
      tone: 'success',
    }

    render(<OperationDialog closeCommandId="leumitdb.connect.cancel" operation={terminalOperation} onClose={onClose} />)

    const closeButtons = screen.getAllByRole('button', { name: 'Close' })
    expect(closeButtons[0]).not.toBeDisabled()
    expect(closeButtons[1]).not.toBeDisabled()

    fireEvent.click(closeButtons[0])
    fireEvent.click(closeButtons[1])

    expect(onClose).toHaveBeenCalledTimes(2)
  })

  it('uses shell close semantics instead of product-local modal buttons', () => {
    const onClose = vi.fn()

    render(<OperationDialog closeCommandId="leumitdb.connect.cancel" operation={operation} onClose={onClose} />)

    fireEvent.click(screen.getAllByRole('button', { name: 'Close' })[0])

    expect(onClose).toHaveBeenCalledTimes(1)
  })

  it('allows active operations to close when policy is allowed', () => {
    const onClose = vi.fn()
    const runningOperation: ShellOperationDialogModel = {
      ...operation,
      closePolicy: 'allowed',
      status: 'RUNNING',
      message: 'Connection check is running.',
      tone: 'info',
    }

    render(<OperationDialog operation={runningOperation} onClose={onClose} />)

    fireEvent.click(screen.getAllByRole('button', { name: 'Close' })[0])

    expect(onClose).toHaveBeenCalledTimes(1)
  })

})
