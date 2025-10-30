type StatusIndicatorProps = {
  status: string
}

export function StatusIndicator(props: Readonly<StatusIndicatorProps>) {
  const { status } = props
  const isUp = status === 'healthy'
  return (
    <div
      className={`flex items-center space-x-2 rounded-full px-3 py-1 ${
        isUp ? 'bg-green-100 text-green-700' : 'bg-red-100 text-red-700'
      }`}
    >
      <span className={`h-2 w-2 rounded-full ${isUp ? 'bg-green-500' : 'bg-red-500'}`} />
      <span className="text-sm font-medium">{isUp ? 'UP' : 'DOWN'}</span>
    </div>
  )
}
