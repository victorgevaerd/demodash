type StatusRowProps = {
  label: string
  value: string | number
}

export function StatusRow(props: Readonly<StatusRowProps>) {
  const { label, value } = props
  return (
    <div className="flex items-center justify-between border-b border-surface py-3 text-sm last:border-b-0">
      <dt className="text-text-secondary">{label}</dt>
      <dd className="font-medium text-text-primary">{value}</dd>
    </div>
  )
}
