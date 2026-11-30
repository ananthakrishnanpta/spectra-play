import { api } from './axios'

export function fetchProducts() {
  return api.get('/products').then((response) => response.data)
}

export function fetchProduct(id) {
  return api.get(`/products/${id}`).then((response) => response.data)
}

export function createProduct(body) {
  return api.post('/products', body).then((response) => response.data)
}

export function updateProduct(id, body) {
  return api.put(`/products/${id}`, body).then((response) => response.data)
}

export function deleteProduct(id) {
  return api.delete(`/products/${id}`)
}

export function uploadProductImage(id, file) {
  const data = new FormData()
  data.append('image', file)
  return api.post(`/products/${id}/image`, data).then((response) => response.data)
}

export function updateProductProfile(id, body) {
  return api.patch(`/products/${id}/profile`, body).then((response) => response.data)
}
