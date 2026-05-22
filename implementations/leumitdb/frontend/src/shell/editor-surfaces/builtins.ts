import { CodeSurfaceHost } from './CodeSurfaceHost'
import { FormDetailsSurfaceHost } from './FormDetailsSurfaceHost'
import { GraphSurfaceHost } from './GraphSurfaceHost'
import { TableSurfaceHost } from './TableSurfaceHost'
import type { EditorSurfaceRegistry } from './types'

export function registerBuiltInEditorSurfaceHosts(registry: EditorSurfaceRegistry) {
  registry.registerHost({ kind: 'form-details', component: FormDetailsSurfaceHost })
  registry.registerHost({ kind: 'table', component: TableSurfaceHost })
  registry.registerHost({ kind: 'code', component: CodeSurfaceHost })
  registry.registerHost({ kind: 'graph', component: GraphSurfaceHost })
}
