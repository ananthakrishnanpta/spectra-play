import { useEffect, useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import { useAuth } from '../features/auth/AuthContext'
import { api, readError } from '../services/axios'
import { can, Permission } from '../lib/access'
import { rupees } from '../lib/money'

export function OrdersPage() {
  const { account, ready } = useAuth()
  const [orders, setOrders] = useState([])
  const [error, setError] = useState('')
  const [status, setStatus] = useState('loading')

  useEffect(() => {
    if (!account) return
    api.get('/orders')
      .then((response) => {
        setOrders(response.data)
        setStatus('ready')
      })
      .catch((err) => {
        setError(readError(err))
        setStatus('error')
      })
  }, [account])

  if (!ready) return <p className="text-mute">Checking your account…</p>
  if (!account) return <Navigate to="/login" state={{ from: '/orders' }} replace />

  const manage = can(account, Permission.ORDER_MANAGE)

  return (
    <div>
      <h1 className="text-3xl">{manage ? 'All orders' : 'Your orders'}</h1>
      <p className="mt-2 text-sm text-mute">
        {manage ? 'Staff can see every order, not only their own.' : 'Customers only see their own orders.'}
      </p>
      {status === 'loading' && <p className="mt-6 text-mute">Loading orders…</p>}
      {status === 'error' && <p className="mt-6 text-danger">{error}</p>}
      {status === 'ready' && orders.length === 0 && <p className="mt-6 text-mute">No orders yet.</p>}
      <div className="mt-6 space-y-3">
        {orders.map((order) => (
          <Link key={order.id} to={`/orders/${order.id}`} className="block rounded-lg border border-line bg-white p-4">
            <div className="flex items-center justify-between gap-3">
              <p className="font-medium">{order.code}</p>
              <p className="font-semibold">{rupees(order.totalAmount)}</p>
            </div>
            <p className="mt-1 text-sm text-mute">{order.status} · {order.paymentMode}{manage ? ` · ${order.buyer}` : ''}</p>
          </Link>
        ))}
      </div>
    </div>
  )
}
