import { test } from '@playwright/test'
import { expectNoFakeShellText } from './product-readiness-helpers'

test('regression guard: product-ready UI must not expose blocked, fake-shell, fixture, or debug strings', async ({ page }) => {
  await page.goto('/')
  await expectNoFakeShellText(page)
})
