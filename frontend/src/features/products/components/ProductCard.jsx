import { Link } from 'react-router-dom'
import { badgeLabel } from '../../../lib/access'
import { rupees } from '../../../lib/money'

export function ProductCard({ product, onAdd }) {
  const out = product.stockQuantity < 1
  return (
    <article className="flex h-full flex-col overflow-hidden rounded-lg border border-line bg-white">
      <Link to={`/product/${product.id}`} className="block bg-stone-100">
        <img src={product.imageUrl} alt="" className="aspect-[4/3] w-full object-cover" />
      </Link>
      <div className="flex flex-1 flex-col p-4">
        <p className="text-xs uppercase tracking-wide text-mute">{badgeLabel(product.badge)} · {product.category}</p>
        <Link to={`/product/${product.id}`} className="mt-1 text-lg leading-snug text-ink">{product.name}</Link>
        <p className="mt-1 text-sm text-mute">{product.brand}</p>
        <div className="mt-auto flex items-end justify-between gap-3 pt-4">
          <div>
            <p className="text-lg font-semibold">{rupees(product.price)}</p>
            <p className="text-xs text-mute">Earn {product.pointsEarned} points</p>
          </div>
          <button
            type="button"
            disabled={out}
            onClick={() => onAdd(product)}
            className="rounded-md bg-accent px-3 py-2 text-sm font-semibold text-white disabled:bg-stone-300"
          >
            {out ? 'Out of stock' : 'Add to cart'}
          </button>
        </div>
      </div>
    </article>
  )
}
