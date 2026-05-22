import assert from 'node:assert/strict'
import { mkdtemp, rm, writeFile } from 'node:fs/promises'
import { tmpdir } from 'node:os'
import path from 'node:path'
import test from 'node:test'

import { checkPolicy } from './checker.mjs'

async function withFixture(files, run) {
  const root = await mkdtemp(path.join(tmpdir(), 'leumitdb-policy-'))
  try {
    await Promise.all(
      Object.entries(files).map(async ([filePath, contents]) => {
        const absolute = path.join(root, filePath)
        await import('node:fs/promises').then(({ mkdir }) => mkdir(path.dirname(absolute), { recursive: true }))
        await writeFile(absolute, contents)
      }),
    )

    return await run(root)
  } finally {
    await rm(root, { force: true, recursive: true })
  }
}

test('rejects dynamic data-testid and accepts stable dynamic identity attributes', async () => {
  await withFixture(
    {
      'frontend/src/shell/editor-surfaces/GraphSurfaceHost.tsx': `
        export function Bad({ node }) {
          return <button data-testid={\`graph-node-\${node.id}\`}>Open</button>
        }
        export function Good({ node }) {
          return <button data-testid="shell.graph.node" data-node-id={node.id}>Open</button>
        }
      `,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      assert.equal(result.passed, false)
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'SELECTOR-001').length, 1)
    },
  )
})

test('rejects command elements that have data-command-id without shell command button selector', async () => {
  await withFixture(
    {
      'frontend/src/shell/components/ContextMenuHost.tsx': `
        export function Bad({ command }) {
          return <button data-command-id={command.id}>Run</button>
        }
        export function Good({ command }) {
          return <button data-testid="shell.command.button" data-command-id={command.id}>Run</button>
        }
      `,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'SELECTOR-002').length, 1)
    },
  )
})

test('rejects raw colors in frontend source and allows explicit owner/expiry exceptions', async () => {
  await withFixture(
    {
      'frontend/src/clients/leumitdb/contributions/user-admin/styles.css': `.bad { color: #fff2f2; background: rgb(1 2 3 / 40%); }`,
      'frontend/src/shell/theme/approved.css': `/* shell-policy-allow THEME-003 owner=platform expires=2099-01-01 reason=central-token */\n.ok { color: #fff; }`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      const rawColorFindings = result.findings.filter((finding) => finding.ruleId === 'THEME-003')
      assert.equal(rawColorFindings.length, 1)
      assert.match(rawColorFindings[0].filePath, /user-admin\/styles\.css$/)
    },
  )
})

test('rejects import-boundary violations outside configured shell seams', async () => {
  await withFixture(
    {
      'frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx': `import { Users } from 'lucide-react'; export const x = Users`,
      'frontend/src/shell/ui/primitives.tsx': `import * as RadixDialog from '@radix-ui/react-dialog'; export const y = RadixDialog`,
      'frontend/src/shell/editor-surfaces/GraphSurfaceHost.tsx': `import { ReactFlow } from '@xyflow/react'; export const z = ReactFlow`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      const importFindings = result.findings.filter((finding) => finding.ruleId === 'PRIM-001')
      assert.equal(importFindings.length, 1)
      assert.match(importFindings[0].message, /lucide-react/)
    },
  )
})

test('rejects native controls outside primitive allowlist', async () => {
  await withFixture(
    {
      'frontend/src/clients/leumitdb/contributions/user-admin/UserAdminActivityView.tsx': `export function Bad() { return <table><tbody /></table> }`,
      'frontend/src/shell/ui/primitives.tsx': `export function Table() { return <table><tbody /></table> }`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      const nativeFindings = result.findings.filter((finding) => finding.ruleId === 'CONTROL-001')
      assert.equal(nativeFindings.length, 1)
      assert.match(nativeFindings[0].filePath, /UserAdminActivityView\.tsx$/)
    },
  )
})

test('rejects product-owned editor layout classes for connection profile forms', async () => {
  await withFixture(
    {
      'frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx': `
        export function ConnectionsRootEditor() {
          return <form className="activityFormGrid activityFormGrid--connection" />
        }
        export function ConnectionProfileEditor() {
          return <form className="connectionProfileForm"><div className="connectionProfileForm__grid" /></form>
        }
      `,
      'frontend/src/styles.css': `
        .connectionProfileForm { display: grid; }
        .activityFormGrid--connection { grid-template-columns: 1fr 1fr; }
      `,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      const layoutFindings = result.findings.filter((finding) => finding.ruleId === 'LAYOUT-002')
      assert.equal(layoutFindings.length, 4)
      assert.equal(layoutFindings.some((finding) => finding.filePath.endsWith('leumitWorkbenchModel.tsx')), true)
      assert.equal(layoutFindings.some((finding) => finding.filePath.endsWith('styles.css')), true)
    },
  )
})

test('rejects hand-composed connection profile editors in product app code', async () => {
  await withFixture(
    {
      'frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx': `
        import { Button, Checkbox, Input, Toolbar } from '../../../shell/public-api'

        export function ConnectionProfileEditor() {
          return (
            <section>
              <Toolbar aria-label="profile commands"><Button>Save</Button></Toolbar>
              <Input label="Name *" />
              <Checkbox label="TLS enabled" />
            </section>
          )
        }
      `,
      'frontend/src/clients/leumitdb/app/MetadataRootEditor.tsx': `
        import { Input } from '../../../shell/public-api'
        export function MetadataRootEditor() { return <Input label="Set name" /> }
      `,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      const handLayoutFindings = result.findings.filter((finding) => finding.ruleId === 'LAYOUT-003')
      assert.equal(handLayoutFindings.length, 1)
      assert.match(handLayoutFindings[0].filePath, /leumitWorkbenchModel\.tsx$/)
    },
  )
})

