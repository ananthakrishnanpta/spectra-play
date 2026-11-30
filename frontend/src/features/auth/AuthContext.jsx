import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { api, TOKEN_KEY } from '../../services/axios'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [account, setAccount] = useState(null)
  const [ready, setReady] = useState(false)

  useEffect(() => {
    const token = localStorage.getItem(TOKEN_KEY)
    if (!token) {
      setReady(true)
      return
    }
    api.post('/account/sync')
      .then((response) => setAccount(response.data))
      .catch(() => localStorage.removeItem(TOKEN_KEY))
      .finally(() => setReady(true))
  }, [])

  async function accept(data) {
    localStorage.setItem(TOKEN_KEY, data.token)
    const synced = await api.post('/account/sync')
    setAccount(synced.data)
    return synced.data
  }

  const value = useMemo(() => ({
    account,
    ready,
    setAccount,
    async login(login, password) {
      const { data } = await api.post('/auth/login', { login, password })
      return accept(data)
    },
    async register(body) {
      const { data } = await api.post('/auth/register', body)
      return accept(data)
    },
    logout() {
      localStorage.removeItem(TOKEN_KEY)
      setAccount(null)
    },
  }), [account, ready])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used inside AuthProvider')
  return context
}
