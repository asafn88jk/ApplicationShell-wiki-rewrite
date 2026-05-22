import { useEffect, useState } from 'react'
import type { LoginRequest } from '../../../generated/contracts/leumitdb'
import { login, logout, restoreSession, type AuthenticatedUser } from '../api/auth'
import { LeumitApiError } from '../api/http'
import { LoginScreen } from './LoginScreen'
import { ProductShell } from './ProductShell'

type SessionState =
  | { status: 'restoring' }
  | { status: 'anonymous'; message?: string | null }
  | { status: 'authenticated'; user: AuthenticatedUser }

export function App() {
  const [session, setSession] = useState<SessionState>({ status: 'restoring' })
  const [loginPending, setLoginPending] = useState(false)

  useEffect(() => {
    let isMounted = true

    async function restore() {
      try {
        const user = await restoreSession()
        if (isMounted) {
          setSession({ status: 'authenticated', user })
        }
      } catch (error) {
        if (isMounted) {
          setSession({ message: isUnauthorized(error) ? null : toErrorMessage(error), status: 'anonymous' })
        }
      }
    }

    void restore()

    return () => {
      isMounted = false
    }
  }, [])

  async function handleLogin(credentials: LoginRequest) {
    setLoginPending(true)
    try {
      setSession({ status: 'authenticated', user: await login(credentials) })
    } catch (error) {
      setSession({ message: toErrorMessage(error), status: 'anonymous' })
    } finally {
      setLoginPending(false)
    }
  }

  async function handleLogout() {
    try {
      await logout()
    } finally {
      setSession({ status: 'anonymous' })
    }
  }

  if (session.status === 'restoring') {
    return (
      <main className="activityState" aria-live="polite">
        <h1>Loading LeumitDB</h1>
      </main>
    )
  }

  if (session.status === 'anonymous') {
    return <LoginScreen errorMessage={session.message} isSubmitting={loginPending} onLogin={handleLogin} />
  }

  return <ProductShell currentUser={session.user} onLogout={handleLogout} />
}

function isUnauthorized(error: unknown) {
  return error instanceof LeumitApiError && error.status === 401
}

function toErrorMessage(error: unknown) {
  return error instanceof Error ? error.message : 'Request failed'
}
