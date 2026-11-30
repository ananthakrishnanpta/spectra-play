export function estimate(items, rewardPoints, redeemPoints) {
  const subtotal = items.reduce((sum, item) => sum + Number(item.price) * item.quantity, 0)
  let pointsRedeemed = 0
  if (redeemPoints && rewardPoints > 0 && subtotal > 0) {
    pointsRedeemed = Math.min(rewardPoints, Math.floor(subtotal / 10))
  }
  let total = subtotal - pointsRedeemed
  if (total < 1) {
    pointsRedeemed = Math.max(0, pointsRedeemed - Math.ceil(1 - total))
    total = subtotal - pointsRedeemed
  }
  const quantity = items.reduce((sum, item) => sum + item.quantity, 0)
  let loyaltyPoints = items.reduce((sum, item) => sum + Number(item.pointsEarned) * item.quantity, 0)
  if (quantity >= 3) loyaltyPoints += 40
  return {
    subtotal,
    pointsRedeemed,
    total,
    loyaltyPoints,
    multiItem: quantity >= 3,
    rewardPointsBack: Math.floor(total / 100) + (quantity >= 3 ? 5 : 0),
  }
}
