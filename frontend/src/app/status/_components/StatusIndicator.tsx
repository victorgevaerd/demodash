import { cn } from '@/lib/utils'

type StatusIndicatorProps = {
  status: string
}

export function StatusIndicator(props: Readonly<StatusIndicatorProps>) {
  const { status } = props
  const isUp = status === 'healthy' || status === 'configured'
  const isDisabled = status === 'disabled'

  const colorClass = isUp
    ? 'bg-green-500/10 text-green-300'
    : isDisabled
      ? 'bg-surface text-text-secondary'
      : 'bg-error/10 text-error'

  const dotClass = isUp ? 'bg-green-500' : isDisabled ? 'bg-text-secondary' : 'bg-error'

  const label = isUp ? 'UP' : isDisabled ? 'DESATIVADO' : 'DOWN'

  return (
    <div className={cn('flex items-center space-x-2 rounded-full px-3 py-1', colorClass)}>
      <span className={cn('h-2 w-2 rounded-full', dotClass)} />
      <span className="text-sm font-medium">{label}</span>
    </div>
  )
}
