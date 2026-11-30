import { useCallback, useEffect, useState } from 'react'
import { readError } from '../../../services/axios'
import { fetchProduct, fetchProducts } from '../../../services/productService'

export function useProducts() {
  const [products, setProducts] = useState([])
  const [status, setStatus] = useState('loading')
  const [error, setError] = useState('')

  const reload = useCallback(() => {
    setStatus('loading')
    setError('')
    fetchProducts()
      .then((data) => {
        setProducts(data)
        setStatus('ready')
      })
      .catch((err) => {
        setError(readError(err))
        setStatus('error')
      })
  }, [])

  useEffect(() => {
    reload()
  }, [reload])

  return { products, status, error, reload }
}

export function useProduct(id) {
  const [product, setProduct] = useState(null)
  const [status, setStatus] = useState('loading')
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true
    setStatus('loading')
    fetchProduct(id)
      .then((data) => {
        if (active) {
          setProduct(data)
          setStatus('ready')
        }
      })
      .catch((err) => {
        if (active) {
          setError(readError(err))
          setStatus('error')
        }
      })
    return () => {
      active = false
    }
  }, [id])

  return { product, status, error }
}
