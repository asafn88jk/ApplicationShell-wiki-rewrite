/* global process, URL */
import { expect, type Locator, type Page, type Response } from '@playwright/test'

export const productCredentials = {
  username: process.env.LEUMITDB_E2E_USERNAME ?? process.env.LEUMITDB_BOOTSTRAP_ADMIN_USERNAME ?? 'admin',
  password: process.env.LEUMITDB_E2E_PASSWORD ?? process.env.LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD ?? 'admin-dev-password',
}

export const forbiddenReadinessText = [
  /Product readiness blocked/i,
  /application shell is intentionally not mounted/i,
  /hardcoded Virtual Databases fixture/i,
  /fake product shell/i,
  /fixture activity/i,
  /No secondary selection/i,
  /No surface change/i,
  /Frontend login\/session adapters are missing/i,
  /Generated frontend contracts are placeholders/i,
  /\bdebug\b/i,
]

export const requiredShellActivityIds = [
  'user-admin.activity',
  'connections.activity',
  'metadataCatalog.activity',
  'virtualDatabases.activity',
  'functionPacks.activity',
  'management.activity',
] as const

export const connectionContextMenuCommandIds = [
  'testConnectionProfile',
  'connectConnectionProfile',
  'disconnectConnectionProfile',
  'deleteConnectionProfile',
] as const

export function isLeumitApiResponse(response: Response, path: string): boolean {
  const url = new URL(response.url())
  return url.pathname === path || url.pathname.startsWith(`${path}/`)
}

export async function expectNoFakeShellText(page: Page): Promise<void> {
  const bodyText = await page.locator('body').innerText()
  for (const forbidden of forbiddenReadinessText) {
    expect(bodyText, `Forbidden product-readiness regression text must not be visible: ${forbidden}`).not.toMatch(forbidden)
  }
}

export function shellActivityButton(page: Page, activityId: (typeof requiredShellActivityIds)[number] | string): Locator {
  return page.locator(`[data-testid="shell.activity.button"][data-activity-id="${activityId}"]`)
}

export function shellCommand(page: Page, commandId: string): Locator {
  return page.locator(`[data-command-id="${commandId}"]`)
}

export async function expectSemanticShellFrame(page: Page): Promise<void> {
  await expect(page.getByTestId('shell.app')).toBeVisible()
  await expect(page.getByTestId('shell.topBar')).toBeVisible()
  await expect(page.getByTestId('shell.activityBar')).toBeVisible()
  await expect(page.getByTestId('shell.explorerPane')).toBeVisible()
  await expect(page.getByTestId('shell.editorArea')).toBeVisible()
  await expect(page.getByTestId('shell.panel')).toBeVisible()
  await expect(page.getByTestId('shell.overlayHost')).toBeVisible()
}

export async function expectSemanticShellActivities(page: Page): Promise<void> {
  for (const activityId of requiredShellActivityIds) {
    const button = shellActivityButton(page, activityId)
    await expect(button, `ActivityBar must expose ${activityId} through shell.activity.button/data-activity-id`).toBeVisible()
    await expect(button, `Activity ${activityId} selector must remain icon-only and stable`).toHaveAttribute('data-activity-id', activityId)
  }
}

export async function activateShellActivity(
  page: Page,
  activityId: (typeof requiredShellActivityIds)[number] | string,
): Promise<void> {
  const button = shellActivityButton(page, activityId)
  await expect(button, `Activity ${activityId} must be reachable by data-activity-id`).toBeVisible()
  await button.click()
  const activeSignals = await Promise.all([
    button.getAttribute('aria-current'),
    button.getAttribute('aria-pressed'),
    button.getAttribute('data-active'),
  ])
  expect(
    activeSignals.some((value) => value === 'page' || value === 'true' || value === 'active'),
    `Activity ${activityId} must expose an active state after selection`,
  ).toBeTruthy()
}

export async function expectExplorerTree(page: Page): Promise<Locator> {
  const explorerPane = page.getByTestId('shell.explorerPane')
  await expect(explorerPane).toBeVisible()
  await expect(explorerPane.getByRole('tree')).toBeVisible()
  const treeItem = explorerPane.getByRole('treeitem').and(explorerPane.locator('[data-node-id]')).first()
  await expect(treeItem, 'ExplorerPane tree rows must expose role=treeitem and data-node-id').toBeVisible()
  return treeItem
}

export async function expectConnectionsContextMenuCoverage(page: Page): Promise<void> {
  const explorerPane = page.getByTestId('shell.explorerPane')
  const profileNode = explorerPane.getByRole('treeitem').and(explorerPane.locator('[data-node-id]')).filter({ hasText: /IBM i PROD/i }).first()
  await expect(profileNode, 'Connections profile tree row must expose role=treeitem and data-node-id').toBeVisible()

  await profileNode.click({ button: 'right' })
  const menu = page.getByRole('menu')
  await expect(menu, 'Right-click must open ContextMenuHost').toBeVisible()
  for (const commandId of connectionContextMenuCommandIds) {
    await expect(menu.locator(`[data-command-id="${commandId}"]`), `Context menu must expose ${commandId} via data-command-id`).toBeVisible()
  }

  await page.keyboard.press('Escape')
  await profileNode.focus()
  await page.keyboard.press('Shift+F10')
  await expect(page.getByRole('menu'), 'Shift+F10 must open ContextMenuHost for the focused tree row').toBeVisible()
  await expect(page.getByRole('menu').locator('[data-command-id="testConnectionProfile"]')).toBeVisible()
}

