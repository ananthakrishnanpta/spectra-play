import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { Field, controlClass } from '../components/Field'
import { useAuth } from '../features/auth/AuthContext'
import { readError } from '../services/axios'

const demos = [
  ['Anita · customer', 'anita@northline.shop', 'Customer#12345'],
  ['Ravi · staff', 'ravi@northline.shop', 'Staff#12345'],
  ['Meera · admin', 'meera@northline.shop', 'Admin#12345'],
]

export function LoginPage() {
  const { login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState({ login: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function submit(event, override) {
    event?.preventDefault()
    const body = override || form
    setBusy(true)
    setError('')
    try {
      await login(body.login, body.password)
      navigate(location.state?.from || '/', { replace: true })
    } catch (err) {
      setError(readError(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="mx-auto max-w-md">
      <h1 className="text-4xl">Sign in</h1>
      <p className="mt-2 text-mute">Use your username or email. Your role comes from the account, not from the browser.</p>
      <form onSubmit={submit} className="mt-6 space-y-4">
        <Field label="Username or email">
          <input className={controlClass} value={form.login} onChange={(event) => setForm({ ...form, login: event.target.value })} autoComplete="username" />
        </Field>
        <Field label="Password">
          <input type="password" className={controlClass} value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} autoComplete="current-password" />
        </Field>
        {error && <p className="text-sm text-danger">{error}</p>}
        <button type="submit" disabled={busy} className="w-full rounded-md bg-accent py-3 font-semibold text-white disabled:opacity-60">
          {busy ? 'Signing in…' : 'Sign in'}
        </button>
      </form>
      <div className="mt-6 flex flex-wrap gap-2">
        {demos.map(([label, loginName, password]) => (
          <button key={label} type="button" className="rounded-full border border-line bg-white px-3 py-1.5 text-sm" onClick={(event) => submit(event, { login: loginName, password })}>
            {label}
          </button>
        ))}
      </div>
      <p className="mt-4 text-sm text-mute">New here? <Link to="/register" className="font-semibold text-accent">Create an account</Link></p>
    </div>
  )
}
