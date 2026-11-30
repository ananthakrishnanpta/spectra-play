import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { useAuth } from '../features/auth/AuthContext'
import { useCart } from '../features/cart/CartContext'
import { api, readError } from '../services/axios'
import { estimate } from '../lib/quote'
import { rupees } from '../lib/money'
import { openRazorpay } from '../lib/razorpay'

export function CheckoutPage() {
  const { account, ready, setAccount } = useAuth()
  const { items, clear } = useCart()
  const navigate = useNavigate()
  const [redeem, setRedeem] = useState(false)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  if (!ready) return <p className="text-mute">Checking your account…</p>
  if (!account) return <Navigate to="/login" state={{ from: '/checkout' }} replace />
  if (items.length === 0) {
    return (
      <div>
        <h1 className="text-3xl">Nothing to pay.</h1>
        <Link to="/" className="mt-3 inline-block font-semibold text-accent">Back to shop</Link>
      </div>
    )
  }

  const quote = estimate(items, account.rewardPoints, redeem)

  function finish(result) {
    setAccount(result.account)
    clear()
    navigate(`/orders/${result.order.id}`, { state: { result } })
  }

  async function release(id) {
    await api.post('/payments/cancel', { dbOrderId: id })
  }

  async function start() {
    setBusy(true)
    setError('')
    let orderId = null
    try {
      const { data } = await api.post('/payments/orders', {
        redeemPoints: redeem,
        items: items.map((item) => ({ productId: item.productId, quantity: item.quantity })),
      })
      orderId = data.dbOrderId
      await openRazorpay({
        session: data,
        account,
        onPaid: async (response) => {
          try {
            const result = await api.post('/payments/verify', {
              dbOrderId: data.dbOrderId,
              razorpayOrderId: response.razorpay_order_id,
              razorpayPaymentId: response.razorpay_payment_id,
              razorpaySignature: response.razorpay_signature,
            })
            finish(result.data)
          } catch (err) {
            setError(readError(err))
          }
        },
        onDismiss: async () => {
          try {
            await release(data.dbOrderId)
            setError('Payment was not completed. Stock and reward points are restored.')
          } catch (err) {
            setError(readError(err))
          }
        },
      })
    } catch (err) {
      if (orderId) {
        try {
          await release(orderId)
        } catch (cancelError) {
          setError(readError(cancelError))
          setBusy(false)
          return
        }
      }
      setError(readError(err))
    } finally {
      setBusy(false)
    }
  }

  return (
    <div className="mx-auto max-w-xl">
      <h1 className="text-3xl">Checkout</h1>
      <ul className="mt-4 space-y-2 text-sm text-mute">
        {items.map((item) => (
          <li key={item.productId} className="flex justify-between gap-3">
            <span>{item.quantity} × {item.name}</span>
            <span>{rupees(item.price * item.quantity)}</span>
          </li>
        ))}
      </ul>
      <label className="mt-5 flex items-start gap-3 rounded-lg border border-line bg-white p-4 text-sm">
        <input type="checkbox" checked={redeem} onChange={(event) => setRedeem(event.target.checked)} className="mt-1" />
        <span>
          Redeem reward points, up to 10% of the order. You have {account.rewardPoints}. This estimate uses {quote.pointsRedeemed}.
        </span>
      </label>
      <dl className="mt-4 space-y-1 text-sm">
        <div className="flex justify-between"><dt>Subtotal</dt><dd>{rupees(quote.subtotal)}</dd></div>
        <div className="flex justify-between"><dt>Reward points</dt><dd>-{rupees(quote.pointsRedeemed)}</dd></div>
        <div className="flex justify-between text-lg font-semibold"><dt>Total</dt><dd>{rupees(quote.total)}</dd></div>
        <div className="flex justify-between text-mute"><dt>Loyalty points</dt><dd>{quote.loyaltyPoints}</dd></div>
      </dl>
      {error && <p className="mt-4 text-sm text-danger">{error}</p>}
      <button type="button" disabled={busy} onClick={start} className="mt-6 w-full rounded-md bg-accent py-3 font-semibold text-white disabled:opacity-60">
        {busy ? 'Opening Razorpay…' : 'Pay with Razorpay'}
      </button>
      <p className="mt-3 text-xs text-mute">
        Razorpay opens for this amount. Closing it cancels the order and returns the stock.
      </p>
    </div>
  )
}