export async function installLeumitApiMocks(page: Page): Promise<void> {
  let loggedIn = false
  const adminUser = { admin: true, enabled: true, id: 'admin-id', username: productCredentials.username }

  await page.route('**/api/leumitdb/me', async (route) => {
    await route.fulfill({
      contentType: 'application/json',
      json: loggedIn ? adminUser : { message: 'Unauthenticated' },
      status: loggedIn ? 200 : 401,
    })
  })
  await page.route('**/api/leumitdb/csrf', async (route) => {
    await route.fulfill({
      contentType: 'application/json',
      json: { headerName: 'X-XSRF-TOKEN', parameterName: '_csrf', token: 'e2e-csrf-token' },
      status: 200,
    })
  })
  await page.route('**/api/leumitdb/login', async (route) => {
    loggedIn = true
    await route.fulfill({ contentType: 'application/json', json: { user: adminUser }, status: 200 })
  })
  await page.route('**/api/leumitdb/logout', async (route) => {
    loggedIn = false
    await route.fulfill({ status: 204 })
  })
  await page.route('**/api/leumitdb/users', async (route) => {
    await route.fulfill({ contentType: 'application/json', json: [adminUser], status: 200 })
  })
  await page.route('**/api/leumitdb/connection-profiles', async (route) => {
    await route.fulfill({
      contentType: 'application/json',
      json: [
        {
          activeRuntimeConnection: false,
          defaultSchema: 'LDBFIX',
          host: 'ibmi.example.test',
          ibmiUsername: 'QPGMR',
          id: 'profile-prod',
          name: 'IBM i PROD',
          ownerUserId: adminUser.id,
          ownerUsername: adminUser.username,
          passwordSet: true,
          tlsEnabled: true,
        },
      ],
      status: 200,
    })
  })
  await page.route('**/api/leumitdb/catalog/sets', async (route) => {
    await route.fulfill({
      contentType: 'application/json',
      json: [
        {
          id: 'catalog-default',
          setKind: 'DEFAULT',
          name: 'default-l0',
          displayName: 'Default L0 catalog',
          description: 'Mocked backend metadata catalog for product journey.',
          inputs: [{ id: 'input-claims', sqlSchema: 'LDBFIX', sqlName: 'CLAIMS', lastStatus: 'READY' }],
          members: [{ id: 'member-claims', sqlSchema: 'LDBFIX', sqlName: 'CLAIMS', relationKind: 'TABLE', sourceKind: 'IBM_I' }],
        },
      ],
      status: 200,
    })
  })
  await page.route('**/api/leumitdb/vdb/databases', async (route) => {
    await route.fulfill({
      contentType: 'application/json',
      json: [
        {
          id: 'vdb-claims',
          name: 'claims_vdb',
          displayName: 'Claims VDB',
          schemas: [
            {
              id: 'schema-billing',
              name: 'BILLING',
              displayName: 'Billing',
              objects: [
                {
                  id: 'obj-claims',
                  modelLayer: 'L2',
                  name: 'CLAIMS_ENRICHED',
                  objectKind: 'TABLE',
                  calciteSql: 'select * from LDBFIX.CLAIMS',
                  fields: [{ id: 'field-claim-id', name: 'claim_id', expression: 'CLAIM_ID' }],
                },
              ],
            },
          ],
        },
      ],
      status: 200,
    })
  })
  await page.route('**/api/leumitdb/function-packs**', async (route) => {
    await route.fulfill({
      contentType: 'application/json',
      json: { message: 'Function Packs backend capability is not implemented in the backend-less E2E harness.' },
      status: 501,
    })
  })
  await page.route('**/api/leumitdb/management**', async (route) => {
    await route.fulfill({
      contentType: 'application/json',
      json: { message: 'Management backend capability is not implemented in the backend-less E2E harness.' },
      status: 501,
    })
  })
}

export async function loginToProduct(page: Page): Promise<void> {
  await installLeumitApiMocks(page)
  await page.goto('/')
  await expectNoFakeShellText(page)

  const loginHeading = page.getByRole('heading', { name: /sign in to leumitdb|log in to leumitdb|login to leumitdb/i })
  await expect(loginHeading, 'Product must start at an authenticated login screen when no session exists').toBeVisible()

  await fillFirstVisible(page.getByLabel(/username|user name|email/i), productCredentials.username)
  await fillFirstVisible(page.getByLabel(/password/i), productCredentials.password)

  const loginResponse = page.waitForResponse(
    (response) => isLeumitApiResponse(response, '/api/leumitdb/login') && response.request().method() === 'POST',
  )

  await page.getByRole('button', { name: /sign in|log in|login/i }).click()
  await expect((await loginResponse).ok(), 'Login must use the backend /api/leumitdb/login endpoint successfully').toBeTruthy()

  await expect(page.getByTestId('shell.app')).toBeVisible()
  await expectNoFakeShellText(page)
}

export async function logoutFromProduct(page: Page): Promise<void> {
  await page.getByRole('button', { name: /sign out|log out|logout/i }).click()
  await expect(page.getByRole('heading', { name: /sign in to leumitdb|log in to leumitdb|login to leumitdb/i })).toBeVisible()
}

async function fillFirstVisible(locator: Locator, value: string): Promise<void> {
  const count = await locator.count()
  for (let index = 0; index < count; index += 1) {
    const candidate = locator.nth(index)
    if (await candidate.isVisible()) {
      await candidate.fill(value)
      return
    }
  }

  throw new Error(`No visible input matched ${locator}`)
}
