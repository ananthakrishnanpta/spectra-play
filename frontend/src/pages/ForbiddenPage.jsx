import { Link } from 'react-router-dom'

export function ForbiddenPage() {
  return (
    <div>
      <h1 className="text-3xl">You don’t have access to that page.</h1>
      <p className="mt-2 text-mute">Your role does not include the permission this page needs.</p>
      <Link to="/" className="mt-5 inline-block font-semibold text-accent">Back to shop</Link>
    </div>
  )
}
