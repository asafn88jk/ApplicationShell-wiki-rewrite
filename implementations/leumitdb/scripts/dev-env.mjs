export const LOCAL_DEV_IBMI_PASSWORD_KEY_ID = 'local-dev'
export const LOCAL_DEV_IBMI_PASSWORD_KEY = 'MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY='

export function buildDevEnvironment(processEnv, backendPort) {
  const backendEnv = {
    ...processEnv,
    LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD: processEnv.LEUMITDB_BOOTSTRAP_ADMIN_PASSWORD ?? 'admin-dev-password',
    LEUMITDB_BOOTSTRAP_ADMIN_USERNAME: processEnv.LEUMITDB_BOOTSTRAP_ADMIN_USERNAME ?? 'admin',
    // Required for saving IBM i connection profile passwords. This is a dev-only
    // deterministic key for the in-memory H2 runtime started by this launcher.
    LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY:
      processEnv.LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY ?? LOCAL_DEV_IBMI_PASSWORD_KEY,
    LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY_ID:
      processEnv.LEUMITDB_CRYPTO_IBMI_PASSWORD_ACTIVE_KEY_ID ?? LOCAL_DEV_IBMI_PASSWORD_KEY_ID,
    SERVER_PORT: backendPort,
  }

  const frontendEnv = {
    ...processEnv,
    VITE_API_BASE_URL: processEnv.VITE_API_BASE_URL ?? `http://localhost:${backendPort}`,
  }

  return { backendEnv, frontendEnv }
}
