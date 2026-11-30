export const controlClass = 'w-full rounded-md border border-line bg-white px-3 py-2.5 text-ink outline-none focus:border-accent'

export function Field({ label, children }) {
  return (
    <label className="block text-sm">
      <span className="mb-1 block text-mute">{label}</span>
      {children}
    </label>
  )
}
