import { createContext, useContext, useEffect, useMemo, useState } from 'react'

const KEY = 'northline_cart'
const CartContext = createContext(null)

function load() {
  try {
    const parsed = JSON.parse(localStorage.getItem(KEY) || '[]')
    return Array.isArray(parsed) ? parsed : []
  } catch {
    return []
  }
}

export function CartProvider({ children }) {
  const [items, setItems] = useState(load)
  const [notice, setNotice] = useState('')

  useEffect(() => {
    localStorage.setItem(KEY, JSON.stringify(items))
  }, [items])

  useEffect(() => {
    if (!notice) return undefined
    const timer = setTimeout(() => setNotice(''), 2400)
    return () => clearTimeout(timer)
  }, [notice])

  const value = useMemo(() => {
    const count = items.reduce((sum, item) => sum + item.quantity, 0)
    return {
      items,
      count,
      notice,
      add(product) {
        setItems((current) => {
          const found = current.find((item) => item.productId === product.id)
          if (found) {
            if (found.quantity >= Math.min(8, product.stockQuantity)) return current
            return current.map((item) => item.productId === product.id
              ? { ...item, quantity: item.quantity + 1, stockQuantity: product.stockQuantity }
              : item)
          }
          if (product.stockQuantity < 1) return current
          return [...current, {
            productId: product.id,
            name: product.name,
            price: Number(product.price),
            imageUrl: product.imageUrl,
            badge: product.badge,
            quantity: 1,
            pointsEarned: product.pointsEarned,
            category: product.category,
            brand: product.brand,
            stockQuantity: product.stockQuantity,
          }]
        })
        setNotice(`${product.name} added to cart`)
      },
      setQuantity(productId, quantity) {
        setItems((current) => current.flatMap((item) => {
          if (item.productId !== productId) return [item]
          const next = Math.max(0, Math.min(quantity, 8, item.stockQuantity))
          return next === 0 ? [] : [{ ...item, quantity: next }]
        }))
      },
      remove(productId) {
        setItems((current) => current.filter((item) => item.productId !== productId))
      },
      clear() {
        setItems([])
      },
    }
  }, [items, notice])

  return <CartContext.Provider value={value}>{children}</CartContext.Provider>
}

export function useCart() {
  const context = useContext(CartContext)
  if (!context) throw new Error('useCart must be used inside CartProvider')
  return context
}
