function loadScript() {
  if (window.Razorpay) return Promise.resolve()
  return new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.src = 'https://checkout.razorpay.com/v1/checkout.js'
    script.onload = () => resolve()
    script.onerror = () => reject(new Error('Razorpay checkout did not load'))
    document.body.appendChild(script)
  })
}

export async function openRazorpay({ session, account, onPaid, onDismiss }) {
  await loadScript()
  let settled = false
  const checkout = new window.Razorpay({
    key: session.keyId,
    amount: session.amount,
    currency: session.currency,
    name: 'Northline',
    description: `Order NL-${1000 + session.dbOrderId}`,
    order_id: session.razorpayOrderId,
    prefill: { name: account.username, email: account.email },
    theme: { color: '#1f4d3a' },
    handler: async (response) => {
      settled = true
      try {
        await onPaid(response)
      } catch (err) {
        console.error(err)
      }
    },
    modal: {
      ondismiss() {
        if (!settled) onDismiss()
      },
    },
  })
  checkout.on('payment.failed', () => {
    settled = true
    onDismiss()
  })
  checkout.open()
}
