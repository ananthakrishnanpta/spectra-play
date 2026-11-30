import { useEffect } from 'react'
import { Link, useParams } from 'react-router-dom'
import { useProduct } from '../features/products/hooks/useProduct'
import { useAuth } from '../features/auth/AuthContext'
import { useCart } from '../features/cart/CartContext'
import { badgeLabel } from '../lib/access'
import { rupees } from '../lib/money'
import { api } from '../services/axios'

export function ProductPage() {
  const { id } = useParams()
  const { product, status, error } = useProduct(id)
  const { account, setAccount } = useAuth()
  const { add } = useCart()

  useEffect(() => {
    if (!account || !product) return
    api.post(`/account/view/${product.id}`).then((response) => setAccount(response.data)).catch(() => {})
  }, [account?.id, product?.id])

  if (status === 'loading') return <p className="text-mute">Loading product…</p>
  if (status === 'error') return <p className="text-danger">{error}</p>
  if (!product) return null

  return (
    <div className="grid gap-8 md:grid-cols-2">
      <img src={product.imageUrl} alt={product.name} className="rounded-lg border border-line bg-white" />
      <div>
        <Link to="/" className="text-sm text-mute">Back to shop</Link>
        <p className="mt-4 text-sm uppercase tracking-wide text-mute">{product.category} · {badgeLabel(product.badge)}</p>
        <h1 className="mt-2 text-4xl">{product.name}</h1>
        <p className="mt-2 text-mute">{product.brand}</p>
        <p className="mt-4 text-2xl font-semibold">{rupees(product.price)}</p>
        <p className="mt-1 text-sm text-mute">Earn {product.pointsEarned} loyalty points on a paid order · {product.stockQuantity} in stock</p>
        <p className="mt-4 max-w-prose text-ink">{product.description}</p>
        <button
          type="button"
          disabled={product.stockQuantity < 1}
          onClick={() => add(product)}
          className="mt-6 rounded-md bg-accent px-5 py-3 font-semibold text-white disabled:bg-stone-300"
        >
          {product.stockQuantity < 1 ? 'Out of stock' : 'Add to cart'}
        </button>
      </div>
    </div>
  )
}
