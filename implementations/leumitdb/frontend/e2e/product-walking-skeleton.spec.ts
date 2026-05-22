/* global URL */
import { expect, test } from '@playwright/test'
import {
  activateShellActivity,
  expectConnectionsContextMenuCoverage,
  expectExplorerTree,
  expectNoFakeShellText,
  expectSemanticShellActivities,
  expectSemanticShellFrame,
  isLeumitApiResponse,
  loginToProduct,
  logoutFromProduct,
} from './product-readiness-helpers'

test.describe('LeumitDB product walking skeleton', () => {
  test('covers login, shell navigation, backend-backed User Admin activity, and logout', async ({ page }) => {
    const apiHits: string[] = []
    page.on('response', (response) => {
      const url = new URL(response.url())
      if (url.pathname.startsWith('/api/leumitdb/')) {
        apiHits.push(`${response.request().method()} ${url.pathname} ${response.status()}`)
      }
    })

    await loginToProduct(page)

    await expectSemanticShellFrame(page)
    await expectSemanticShellActivities(page)

    const hasSuccessfulUsersHit = () => apiHits.some((hit) => /^GET \/api\/leumitdb\/users(?:\/| )/.test(hit) && / 2\d\d$/.test(hit))
    const usersResponsePromise = hasSuccessfulUsersHit()
      ? undefined
      : page.waitForResponse(
          (response) => isLeumitApiResponse(response, '/api/leumitdb/users') && response.request().method() === 'GET',
        )

    await activateShellActivity(page, 'user-admin.activity')

    if (usersResponsePromise) {
      const usersResponse = await usersResponsePromise
      expect(usersResponse.ok(), `User Admin must be backend-backed by GET /api/leumitdb/users. API hits: ${apiHits.join(', ')}`).toBeTruthy()
    }
    expect(hasSuccessfulUsersHit(), `User Admin must call GET /api/leumitdb/users successfully. API hits: ${apiHits.join(', ')}`).toBeTruthy()
    await expect(page.getByTestId('shell.editorArea')).toContainText(/User administration|admin/i)
    await expectExplorerTree(page)
    await expectNoFakeShellText(page)

    await activateShellActivity(page, 'connections.activity')
    await expect(page.getByTestId('shell.editorArea')).toContainText(/IBM i PROD|Connections/i)
    await expectExplorerTree(page)
    await expectConnectionsContextMenuCoverage(page)
    await expectNoFakeShellText(page)

    await activateShellActivity(page, 'metadataCatalog.activity')
    await expect(page.getByTestId('shell.editorArea')).toContainText(/Metadata Catalog|Default L0 catalog|CLAIMS/i)
    await expectExplorerTree(page)
    await expectNoFakeShellText(page)

    await activateShellActivity(page, 'virtualDatabases.activity')
    await expect(page.getByTestId('shell.editorArea')).toContainText(/Virtual Databases|Claims VDB|CLAIMS_ENRICHED/i)
    await expectExplorerTree(page)
    await expectNoFakeShellText(page)

    await activateShellActivity(page, 'functionPacks.activity')
    await expect(page.getByTestId('shell.editorArea')).toContainText(/Function Packs|missing backend capability|backend capability/i)
    await expectNoFakeShellText(page)

    await activateShellActivity(page, 'management.activity')
    await expect(page.getByTestId('shell.editorArea')).toContainText(/Management|missing backend capability|backend capability/i)
    await expectNoFakeShellText(page)

    await logoutFromProduct(page)
  })
})
