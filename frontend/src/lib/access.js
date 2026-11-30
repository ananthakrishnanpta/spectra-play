export const Permission = {
  PRODUCT_WRITE: 'product:write',
  PRODUCT_DELETE: 'product:delete',
  ORDER_MANAGE: 'order:manage',
  USER_READ: 'user:read',
  USER_MANAGE: 'user:manage',
}

export function can(account, permission) {
  return Boolean(account?.permissions?.includes(permission))
}

export function badgeLabel(badge) {
  if (!badge) return 'Standard'
  return badge.charAt(0) + badge.slice(1).toLowerCase()
}
