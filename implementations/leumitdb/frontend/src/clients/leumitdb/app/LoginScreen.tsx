import { useState } from 'react'
import type { LoginRequest } from '../../../generated/contracts/leumitdb'
import { LoginSurfaceHost } from '../../../shell/public-api'

type LoginScreenProps = {
  errorMessage?: string | null
  isSubmitting?: boolean
  onLogin: (credentials: LoginRequest) => Promise<void>
}

export function LoginScreen({ errorMessage, isSubmitting = false, onLogin }: LoginScreenProps) {
  const [credentials, setCredentials] = useState<LoginRequest>({ password: '', username: '' })

  async function handleSubmit() {
    await onLogin({
      password: credentials.password,
      username: credentials.username.trim(),
    })
  }

  return (
    <LoginSurfaceHost
      credentials={credentials}
      errorMessage={errorMessage}
      isSubmitting={isSubmitting}
      onCredentialsChange={setCredentials}
      onSubmit={handleSubmit}
      summary="Use your LeumitDB account to open the product activities."
      title="Sign in to LeumitDB"
    />
  )
}
