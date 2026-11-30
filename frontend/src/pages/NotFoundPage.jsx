import { Link } from 'react-router-dom'

export function NotFoundPage() {
  return (
    <div>
      <h1 className="text-3xl">Page not found.</h1>
      <Link to="/" className="mt-4 inline-block font-semibold text-accent">Back to shop</Link>
    </div>
  )
}
