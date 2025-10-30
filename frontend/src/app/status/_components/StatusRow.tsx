type StatusRowProps = {
  label: string
  value: string | number
}

export function StatusRow(props: Readonly<StatusRowProps>) {
  const { label, value } = props
  return (
    <div className="flex items-center justify-between text-sm">
      <dt className="text-gray-500">{label}</dt>
      <dd className="font-medium text-gray-800">{value}</dd>
    </div>
  )
}
