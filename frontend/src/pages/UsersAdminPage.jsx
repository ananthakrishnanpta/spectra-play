import { useEffect, useState } from 'react'
import { Navigate } from 'react-router-dom'
import { useAuth } from '../features/auth/AuthContext'
import { can, Permission } from '../lib/access'
import { api, readError } from '../services/axios'

const ROLES = ['CUSTOMER', 'STAFF', 'ADMIN']

export function UsersAdminPage() {
  const { account, ready, setAccount } = useAuth()
  const [people, setPeople] = useState([])
  const [error, setError] = useState('')
  const [status, setStatus] = useState('loading')
  const manage = can(account, Permission.USER_MANAGE)

  useEffect(() => {
    if (!account || !can(account, Permission.USER_READ)) return
    api.get('/admin/users')
      .then((response) => {
        setPeople(response.data)
        setStatus('ready')
      })
      .catch((err) => {
        setError(readError(err))
        setStatus('error')
      })
  }, [account])

  if (!ready) return <p className="text-mute">Checking your account…</p>
  if (!account) return <Navigate to="/login" state={{ from: '/admin/users' }} replace />
  if (!can(account, Permission.USER_READ)) return <Navigate to="/forbidden" replace />

  async function save(person, roles, enabled) {
    setError('')
    try {
      const { data } = await api.put(`/admin/users/${person.id}`, { roles, enabled })
      setPeople((current) => current.map((item) => item.id === data.id ? data : item))
      if (data.id === account.id) {
        const synced = await api.post('/account/sync')
        setAccount(synced.data)
      }
    } catch (err) {
      setError(readError(err))
    }
  }

  return (
    <div>
      <h1 className="text-3xl">Users</h1>
      <p className="mt-2 max-w-2xl text-sm text-mute">
        Roles are bundles of permissions. Staff can read this list. Only an admin can change it, and the last admin cannot be removed.
      </p>
      {status === 'loading' && <p className="mt-6 text-mute">Loading users…</p>}
      {error && <p className="mt-4 text-sm text-danger">{error}</p>}
      <div className="mt-6 space-y-3">
        {people.map((person) => (
          <article key={person.id} className="rounded-lg border border-line bg-white p-4">
            <div className="flex flex-wrap items-baseline justify-between gap-2">
              <h2 className="text-xl">{person.username}</h2>
              <p className="text-sm text-mute">{person.tier} · {person.loyaltyPoints} loyalty points</p>
            </div>
            <p className="text-sm text-mute">{person.email}</p>
            <div className="mt-3 flex flex-wrap gap-3 text-sm">
              {ROLES.map((role) => (
                <label key={role} className="flex items-center gap-2">
                  <input
                    type="checkbox"
                    disabled={!manage}
                    checked={person.roles.includes(role)}
                    onChange={(event) => {
                      const roles = event.target.checked
                        ? [...person.roles, role]
                        : person.roles.filter((item) => item !== role)
                      if (roles.length === 0) return
                      save(person, roles, person.enabled)
                    }}
                  />
                  {role.charAt(0) + role.slice(1).toLowerCase()}
                </label>
              ))}
              <label className="flex items-center gap-2">
                <input
                  type="checkbox"
                  disabled={!manage}
                  checked={person.enabled}
                  onChange={(event) => save(person, person.roles, event.target.checked)}
                />
                Enabled
              </label>
            </div>
            <p className="mt-3 text-xs text-mute">{person.permissions.join(' · ')}</p>
          </article>
        ))}
      </div>
    </div>
  )
}
