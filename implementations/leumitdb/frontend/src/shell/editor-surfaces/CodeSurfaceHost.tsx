import { defaultKeymap, history, historyKeymap, indentWithTab } from '@codemirror/commands'
import { sql } from '@codemirror/lang-sql'
import { Compartment, EditorState } from '@codemirror/state'
import type { Extension } from '@codemirror/state'
import { EditorView, keymap, lineNumbers, placeholder } from '@codemirror/view'
import { useCallback, useEffect, useMemo, useRef } from 'react'
import { createEditorLanguageRegistry } from '../editor-platform/registry'
import type { EditorLanguageProviderContext } from '../editor-platform/types'
import { SurfaceHostShell } from './SurfaceHostShell'
import type {
  CodeSurfaceModel,
  EditorSurfaceAction,
  EditorSurfaceCommand,
  EditorSurfaceDefinition,
  EditorSurfaceHostComponentProps,
} from './types'

const codeSurfaceLanguageRegistry = createEditorLanguageRegistry([
  {
    baseExtensions: [sql()],
    displayName: 'SQL',
    id: 'sql',
    languageId: 'sql',
  },
  {
    baseExtensions: [sql()],
    displayName: 'SQL (Calcite)',
    id: 'sql-calcite',
    languageId: 'sql-calcite',
  },
])

const shellCodeTheme = EditorView.theme({
  '&': {
    backgroundColor: 'var(--shell-surface-recessed)',
    color: 'var(--shell-text)',
    fontSize: '0.8125rem',
    height: '100%',
  },
  '.cm-content': {
    fontFamily: 'ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace',
    minHeight: '12rem',
    padding: '0.75rem',
  },
  '.cm-gutters': {
    backgroundColor: 'var(--shell-surface-muted)',
    borderRight: '1px solid var(--shell-border)',
    color: 'var(--shell-muted)',
  },
  '.cm-scroller': {
    fontFamily: 'ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace',
  },
  '&.cm-focused': {
    outline: '2px solid var(--shell-focus)',
    outlineOffset: '2px',
  },
})

export function createCodeSurfaceExtensions({
  accessibilityLabel,
  isReadOnly,
  languageExtensions,
  placeholderText,
}: {
  accessibilityLabel: string
  isReadOnly?: boolean
  languageExtensions: Extension[]
  placeholderText?: string
}): Extension[] {
  return [
    lineNumbers(),
    history(),
    keymap.of([...defaultKeymap, ...historyKeymap, indentWithTab]),
    shellCodeTheme,
    EditorState.readOnly.of(Boolean(isReadOnly)),
    EditorView.editable.of(!isReadOnly),
    EditorView.contentAttributes.of({ 'aria-label': accessibilityLabel }),
    ...(placeholderText ? [placeholder(placeholderText)] : []),
    ...languageExtensions,
  ]
}