test('rejects user-management contract drift fields and standalone user-admin activity', async () => {
  await withFixture(
    {
      'frontend/src/clients/leumitdb/contributions/user-admin/types.ts': `
        export type UserAdminUser = { displayName?: string; roles: string[]; status: 'active' | 'disabled'; username: string }
      `,
      'frontend/src/clients/leumitdb/api/auth.ts': `export type AuthenticatedUser = { roles: string[]; username: string }`,
      'frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx': `export const activity = 'user-admin.activity'`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'USERMGMT-002').length, 4)
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'USERMGMT-001').length, 1)
    },
  )
})

test('rejects incomplete ThemeProvider and SettingsModal contracts', async () => {
  await withFixture(
    {
      'frontend/src/shell/theme/ThemeProvider.tsx': `export const theme = { colorMode: 'system', density: 'regular' }`,
      'frontend/src/shell/settings/SettingsModal.tsx': `export function SettingsModal() { return <section>Color mode Density</section> }`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      assert.equal(result.findings.some((finding) => finding.ruleId === 'THEME-001'), true)
      assert.equal(result.findings.some((finding) => finding.ruleId === 'SETTINGS-001'), true)
    },
  )
})

test('rejects native browser modals and direct fetch outside API boundary', async () => {
  await withFixture(
    {
      'frontend/src/clients/leumitdb/app/BadSurface.tsx': `
        export function bad() {
          window.confirm('delete?')
          return fetch('/api/leumitdb/users')
        }
      `,
      'frontend/src/clients/leumitdb/api/users.ts': `export function ok() { return fetch('/api/leumitdb/users') }`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'DIALOG-001').length, 1)
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'DATA-001').length, 1)
    },
  )
})

test('rejects expanded native controls in product surfaces', async () => {
  await withFixture(
    {
      'frontend/src/clients/leumitdb/app/BadForm.tsx': `
        export function Bad() { return <form><fieldset><label>Name</label><a href="#">x</a><ul><li>item</li></ul></fieldset></form> }
      `,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      const controls = result.findings.filter((finding) => finding.ruleId === 'CONTROL-001')
      assert.equal(controls.length, 6)
    },
  )
})

test('rejects incomplete OperationDialog and Panel shell contracts', async () => {
  await withFixture(
    {
      'frontend/src/shell/components/OperationDialog.tsx': `
        export type ShellOperationDialogModel = { id: string; status: string }
        export function OperationDialog({ onClose }) { return <Dialog onOpenChange={(open) => { if (!open) { onClose() } }} /> }
      `,
      'frontend/src/shell/components/Panel.tsx': `export function Panel() { return <footer className="shell-panel" /> }`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      assert.equal(result.findings.some((finding) => finding.ruleId === 'DIALOG-001'), true)
      assert.equal(result.findings.some((finding) => finding.ruleId === 'PANEL-001'), true)
    },
  )
})

test('rejects missing secondary selection, editor variants, table contract, and command registry', async () => {
  await withFixture(
    {
      'frontend/src/shell/workbench/SemanticWorkbench.tsx': `export function SemanticWorkbench() { return <SecondaryEditor /> }`,
      'frontend/src/shell/workbench/types.ts': `export type WorkbenchActivity = { id: string }`,
      'frontend/src/shell/components/EditorArea.tsx': `export function EditorArea() { return <section /> }`,
      'frontend/src/shell/editor-surfaces/types.ts': `export type TableSurfaceModel = { columns: unknown[]; rows: unknown[] }`,
      'frontend/src/clients/leumitdb/app/commandRuntime.ts': `export function createLeumitCommandDispatcher() { return () => undefined }`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'LAYOUT-005').length, 2)
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'TABLE-001').length, 1)
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'COMMAND-001').length, 1)
    },
  )
})

test('rejects product shell selector CSS and duplicate shell selector blocks', async () => {
  await withFixture(
    {
      'frontend/src/clients/leumitdb/contributions/bad/styles.css': `.shell-panel { display: block; }`,
      'frontend/src/styles.css': `.shell-panel { display: block; } .shell-panel { color: var(--shell-text); }`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      const findings = result.findings.filter((finding) => finding.ruleId === 'LAYOUT-004')
      assert.equal(findings.length, 2)
    },
  )
})

test('rejects settings selector drift and product-owned user management navigation', async () => {
  await withFixture(
    {
      'frontend/src/shell/settings/SettingsModal.tsx': `
        export function SettingsModal() { return <Dialog data-testid="settings.appearance.colorMode">Color mode Density Accent UI font size Editor font size Reduced motion High contrast borders</Dialog> }
      `,
      'frontend/src/clients/leumitdb/app/leumitWorkbenchModel.tsx': `
        export const activity = { id: 'management.activity' }
        export const usersNode = { id: 'management.users', label: 'Users' }
      `,
      'frontend/src/shell/workbench/SemanticWorkbench.tsx': `export function SemanticWorkbench() { return <header /> }`,
      'frontend/src/shell/components/OverlayHost.tsx': `export function OverlayHost() { return <div /> }`,
    },
    async (root) => {
      const result = await checkPolicy({ rootDir: root })
      assert.equal(result.findings.some((finding) => finding.ruleId === 'SETTINGS-002'), true)
      assert.equal(result.findings.filter((finding) => finding.ruleId === 'USERMGMT-003').length, 4)
    },
  )
})
