import { useEffect, useMemo, useState } from 'react'
import { Button, Input, Toolbar } from '../../../../../shell/public-api'
import { EditorSurfaceHost, createEditorSurfaceRegistry, registerBuiltInEditorSurfaceHosts } from '../../../../../shell/public-api'

// ruleid: leumitdb.no-component-exports-in-contributions
export function UserManagementContribution() {
  // ruleid: leumitdb.no-react-state-in-contributions
  const [name, setName] = useState('')
  // ruleid: leumitdb.no-react-state-in-contributions
  useEffect(() => setName('x'), [])
  // ruleid: leumitdb.no-react-state-in-contributions
  useMemo(() => name, [name])

  const registry = createEditorSurfaceRegistry()
  registerBuiltInEditorSurfaceHosts(registry)

  return (
    // ruleid: leumitdb.no-jsx-in-contributions
    <section>
      <Toolbar>
        <Button>Save</Button>
      </Toolbar>
      <Input label="Name" />
      <EditorSurfaceHost registry={registry} surfaceId="bad" />
    </section>
  )
}
