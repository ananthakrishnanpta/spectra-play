import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { ProductCard } from '../features/products/components/ProductCard'
import { useProducts } from '../features/products/hooks/useProduct'
import { useAuth } from '../features/auth/AuthContext'
import { useCart } from '../features/cart/CartContext'

export function ShopPage() {
  const { products, status, error } = useProducts()
  const { account } = useAuth()
  const { add } = useCart()
  const [query, setQuery] = useState('')
  const [category, setCategory] = useState('All')

  const categories = useMemo(() => {
    const names = new Set(products.map((product) => product.category))
    return ['All', ...names]
  }, [products])

  const visible = products.filter((product) => {
    const matchesCategory = category === 'All' || product.category === category
    const haystack = `${product.name} ${product.brand} ${product.description || ''}`.toLowerCase()
    return matchesCategory && haystack.includes(query.trim().toLowerCase())
  })

  const nextReward = account?.rewards?.find((reward) => !reward.completed)

  return (
    <div className="space-y-10">
      <section className="grid gap-6 rounded-lg border border-line bg-white p-6 md:grid-cols-[1.4fr_0.8fr] md:p-8">
        <div>
          <p className="text-sm text-accent">Desk and home electronics</p>
          <h1 className="mt-2 max-w-xl text-4xl leading-tight md:text-5xl">
            In stock, ready to ship.
          </h1>
          <p className="mt-3 max-w-lg text-mute">
            Headsets, keyboards, mice, and monitors. Sign in to earn loyalty points, and pay with Razorpay.
          </p>
          <div className="mt-5 flex flex-wrap gap-3">
            <a href="#catalog" className="rounded-md bg-accent px-4 py-2 font-semibold text-white">Browse products</a>
            <Link to="/cart" className="rounded-md border border-line bg-paper px-4 py-2">View cart</Link>
          </div>
        </div>
        <aside className="rounded-md bg-paper p-5">
          <p className="text-sm text-mute">Next reward</p>
          {account && nextReward ? (
            <>
              <h2 className="mt-2 text-2xl">{nextReward.title}</h2>
              <p className="mt-2 text-sm text-mute">{nextReward.detail}</p>
              <p className="mt-4 text-sm">{nextReward.progress}/{nextReward.goal} · {nextReward.loyaltyPoints} loyalty points</p>
            </>
          ) : (
            <>
              <h2 className="mt-2 text-2xl">{account ? 'Rewards are complete' : 'Sign in for rewards'}</h2>
              <p className="mt-2 text-sm text-mute">
                {account
                  ? 'Paid orders still add loyalty points and reward points.'
                  : 'Anita is a customer, Ravi is staff, and Meera is an admin.'}
              </p>
              {!account && <Link to="/login" className="mt-4 inline-block text-sm font-semibold text-accent">Sign in</Link>}
            </>
          )}
        </aside>
      </section>

      <section id="catalog" className="space-y-4">
        <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
          <h2 className="text-3xl">Catalog</h2>
          <input
            value={query}
            onChange={(event) => setQuery(event.target.value)}
            placeholder="Search products"
            className="w-full rounded-md border border-line bg-white px-3 py-2 md:max-w-xs"
          />
        </div>
        <div className="flex flex-wrap gap-2">
          {categories.map((name) => (
            <button
              key={name}
              type="button"
              onClick={() => setCategory(name)}
              className={`rounded-full border px-3 py-1 text-sm ${category === name ? 'border-accent bg-accent text-white' : 'border-line bg-white'}`}
            >
              {name}
            </button>
          ))}
        </div>
        {status === 'loading' && <p className="text-mute">Loading products…</p>}
        {status === 'error' && <p className="text-danger">{error}</p>}
        {status === 'ready' && visible.length === 0 && (
          <p className="text-mute">No products match that search.</p>
        )}
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {visible.map((product) => (
            <ProductCard key={product.id} product={product} onAdd={add} />
          ))}
        </div>
      </section>
    </div>
  )
}
