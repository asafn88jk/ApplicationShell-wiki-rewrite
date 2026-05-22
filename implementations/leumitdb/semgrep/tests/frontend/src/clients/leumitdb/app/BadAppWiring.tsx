import { Button, Input } from '../../../shell/public-api'

export function MetadataRootEditor() {
  return <Input label="Set name" />
}

export function commands(toWorkbenchCommand: any) {
  return [
    // ruleid: leumitdb.no-inline-workbench-command-construction
    toWorkbenchCommand({ id: 'refreshMetadata', label: 'Refresh metadata', sourceRegion: 'editor.commandBar' }),
    // ruleid: leumitdb.no-inline-workbench-command-construction
    toWorkbenchCommand({ id: 'importMetadata', label: 'Import metadata', run: async () => {}, sourceRegion: 'editor.commandBar' }),
    // ruleid: leumitdb.no-inline-workbench-command-construction
    toWorkbenchCommand({ disabledReason: 'Select a metadata set.', id: 'importMetadata', label: 'Import metadata', sourceRegion: 'editor.commandBar' }),
  ]
}

export function surfaceForwarding(command: unknown) {
  // ruleid: leumitdb.no-generic-surface-command-forwarding
  return toDescriptorFromSurfaceCommand(command)
}

export function placeholder() {
  return {
    // ruleid: leumitdb.no-missing-capability-placeholders
    disabledReason: 'Missing backend capability: Metadata namespace API routes.',
  }
}

export function fallback() {
  return {
    // ruleid: leumitdb.no-client-fallback-command-handler
    defaultHandler: () => ({ message: 'No handler is registered for command.' }),
  }
}

export function button() {
  return <Button>Bad</Button>
}
