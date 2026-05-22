import type { ReactNode } from 'react'

type SecondaryEditorProps = {
  children?: ReactNode
}

export function SecondaryEditor({ children }: SecondaryEditorProps) {
  return (
    <aside className="shell-secondaryEditor" data-testid="shell.secondarySideBar" aria-label="Secondary editor">
      <div className="shell-paneHeader">Secondary</div>
      <div className="shell-paneBody">{children}</div>
    </aside>
  )
}
