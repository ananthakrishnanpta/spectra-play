import { Link } from 'react-router-dom'
import { useCart } from '../features/cart/CartContext'
import { estimate } from '../lib/quote'
import { rupees } from '../lib/money'

export function CartPage() {
  const { items, setQuantity, remove } = useCart()
  if (items.length === 0) {
    return (
      <div>
        <h1 className="text-3xl">Your cart is empty.</h1>
        <p className="mt-2 text-mute">The catalog is stocked.</p>
        <Link to="/" className="mt-4 inline-block font-semibold text-accent">Browse products</Link>
      </div>
    )
  }

  const quote = estimate(items, 0, false)

  return (
    <div className="grid gap-8 lg:grid-cols-[1.4fr_0.7fr]">
      <div>
        <h1 className="text-3xl">Cart</h1>
        <ul className="mt-5 space-y-3">
          {items.map((item) => (
            <li key={item.productId} className="flex gap-4 rounded-lg border border-line bg-white p-3">
              <img src={item.imageUrl} alt="" className="h-20 w-24 rounded-md bg-stone-100 object-cover" />
              <div className="flex-1">
                <p className="font-medium">{item.name}</p>
                <p className="text-sm text-mute">{item.category} · {item.pointsEarned} points each</p>
                <div className="mt-2 flex items-center gap-2">
                  <button type="button" className="h-8 w-8 rounded border border-line" onClick={() => setQuantity(item.productId, item.quantity - 1)}>−</button>
                  <span className="w-6 text-center text-sm">{item.quantity}</span>
                  <button type="button" className="h-8 w-8 rounded border border-line" onClick={() => setQuantity(item.productId, item.quantity + 1)}>+</button>
                  <button type="button" className="ml-2 text-sm text-mute" onClick={() => remove(item.productId)}>Remove</button>
                </div>
              </div>
              <p className="font-medium">{rupees(item.price * item.quantity)}</p>
            </li>
          ))}
        </ul>
      </div>
      <aside className="h-fit rounded-lg border border-line bg-white p-5">
        <p className="text-sm text-mute">Loyalty points if this order is paid</p>
        <p className="text-3xl">{quote.loyaltyPoints}</p>
        {quote.multiItem && <p className="mt-2 text-sm text-mute">Orders with three or more items include 40 extra loyalty points.</p>}
        <p className="mt-4 text-lg font-semibold">{rupees(quote.total)}</p>
        <Link to="/checkout" className="mt-4 block rounded-md bg-accent py-3 text-center font-semibold text-white">Checkout</Link>
      </aside>
    </div>
  )
}
