/* global process */
import { defineConfig, devices } from '@playwright/test'
import { dirname } from 'node:path'
import { fileURLToPath } from 'node:url'

const frontendDir = dirname(fileURLToPath(import.meta.url))

export default defineConfig({
  testDir: './e2e',
  fullyParallel: false,
  outputDir: './test-results',
  reporter: [['list']],
  use: {
    baseURL: 'http://127.0.0.1:5173',
    trace: 'on-first-retry',
  },
  webServer: {
    command: 'pnpm --dir .. dev',
    cwd: frontendDir,
    env: {
      LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD: process.env.LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD ?? 'admin-dev-password',
      LEUMITDB_BOOTSTRAP_ADMIN_USERNAME: process.env.LEUMITDB_BOOTSTRAP_ADMIN_USERNAME ?? 'admin',
    },
    reuseExistingServer: true,
    timeout: 180_000,
    url: 'http://127.0.0.1:5173',
  },
  projects: [
    {
      name: 'chromium',
      use: { ...devices['Desktop Chrome'] },
    },
  ],
})
