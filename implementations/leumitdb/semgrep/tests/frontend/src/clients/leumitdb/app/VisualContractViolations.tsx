export function nativeModal() {
  // ruleid: leumitdb.no-native-browser-modal
  window.confirm('Delete?')
}

export function badFetch() {
  // ruleid: leumitdb.no-direct-fetch-outside-api-boundary
  return fetch('/api/leumitdb/users')
}

export function badOperationModel(): ShellOperationDialogModel {
  // ruleid: leumitdb.no-operation-dialog-model-without-close-policy
  return { actionLabel: 'Import', id: 'op-1', message: 'Running', status: 'RUNNING', title: 'Import metadata' }
}

export function badSettingsTopBar() {
  // ruleid: leumitdb.no-settings-outside-overlayhost
  return 'TopBar Settings button'
}

export function NativeControls() {
  return (
    <section>
      {/* ruleid: leumitdb.no-product-native-jsx-controls */}
      <form>
        <label>Name</label>
        <input />
        <button>Save</button>
      </form>
    </section>
  )
}
