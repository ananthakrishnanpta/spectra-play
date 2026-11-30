import { Navigate } from 'react-router-dom'
import { useAuth } from '../features/auth/AuthContext'

export function RewardsPage() {
  const { account, ready } = useAuth()

  if (!ready) return <p className="text-mute">Checking your account…</p>
  if (!account) return <Navigate to="/login" state={{ from: '/rewards' }} replace />

  return (
    <div>
      <p className="text-sm text-mute">{account.tier} · level {account.tierLevel}</p>
      <h1 className="mt-2 text-4xl">{account.username}</h1>
      <p className="mt-2 text-mute">{account.loyaltyPoints} loyalty points · {account.rewardPoints} reward points · {account.roles.join(', ')}</p>
      <div className="mt-4 h-2 max-w-md overflow-hidden rounded-full bg-line">
        <div className="h-full bg-accent" style={{ width: `${(account.pointsIntoTier / account.pointsPerTier) * 100}%` }} />
      </div>
      <div className="mt-8 grid gap-3 md:grid-cols-2">
        {account.rewards.map((reward) => (
          <article key={reward.code} className="rounded-lg border border-line bg-white p-4">
            <div className="flex items-baseline justify-between gap-3">
              <h2 className="text-xl">{reward.title}</h2>
              <span className="text-xs uppercase tracking-wide text-mute">{reward.completed ? 'Complete' : `${reward.progress}/${reward.goal}`}</span>
            </div>
            <p className="mt-2 text-sm text-mute">{reward.detail}</p>
            <p className="mt-3 text-sm">{reward.loyaltyPoints} loyalty points{reward.rewardPoints ? ` · ${reward.rewardPoints} reward points` : ''}</p>
          </article>
        ))}
      </div>
    </div>
  )
}
