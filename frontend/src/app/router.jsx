import { createBrowserRouter } from 'react-router-dom'
import { Shell } from '../components/Shell'
import { ShopPage } from '../pages/ShopPage'
import { ProductsAdminPage } from '../pages/ProductsAdminPage'
import { CheckoutPage } from '../pages/CheckoutPage'
import { UsersAdminPage } from '../pages/UsersAdminPage'
import { ForbiddenPage } from '../pages/ForbiddenPage'
import { CartPage } from '../pages/CartPage'
import { LoginPage } from '../pages/LoginPage'
import { OrderPage } from '../pages/OrderPage'
import { OrdersPage } from '../pages/OrdersPage'
import { NotFoundPage } from '../pages/NotFoundPage'
import { ProductPage } from '../pages/ProductPage'
import { RewardsPage } from '../pages/RewardsPage'
import { RegisterPage } from '../pages/RegisterPage'

export const router = createBrowserRouter([
  {
    element: <Shell />,
    children: [
      { index: true, element: <ShopPage /> },
      { path: '/product/:id', element: <ProductPage /> },
      { path: '/cart', element: <CartPage /> },
      { path: '/checkout', element: <CheckoutPage /> },
      { path: '/orders', element: <OrdersPage /> },
      { path: '/orders/:id', element: <OrderPage /> },
      { path: '/rewards', element: <RewardsPage /> },
      { path: '/login', element: <LoginPage /> },
      { path: '/register', element: <RegisterPage /> },
      { path: '/admin/products', element: <ProductsAdminPage /> },
      { path: '/admin/users', element: <UsersAdminPage /> },
      { path: '/forbidden', element: <ForbiddenPage /> },
      { path: '*', element: <NotFoundPage /> },
    ],
  },
])