export function CodeSurfaceHost({ definition, onChange, onCommand }: EditorSurfaceHostComponentProps<CodeSurfaceModel>) {
  const model = definition.model
  const languageResolution = useMemo(
    () => codeSurfaceLanguageRegistry.resolveLanguage(model.languageId),
    [model.languageId],
  )
  const language = model.languages?.find((candidate) => candidate.id === model.languageId)
  const languageLabel = language?.label ?? languageResolution.profile.displayName
  const languageExtensions = useMemo(() => {
    const providerContext: EditorLanguageProviderContext = {
      cursorOffset: 0,
      document: model.document,
      languageId: model.languageId,
    }

    return languageResolution.getExtensions(providerContext)
  }, [languageResolution, model.document, model.languageId])
  const editorParentRef = useRef<HTMLDivElement | null>(null)
  const editorViewRef = useRef<EditorView | null>(null)
  const extensionCompartmentRef = useRef(new Compartment())
  const onChangeRef = useRef(onChange)
  const surfaceIdRef = useRef(definition.id)
  const isApplyingExternalDocumentRef = useRef(false)

  onChangeRef.current = onChange
  surfaceIdRef.current = definition.id

  const editorExtensions = useMemo(
    () =>
      createCodeSurfaceExtensions({
        accessibilityLabel: `${languageLabel} document editor`,
        isReadOnly: definition.isReadOnly,
        languageExtensions,
        placeholderText: model.placeholder,
      }),
    [definition.isReadOnly, languageExtensions, languageLabel, model.placeholder],
  )
  const shellDefinition = useMemo(
    () => ({
      ...definition,
      actions: definition.actions?.map((action) => toCodeHostAction(action, definition, model)),
    }),
    [definition, model],
  )
  const handleCommand = useCallback(
    (command: EditorSurfaceCommand) => {
      if (isFormatSqlCommand(command.commandId)) {
        const view = editorViewRef.current

        if (!view || definition.isReadOnly || !isSqlLanguageId(model.languageId)) {
          return
        }

        const currentDocument = view.state.doc.toString()
        const formattedDocument = formatSqlDocument(currentDocument)

        if (formattedDocument === currentDocument) {
          return
        }

        view.dispatch({
          changes: {
            from: 0,
            insert: formattedDocument,
            to: currentDocument.length,
          },
        })
        return
      }

      onCommand?.(command)
    },
    [definition.isReadOnly, model.languageId, onCommand],
  )

  useEffect(() => {
    const editorParent = editorParentRef.current

    if (!editorParent) {
      return
    }

    const view = new EditorView({
      doc: model.document,
      extensions: [
        extensionCompartmentRef.current.of(editorExtensions),
        EditorView.updateListener.of((update) => {
          if (!update.docChanged || isApplyingExternalDocumentRef.current) {
            return
          }

          onChangeRef.current?.({
            kind: 'code.documentChanged',
            surfaceId: surfaceIdRef.current,
            value: update.state.doc.toString(),
          })
        }),
      ],
      parent: editorParent,
    })

    editorViewRef.current = view

    return () => {
      editorViewRef.current = null
      view.destroy()
    }
    // Create and destroy the shell-owned CodeMirror view with the host DOM node lifecycle only.
    // Model, read-only, and language changes are synchronized through the effects below.
  }, [])

  useEffect(() => {
    const view = editorViewRef.current

    if (!view) {
      return
    }

    view.dispatch({ effects: extensionCompartmentRef.current.reconfigure(editorExtensions) })
  }, [editorExtensions])

  useEffect(() => {
    const view = editorViewRef.current

    if (!view) {
      return
    }

    const currentDocument = view.state.doc.toString()

    if (currentDocument === model.document) {
      return
    }

    isApplyingExternalDocumentRef.current = true
    try {
      view.dispatch({
        changes: {
          from: 0,
          insert: model.document,
          to: currentDocument.length,
        },
      })
    } finally {
      isApplyingExternalDocumentRef.current = false
    }
  }, [model.document])

  return (
    <SurfaceHostShell definition={shellDefinition} onCommand={handleCommand}>
      <div className="editorSurfaceCode" data-testid="code-surface">
        <div className="editorSurfaceCode__meta">
          <span>{languageLabel}</span>
          {language?.renderStatus ? (
            <span>{language.renderStatus({ document: model.document, languageId: model.languageId })}</span>
          ) : null}
        </div>
        <div
          aria-label={`${languageLabel} document`}
          className="editorSurfaceCode__editor"
          data-language-id={model.languageId}
          data-language-profile-id={languageResolution.profile.id}
          data-testid="code-editor-root"
          ref={editorParentRef}
        />
      </div>
    </SurfaceHostShell>
  )
}

function toCodeHostAction(
  action: EditorSurfaceAction,
  definition: EditorSurfaceDefinition<CodeSurfaceModel>,
  model: CodeSurfaceModel,
): EditorSurfaceAction {
  if (!isFormatSqlCommand(action.id)) {
    return action
  }

  if (action.disabled || action.disabledReason) {
    return action
  }

  if (definition.isReadOnly) {
    return {
      ...action,
      disabled: true,
      disabledReason: 'SQL formatting is unavailable for read-only documents.',
    }
  }

  if (!isSqlLanguageId(model.languageId)) {
    return {
      ...action,
      disabled: true,
      disabledReason: 'SQL formatting is only available for SQL documents.',
    }
  }

  return action
}

function isFormatSqlCommand(commandId: string): commandId is 'formatL2Sql' | 'formatL3Sql' {
  return commandId === 'formatL2Sql' || commandId === 'formatL3Sql'
}

function isSqlLanguageId(languageId: string) {
  return languageId === 'sql' || languageId === 'sql-calcite'
}

export function formatSqlDocument(document: string): string {
  return document
    .replace(/\s+/g, ' ')
    .trim()
    .replace(/\b(select|from|where|group by|order by|having|limit|fetch first)\b/gi, (_match) =>
      _match.toUpperCase(),
    )
    .replace(/\s+(FROM|WHERE|GROUP BY|ORDER BY|HAVING|LIMIT|FETCH FIRST)\b/g, '\n$1')
}
