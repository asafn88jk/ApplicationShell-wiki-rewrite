import { expect, test } from '@playwright/test'
import {
  activateShellActivity,
  expectExplorerTree,
  expectNoFakeShellText,
  expectSemanticShellActivities,
  expectSemanticShellFrame,
  loginToProduct,
} from './product-readiness-helpers'

const visualViewports = [
  { name: '1440px', width: 1440, height: 1000 },
  { name: '1920px', width: 1920, height: 1080 },
]

const visualActivities = [
  { activityId: 'user-admin.activity', name: 'user-admin', expectedEditorText: /User administration|admin/i },
  { activityId: 'connections.activity', name: 'connections', expectedEditorText: /IBM i PROD|Connections/i },
  { activityId: 'metadataCatalog.activity', name: 'metadata-catalog', expectedEditorText: /Metadata Catalog|Default L0 catalog|CLAIMS/i },
  { activityId: 'virtualDatabases.activity', name: 'virtual-databases', expectedEditorText: /Virtual Databases|Claims VDB|CLAIMS_ENRICHED/i },
  { activityId: 'functionPacks.activity', name: 'function-packs', expectedEditorText: /Function Packs|missing backend capability|backend capability/i },
  { activityId: 'management.activity', name: 'management', expectedEditorText: /Management|missing backend capability|backend capability/i },
]

test.describe('LeumitDB visual readiness evidence', () => {
  for (const viewport of visualViewports) {
    test(`captures product activity screenshot evidence at ${viewport.name}`, async ({ page }, testInfo) => {
      await page.setViewportSize({ width: viewport.width, height: viewport.height })
      await loginToProduct(page)
      await expectSemanticShellFrame(page)
      await expectSemanticShellActivities(page)

      for (const activity of visualActivities) {
        await activateShellActivity(page, activity.activityId)
        await expect(page.getByTestId('shell.editorArea')).toContainText(activity.expectedEditorText)
        await expectExplorerTree(page)
        await expectNoFakeShellText(page)

        await page.screenshot({
          fullPage: true,
          path: testInfo.outputPath(`leumitdb-${activity.name}-${viewport.name}.png`),
        })
      }
    })
  }
})
