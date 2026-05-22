import { Button, Checkbox, Input } from '../ui'
import { SurfaceHostShell } from './SurfaceHostShell'
import type { EditorSurfaceAction, EditorSurfaceHostComponentProps, FormSurfaceField, FormSurfaceModel } from './types'
import type { ReactNode } from 'react'

export function FormDetailsSurfaceHost({
  definition,
  onChange,
  onCommand,
}: EditorSurfaceHostComponentProps<FormSurfaceModel>) {
  const model = definition.model

  return (
    <SurfaceHostShell definition={definition} onCommand={onCommand}>
      <div className="editorSurfaceForm" data-testid="form-surface">
        {renderSectionsOrFields(model, definition, onChange, onCommand)}
        {model.facts?.length ? (
          <dl className="editorSurfaceFacts" data-testid="form-surface.facts">
            {model.facts.map((fact) => (
              <div className="editorSurfaceFacts__item" data-fact-id={fact.id} key={fact.id}>
                <dt>{fact.label}</dt>
                <dd className={fact.monospace ? 'editorSurfaceFacts__value editorSurfaceFacts__value--monospace' : 'editorSurfaceFacts__value'}>
                  {fact.value}
                </dd>
              </div>
            ))}
          </dl>
        ) : null}
        {model.hints?.length ? (
          <div className="editorSurfaceHints" data-testid="form-surface.hints">
            {model.hints.map((hint, index) => (
              <p key={index}>{hint}</p>
            ))}
          </div>
        ) : null}
      </div>
    </SurfaceHostShell>
  )
}

function renderSectionsOrFields(
  model: FormSurfaceModel,
  definition: EditorSurfaceHostComponentProps<FormSurfaceModel>['definition'],
  onChange: EditorSurfaceHostComponentProps<FormSurfaceModel>['onChange'],
  onCommand: EditorSurfaceHostComponentProps<FormSurfaceModel>['onCommand'],
) {
  const fieldsById = new Map(model.fields.map((field) => [field.id, field]))
  const renderFieldById = (fieldId: string) => {
    const field = fieldsById.get(fieldId)
    return field ? renderField(field, model, definition, onChange, onCommand) : null
  }

  if (!model.sections?.length) {
    return model.fields.map((field) => renderField(field, model, definition, onChange, onCommand))
  }

  return model.sections.map((section) => (
    <fieldset className="editorSurfaceForm__section" key={section.id}>
      <legend>{section.title}</legend>
      <div className="editorSurfaceForm__sectionRows">
        {section.fieldIds.map((fieldId) => renderFieldById(fieldId))}
      </div>
    </fieldset>
  ))
}

function renderField(
  field: FormSurfaceField,
  model: FormSurfaceModel,
  definition: EditorSurfaceHostComponentProps<FormSurfaceModel>['definition'],
  onChange: EditorSurfaceHostComponentProps<FormSurfaceModel>['onChange'],
  onCommand: EditorSurfaceHostComponentProps<FormSurfaceModel>['onCommand'],
) {
  const value = model.data[field.id]
  const readOnly = definition.isReadOnly || field.readOnly

  if (field.renderField) {
    return (
      <div className="editorSurfaceForm__field" data-field-id={field.id} data-testid="shell.form.field" key={field.id}>
        {field.renderField({
          field,
          onChange: (nextValue) =>
            onChange?.({ kind: 'form.fieldChanged', surfaceId: definition.id, value: { [field.id]: nextValue } }),
          value,
        })}
      </div>
    )
  }

  const controlId = toDomId(`${definition.id}-${field.id}`)
  const fieldErrors = field.errors ?? []

  if (field.type === 'boolean') {
    return (
      <div className="editorSurfaceForm__row" data-field-id={field.id} key={field.id}>
        <div className="editorSurfaceForm__label">{field.label}</div>
        <div className="editorSurfaceForm__control">
          <Checkbox
            data-field-id={field.id}
            data-testid="shell.form.field"
            checked={Boolean(value)}
            disabled={readOnly}
            label={field.booleanLabel ?? field.description ?? field.label}
            onChange={(event) =>
              onChange?.({
                kind: 'form.fieldChanged',
                surfaceId: definition.id,
                value: { [field.id]: event.target.checked },
              })
            }
          />
          {renderFieldMeta(field, fieldErrors)}
        </div>
      </div>
    )
  }

  return (
    <div className="editorSurfaceForm__row" data-field-id={field.id} key={field.id}>
      <label className="editorSurfaceForm__label" htmlFor={controlId}>
        {field.label}
      </label>
      <div className="editorSurfaceForm__control">
        <div className="editorSurfaceForm__controlLine">
          <Input
            aria-invalid={fieldErrors.length > 0}
            autoComplete={field.autoComplete}
            data-field-id={field.id}
            data-testid="shell.form.field"
            id={controlId}
            onChange={(event) =>
              onChange?.({
                kind: 'form.fieldChanged',
                surfaceId: definition.id,
                value: { [field.id]: parseFieldValue(field.type, event.target.value) },
              })
            }
            placeholder={field.placeholder}
            readOnly={readOnly}
            required={field.required}
            type={field.type === 'number' ? 'number' : field.type === 'password' ? 'password' : 'text'}
            value={String(value ?? '')}
          />
          {field.trailingAction ? renderTrailingAction(field.trailingAction, definition.id, onCommand) : null}
        </div>
        {renderFieldMeta(field, fieldErrors)}
      </div>
    </div>
  )
}

function renderFieldMeta(field: FormSurfaceField, errors: ReactNode[]) {
  return (
    <>
      {field.description ? <div className="editorSurfaceForm__help">{field.description}</div> : null}
      {errors.map((error, index) => (
        <div className="editorSurfaceForm__error" key={index} role="alert">
          {error}
        </div>
      ))}
    </>
  )
}

function renderTrailingAction(
  action: EditorSurfaceAction,
  surfaceId: string,
  onCommand: EditorSurfaceHostComponentProps<FormSurfaceModel>['onCommand'],
) {
  return (
    <Button
      commandId={action.id}
      data-testid="shell.command.button"
      disabled={action.disabled}
      onClick={() => onCommand?.({ commandId: action.id, payload: action.payload, surfaceId })}
      size="sm"
      title={action.disabledReason}
      variant={action.variant ?? 'secondary'}
    >
      {action.label}
    </Button>
  )
}

function parseFieldValue(type: string | undefined, value: string) {
  if (type !== 'number') {
    return value
  }

  return value === '' ? null : Number(value)
}

function toDomId(value: string) {
  return value.replace(/[^A-Za-z0-9_-]+/g, '-')
}
