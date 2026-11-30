import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Field, controlClass } from '../components/Field'
import { useAuth } from '../features/auth/AuthContext'
import { readError } from '../services/axios'

export function RegisterPage() {
  const { register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ username: '', email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  function set(key) {
    return (event) => setForm({ ...form, [key]: event.target.value })
  }

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    setError('')
    try {
      await register(form)
      navigate('/rewards', { replace: true })
    } catch (err) {
      setError(readError(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="mx-auto max-w-md">
      <h1 className="text-4xl">Create an account</h1>
      <p className="mt-2 text-mute">New accounts are customers. An admin can change the role later.</p>
      <form onSubmit={submit} className="mt-6 space-y-4">
        <Field label="Username">
          <input className={controlClass} value={form.username} onChange={set('username')} minLength={3} maxLength={20} required />
        </Field>
        <Field label="Email">
          <input type="email" className={controlClass} value={form.email} onChange={set('email')} required />
        </Field>
        <Field label="Password">
          <input type="password" className={controlClass} value={form.password} onChange={set('password')} minLength={8} required />
        </Field>
        {error && <p className="text-sm text-danger">{error}</p>}
        <button type="submit" disabled={busy} className="w-full rounded-md bg-accent py-3 font-semibold text-white">
          {busy ? 'Creating…' : 'Create account'}
        </button>
      </form>
      <p className="mt-4 text-sm text-mute">Already registered? <Link to="/login" className="font-semibold text-accent">Sign in</Link></p>
    </div>
  )
}
