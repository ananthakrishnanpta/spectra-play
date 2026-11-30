import { useEffect, useState } from 'react'
import { Link, Navigate, useLocation, useParams } from 'react-router-dom'
import { useAuth } from '../features/auth/AuthContext'
import { api, readError } from '../services/axios'
import { rupees } from '../lib/money'

export function OrderPage() {
  const { id } = useParams()
  const location = useLocation()
  const result = location.state?.result
  const { account, ready } = useAuth()
  const [order, setOrder] = useState(result?.order || null)
  const [error, setError] = useState('')

  useEffect(() => {
    if (!account || result?.order) return
    api.get(`/orders/${id}`)
      .then((response) => setOrder(response.data))
      .catch((err) => setError(readError(err)))
  }, [account, id, result])

  if (!ready) return <p className="text-mute">Checking your account…</p>
  if (!account) return <Navigate to="/login" replace />
  if (error) return <p className="text-danger">{error}</p>
  if (!order) return <p className="text-mute">Loading order…</p>

  return (
    <div className="mx-auto max-w-2xl">
      {result && !result.alreadySettled && (
        <div className="mb-6 rounded-lg border border-line bg-white p-5">
          <p className="text-sm font-semibold text-accent">Payment received</p>
          <h1 className="mt-2 text-3xl">{result.account.tier} · {result.loyaltyPointsFromProducts} loyalty points</h1>
          {result.loyaltyPointsFromRewards > 0 && (
            <p className="mt-2 text-sm">Reward points added to your tier: {result.loyaltyPointsFromRewards}. {result.rewardsCompleted.join(', ')}.</p>
          )}
          <p className="mt-2 text-sm text-mute">Reward points from this order: {result.rewardPointsFromOrder}. Balance {result.account.rewardPoints}.</p>
        </div>
      )}
      <h1 className="text-3xl">{order.code}</h1>
      <p className="mt-2 text-sm text-mute">{order.status} · {order.paymentMode} · {order.buyer}</p>
      <ul className="mt-6 space-y-3">
        {order.items.map((item) => (
          <li key={`${item.productId}-${item.name}`} className="flex justify-between gap-3 rounded-lg border border-line bg-white p-3">
            <span>{item.quantity} × {item.name}</span>
            <span>{rupees(Number(item.unitPrice) * item.quantity)}</span>
          </li>
        ))}
      </ul>
      <p className="mt-4 text-right text-xl font-semibold">{rupees(order.totalAmount)}</p>
      {order.pointsRedeemed > 0 && <p className="mt-1 text-right text-sm text-mute">Reward points redeemed: {order.pointsRedeemed}</p>}
      {order.razorpayPaymentId && <p className="mt-2 text-right text-xs text-mute">{order.razorpayPaymentId}</p>}
      <Link to="/orders" className="mt-6 inline-block text-sm font-semibold text-accent">All orders</Link>
    </div>
  )
}
