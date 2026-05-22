export function buildActions() {
  return [
    // ruleid: leumitdb.no-raw-editor-surface-actions
    { id: 'addInputSqlName', label: 'Add input SQL name', variant: 'secondary' },
    // ruleid: leumitdb.no-raw-editor-surface-actions
    { label: 'Refresh metadata', id: 'refreshMetadata', disabled: true },
  ]
}
