import assert from 'node:assert/strict'
import { describe, it } from 'node:test'
import { buildDevEnvironment, LOCAL_DEV_IBMI_PASSWORD_KEY } from './dev-env.mjs'

describe('dev environment launcher defaults', () => {
  it('supplies bootstrap admin and IBM i password crypto settings for local dev', () => {
    const { backendEnv, frontendEnv } = buildDevEnvironment({}, '8080')

    assert.equal(backendEnv.LEUMITDB_BOOTSTRAP_ADMIN_USERNAME, 'admin')
    assert.equal(backendEnv.LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD, 'admin-dev-password')
    assert.equal(backendEnv.LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY_ID, 'local-dev')
    assert.equal(backendEnv.LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY, LOCAL_DEV_IBMI_PASSWORD_KEY)
    assert.equal(Buffer.from(backendEnv.LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY, 'base64').length, 32)
    assert.equal(frontendEnv.VITE_API_BASE_URL, 'http://localhost:8080')
  })

  it('preserves explicit caller-provided backend secrets and API target', () => {
    const { backendEnv, frontendEnv } = buildDevEnvironment(
      {
        LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD: 'custom-admin-password',
        LEUMITDB_BOOTSTRAP_ADMIN_USERNAME: 'root',
        LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY: 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa=',
        LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY_ID: 'custom-key',
        VITE_API_BASE_URL: 'http://localhost:9999',
      },
      '8081',
    )

    assert.equal(backendEnv.LEUMITDB_BOOTSTRAP_ADMIN_USERNAME, 'root')
    assert.equal(backendEnv.LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD, 'custom-admin-password')
    assert.equal(backendEnv.LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY_ID, 'custom-key')
    assert.equal(backendEnv.LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY, 'aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa=')
    assert.equal(backendEnv.SERVER_PORT, '8081')
    assert.equal(frontendEnv.VITE_API_BASE_URL, 'http://localhost:9999')
  })
})
