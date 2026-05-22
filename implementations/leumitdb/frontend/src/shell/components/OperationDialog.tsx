import { Button, Dialog, Progress } from '../ui'

export type ShellOperationStatus = 'STARTED' | 'RUNNING' | 'SUCCEEDED' | 'FAILED' | 'CANCELLED'

export type ShellOperationTone = 'info' | 'success' | 'error' | 'warning'
export type ShellOperationClosePolicy = 'allowed' | 'blocked-while-running'


export type ShellOperationFact = {
  label: string
  value: string
}

export type ShellOperationStep = {
  elapsedMs?: number
  id: string
  message: string
  phase: string
  status: ShellOperationStatus
}

export type ShellOperationLogEntry = {
  id: string
  level: string
  message: string
  source: string
}

export type ShellOperationPropertyGroup = {
  entries: Record<string, string>
  id: string
  title: string
}

export type ShellOperationDialogModel = {
  actionLabel: string
  closePolicy?: ShellOperationClosePolicy
  description?: string
  diagnosticsTarget?: string
  facts?: ShellOperationFact[]
  id: string
  logs?: ShellOperationLogEntry[]
  message: string
  progressLabel?: string
  properties?: ShellOperationPropertyGroup[]
  status: ShellOperationStatus
  steps?: ShellOperationStep[]
  testId?: string
  title: string
  tone?: ShellOperationTone
}

export type OperationDialogProps = {
  closeCommandId?: string
  closeLabel?: string
  operation: ShellOperationDialogModel | null
  onClose: () => void
}

function operationTone(operation: ShellOperationDialogModel): ShellOperationTone {
  if (operation.tone) {
    return operation.tone
  }

  if (operation.status === 'SUCCEEDED') {
    return 'success'
  }

  if (operation.status === 'FAILED') {
    return 'error'
  }

  if (operation.status === 'CANCELLED') {
    return 'warning'
  }

  return 'info'
}

function isOperationActive(operation: ShellOperationDialogModel): boolean {
  return operation.status === 'STARTED' || operation.status === 'RUNNING'
}

function canCloseOperation(operation: ShellOperationDialogModel): boolean {
  const closePolicy = operation.closePolicy ?? 'allowed'

  if (closePolicy === 'blocked-while-running') {
    return !isOperationActive(operation)
  }

  return true
}

export function OperationDialog({
  closeCommandId,
  closeLabel = 'Close',
  onClose,
  operation,
}: OperationDialogProps) {
  if (!operation) {
    return null
  }

  const tone = operationTone(operation)
  const isActive = isOperationActive(operation)
  const canClose = canCloseOperation(operation)

  return (
    <Dialog
      closeDisabled={!canClose}
      closeLabel={closeLabel}
      contentClassName={`shell-operationDialog shell-operationDialog--${tone}`}
      data-operation-testid={operation.testId}
      data-testid="shell.operationDialog"
      description={operation.description}
      onOpenChange={(open) => {
        if (!open && canClose) {
          onClose()
        }
      }}
      open
      title={operation.title}
    >
      <div className="shell-operationDialog__statusRow">
        <span className="shell-operationDialog__eyebrow">{operation.actionLabel}</span>
        <span className="shell-operationDialog__status">{operation.status}</span>
      </div>

      {isActive ? <Progress label={operation.progressLabel ?? operation.message} /> : null}

      <p className="shell-operationDialog__message" role={tone === 'error' ? 'alert' : 'status'}>
        {operation.message}
      </p>

      {operation.facts?.length ? (
        <dl className="shell-operationDialog__facts">
          {operation.facts.map((fact) => (
            <div key={fact.label}>
              <dt>{fact.label}</dt>
              <dd>{fact.value}</dd>
            </div>
          ))}
        </dl>
      ) : null}

      {operation.steps?.length ? (
        <section aria-label="Operation phases" className="shell-operationDialog__section">
          <h3>Phases</h3>
          <ol className="shell-operationDialog__steps">
            {operation.steps.map((step) => (
              <li key={step.id}>
                <strong>{step.phase}</strong>
                <span>{step.status}</span>
                <span>{step.message}</span>
                {step.elapsedMs == null ? null : <span>{step.elapsedMs}ms</span>}
              </li>
            ))}
          </ol>
        </section>
      ) : null}

      {operation.logs?.length ? (
        <section aria-label="Operation output" className="shell-operationDialog__section">
          <h3>Output</h3>
          <pre className="shell-operationDialog__output">
            {operation.logs.map((log) => `[${log.level}] ${log.source}: ${log.message}`).join('\n')}
          </pre>
        </section>
      ) : null}

      {operation.properties?.map((group) => (
        <section aria-label={group.title} className="shell-operationDialog__section" key={group.id}>
          <h3>{group.title}</h3>
          <pre className="shell-operationDialog__output">
            {Object.entries(group.entries)
              .map(([key, value]) => `${key}: ${value}`)
              .join('\n')}
          </pre>
        </section>
      ))}

      {operation.diagnosticsTarget ? (
        <p className="shell-operationDialog__diagnostics">Diagnostics target: {operation.diagnosticsTarget}</p>
      ) : null}

      <div className="shell-operationDialog__actions">
        <Button
          commandId={closeCommandId}
          data-testid="shell.command.button"
          disabled={!canClose}
          onClick={() => {
            if (canClose) {
              onClose()
            }
          }}
          size="sm"
          variant="secondary"
        >
          {closeLabel}
        </Button>
      </div>
    </Dialog>
  )
}
