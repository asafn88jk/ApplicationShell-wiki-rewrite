import { expect, test } from '@playwright/test'
import {
  activateShellActivity,
  expectConnectionsContextMenuCoverage,
  expectExplorerTree,
  expectNoFakeShellText,
  expectSemanticShellActivities,
  expectSemanticShellFrame,
  loginToProduct,
} from './product-readiness-helpers'

test('authenticated product shell exposes SemanticWorkbench regions, activities, explorer tree, and context menus', async ({
  page,
}) => {
  await loginToProduct(page)

  await expect(page.getByTestId('product-blocked-root')).toHaveCount(0)
  await expectSemanticShellFrame(page)
  await expectSemanticShellActivities(page)

  await activateShellActivity(page, 'connections.activity')
  await expectExplorerTree(page)
  await expect(page.getByTestId('shell.editorArea')).toContainText(/IBM i PROD|Connections/i)
  await expectConnectionsContextMenuCoverage(page)
  await expectNoFakeShellText(page)
})
