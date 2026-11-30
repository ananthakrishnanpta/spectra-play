import { useState } from 'react'
import { Navigate } from 'react-router-dom'
import { Field, controlClass } from '../components/Field'
import { useAuth } from '../features/auth/AuthContext'
import { useProducts } from '../features/products/hooks/useProduct'
import { badgeLabel, can, Permission } from '../lib/access'
import { rupees } from '../lib/money'
import { readError } from '../services/axios'
import { createProduct, deleteProduct, updateProduct, updateProductProfile, uploadProductImage } from '../services/productService'

const empty = {
  name: '',
  description: '',
  price: '',
  stockQuantity: '',
  category: 'Audio',
  brand: 'Northline',
  badge: 'STANDARD',
  pointsEarned: 20,
}

export function ProductsAdminPage() {
  const { account, ready } = useAuth()
  const { products, status, error, reload } = useProducts()
  const [form, setForm] = useState(empty)
  const [editing, setEditing] = useState(null)
  const [file, setFile] = useState(null)
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)

  if (!ready) return <p className="text-mute">Checking your account…</p>
  if (!account) return <Navigate to="/login" state={{ from: '/admin/products' }} replace />
  if (!can(account, Permission.PRODUCT_WRITE)) return <Navigate to="/forbidden" replace />

  function set(key) {
    return (event) => setForm({ ...form, [key]: event.target.value })
  }

  function edit(product) {
    setEditing(product.id)
    setForm({
      name: product.name,
      description: product.description || '',
      price: product.price,
      stockQuantity: product.stockQuantity,
      category: product.category,
      brand: product.brand,
      badge: product.badge,
      pointsEarned: product.pointsEarned,
    })
    setFile(null)
    setMessage('')
  }

  async function save(event) {
    event.preventDefault()
    setBusy(true)
    setMessage('')
    const core = {
      name: form.name,
      description: form.description,
      price: Number(form.price),
      stockQuantity: Number(form.stockQuantity),
    }
    const profile = {
      category: form.category,
      brand: form.brand,
      badge: form.badge,
      pointsEarned: Number(form.pointsEarned),
    }
    try {
      const saved = editing
        ? await updateProduct(editing, core)
        : await createProduct(core)
      await updateProductProfile(saved.id, profile)
      if (file) await uploadProductImage(saved.id, file)
      setForm(empty)
      setEditing(null)
      setFile(null)
      setMessage(editing ? 'Product updated.' : 'Product added to the catalog.')
      reload()
    } catch (err) {
      setMessage(readError(err))
    } finally {
      setBusy(false)
    }
  }

  async function remove(product) {
    if (!can(account, Permission.PRODUCT_DELETE)) return
    if (!window.confirm(`Remove ${product.name} from the catalog?`)) return
    try {
      await deleteProduct(product.id)
      reload()
    } catch (err) {
      setMessage(readError(err))
    }
  }

  return (
    <div className="grid gap-8 lg:grid-cols-[0.9fr_1.1fr]">
      <form onSubmit={save} className="space-y-3 rounded-lg border border-line bg-white p-5">
        <h1 className="text-3xl">{editing ? 'Edit product' : 'Add a product'}</h1>
        <p className="text-sm text-mute">Name, price, and stock use the product API. Category, badge, points, and the image are saved separately.</p>
        <Field label="Name"><input className={controlClass} value={form.name} onChange={set('name')} required /></Field>
        <Field label="Description"><textarea className={controlClass} rows={3} value={form.description} onChange={set('description')} /></Field>
        <div className="grid grid-cols-2 gap-3">
          <Field label="Price"><input className={controlClass} type="number" min="1" step="0.01" value={form.price} onChange={set('price')} required /></Field>
          <Field label="Stock"><input className={controlClass} type="number" min="0" value={form.stockQuantity} onChange={set('stockQuantity')} required /></Field>
          <Field label="Category"><input className={controlClass} value={form.category} onChange={set('category')} required /></Field>
          <Field label="Brand"><input className={controlClass} value={form.brand} onChange={set('brand')} required /></Field>
          <Field label="Badge">
            <select className={controlClass} value={form.badge} onChange={set('badge')}>
              {['STANDARD', 'POPULAR', 'FEATURED', 'LIMITED'].map((badge) => <option key={badge} value={badge}>{badgeLabel(badge)}</option>)}
            </select>
          </Field>
          <Field label="Points earned"><input className={controlClass} type="number" min="0" value={form.pointsEarned} onChange={set('pointsEarned')} required /></Field>
        </div>
        <Field label="Image">
          <input className="text-sm" type="file" accept="image/jpeg,image/png,image/webp" onChange={(event) => setFile(event.target.files?.[0] || null)} />
        </Field>
        {message && <p className="text-sm">{message}</p>}
        <button type="submit" disabled={busy} className="rounded-md bg-accent px-4 py-2 font-semibold text-white">
          {busy ? 'Saving…' : editing ? 'Save changes' : 'Add product'}
        </button>
        {editing && (
          <button type="button" className="ml-3 text-sm text-mute" onClick={() => { setEditing(null); setForm(empty) }}>
            Cancel
          </button>
        )}
      </form>
      <div>
        {status === 'loading' && <p className="text-mute">Loading products…</p>}
        {status === 'error' && <p className="text-danger">{error}</p>}
        <div className="space-y-2">
          {products.map((product) => (
            <div key={product.id} className="flex items-center justify-between gap-3 rounded-lg border border-line bg-white px-3 py-2">
              <div>
                <p>{product.name}</p>
                <p className="text-xs text-mute">{badgeLabel(product.badge)} · {rupees(product.price)} · {product.stockQuantity} in stock</p>
              </div>
              <div className="flex gap-3 text-sm">
                <button type="button" className="text-accent" onClick={() => edit(product)}>Edit</button>
                {can(account, Permission.PRODUCT_DELETE) && (
                  <button type="button" className="text-danger" onClick={() => remove(product)}>Delete</button>
                )}
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  )
}
