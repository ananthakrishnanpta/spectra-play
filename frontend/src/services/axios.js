import axios from 'axios'

const TOKEN_KEY = 'spectra_token'

export const api = axios.create({
  baseURL: '/api',
})

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

export function readError(error) {
  return error?.response?.data?.message || error?.message || 'The shop did not answer. Try again.'
}

export { TOKEN_KEY }
