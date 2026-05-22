import { SurfaceHostShell } from './SurfaceHostShell'
import type {
  EditorSurfaceHostComponentProps,
  TableSurfaceColumn,
  TableSurfaceModel,
} from './types'

type TableRow = Record<string, unknown>

export function TableSurfaceHost({
  definition,
  onCommand,
  onSecondarySelect,
}: EditorSurfaceHostComponentProps<TableSurfaceModel>) {
  const model = definition.model
  const columns = model.columns.map((column): TableSurfaceColumn<TableRow> => column)

  return (
    <SurfaceHostShell definition={definition} extraActions={model.actions} onCommand={onCommand}>
      <div className="editorSurfaceTable" data-testid="table-surface">
        {model.filterSlot ? <div className="editorSurfaceTable__filters">{model.filterSlot}</div> : null}
        <div className="ui-tableFrame" data-testid="table-frame">
          <table className="ui-table">
            <thead>
              <tr>
                {columns.map((column) => (
                  <th key={column.id} scope="col">
                    {column.header}
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {model.rows.map((row, index) => {
                const rowId = getRowId(model, row, index)

                return (
                  <tr data-row-id={rowId} data-testid="shell.table.row" key={rowId} onClick={() => onSecondarySelect?.({ id: rowId, kind: 'table.row', payload: row })}>
                    {columns.map((column) => {
                      const value = row[column.valuePath ?? column.accessorKey ?? column.id]

                      return (
                        <td key={column.id}>
                          {column.renderCell ? column.renderCell({ row, value }) : String(value ?? '')}
                        </td>
                      )
                    })}
                  </tr>
                )
              })}
            </tbody>
          </table>
          {model.rows.length === 0 ? (
            <div className="ui-tableFrame__empty">{model.emptyState ?? 'No rows.'}</div>
          ) : null}
        </div>
      </div>
    </SurfaceHostShell>
  )
}

function getRowId(model: TableSurfaceModel, row: TableRow, index: number) {
  return model.getRowId?.(row, index) ?? String(row.id ?? index)
}
