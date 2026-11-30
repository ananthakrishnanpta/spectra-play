import { NavLink, Outlet } from 'react-router-dom'
import { useAuth } from '../features/auth/AuthContext'
import { useCart } from '../features/cart/CartContext'
import { can, Permission } from '../lib/access'

const links = [
  { to: '/', label: 'Shop', end: true },
  { to: '/cart', label: 'Cart' },
  { to: '/orders', label: 'Orders' },
  { to: '/rewards', label: 'Rewards' },
]

function itemClass({ isActive }) {
  return `rounded-md px-3 py-1.5 text-sm ${isActive ? 'bg-accent text-white' : 'text-ink hover:bg-white'}`
}

export function Shell() {
  const { account, ready, logout } = useAuth()
  const { count, notice } = useCart()
  const tierWidth = account ? Math.min(100, (account.pointsIntoTier / account.pointsPerTier) * 100) : 0

  return (
    <div className="min-h-screen">
      <header className="sticky top-0 z-20 border-b border-line bg-paper/95 backdrop-blur">
        <div className="mx-auto flex max-w-6xl items-center gap-4 px-4 py-3">
          <NavLink to="/" className="font-display text-xl text-accent">
            Northline
          </NavLink>
          <nav className="hidden items-center gap-1 md:flex">
            {links.map((link) => (
              <NavLink key={link.to} to={link.to} end={link.end} className={itemClass}>
                {link.label}
              </NavLink>
            ))}
            {can(account, Permission.PRODUCT_WRITE) && (
              <NavLink to="/admin/products" className={itemClass}>Products</NavLink>
            )}
            {can(account, Permission.USER_READ) && (
              <NavLink to="/admin/users" className={itemClass}>Users</NavLink>
            )}
          </nav>
          <div className="ml-auto flex items-center gap-3">
            {account && (
              <div className="hidden items-center gap-3 md:flex">
                <div>
                  <p className="text-xs text-mute">{account.tier} tier</p>
                  <div className="mt-1 h-1.5 w-24 overflow-hidden rounded-full bg-line">
                    <div className="h-full bg-accent" style={{ width: `${tierWidth}%` }} />
                  </div>
                </div>
                <div className="text-right text-xs leading-tight">
                  <p>{account.roles[0]}</p>
                  <p className="text-mute">{account.rewardPoints} reward points</p>
                </div>
              </div>
            )}
            <NavLink to="/cart" className="rounded-md border border-line bg-white px-3 py-1.5 text-sm">
              Cart ({count})
            </NavLink>
            {ready && (account ? (
              <button type="button" onClick={logout} className="text-sm text-mute hover:text-ink">
                Sign out
              </button>
            ) : (
              <NavLink to="/login" className="rounded-md bg-accent px-3 py-1.5 text-sm font-semibold text-white">
                Sign in
              </NavLink>
            ))}
          </div>
        </div>
      </header>
      <main className="mx-auto max-w-6xl px-4 py-8 pb-24">
        <Outlet />
      </main>
      {notice && (
        <div className="fixed bottom-20 left-1/2 z-30 -translate-x-1/2 rounded-md bg-ink px-4 py-2 text-sm text-white md:bottom-6">
          {notice}
        </div>
      )}
      <nav className="fixed inset-x-0 bottom-0 z-20 flex border-t border-line bg-paper md:hidden">
        {links.map((link) => (
          <NavLink key={link.to} to={link.to} end={link.end} className="flex-1 py-3 text-center text-xs text-mute aria-[current=page]:text-accent">
            {link.label}
          </NavLink>
        ))}
      </nav>
    </div>
  )
}
