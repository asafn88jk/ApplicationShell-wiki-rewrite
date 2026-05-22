import { Button, Input } from '../ui'
import './styles.css'

export type LoginSurfaceCredentials = {
  password: string
  username: string
}

export type LoginSurfaceHostProps = {
  credentials: LoginSurfaceCredentials
  errorMessage?: string | null
  isSubmitting?: boolean
  onCredentialsChange: (credentials: LoginSurfaceCredentials) => void
  onSubmit: () => Promise<void> | void
  summary: string
  title: string
}

export function LoginSurfaceHost({
  credentials,
  errorMessage,
  isSubmitting = false,
  onCredentialsChange,
  onSubmit,
  summary,
  title,
}: LoginSurfaceHostProps) {
  const username = credentials.username
  const password = credentials.password
  const canSubmit = Boolean(username.trim() && password && !isSubmitting)

  return (
    <main className="loginScreen" aria-labelledby="login-title">
      <div className="loginScreen__card">
        <p className="loginScreen__eyebrow">Authenticated workspace</p>
        <h1 id="login-title">{title}</h1>
        <p className="loginScreen__summary">{summary}</p>
        {errorMessage ? <div role="alert" className="loginScreen__alert">{errorMessage}</div> : null}
        <Input
          autoComplete="username"
          disabled={isSubmitting}
          label="Username"
          onChange={(event) => onCredentialsChange({ ...credentials, username: event.currentTarget.value })}
          required
          value={username}
        />
        <Input
          autoComplete="current-password"
          disabled={isSubmitting}
          label="Password"
          onChange={(event) => onCredentialsChange({ ...credentials, password: event.currentTarget.value })}
          required
          type="password"
          value={password}
        />
        <Button
          disabled={!canSubmit}
          onClick={() => void onSubmit()}
          variant="primary"
        >
          {isSubmitting ? 'Signing in...' : 'Sign in'}
        </Button>
      </div>
    </main>
  )
}
