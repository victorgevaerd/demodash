import { cn } from '@/lib/utils'

type StatusIndicatorProps = {
  status: string
}

export function StatusIndicator(props: Readonly<StatusIndicatorProps>) {
  const { status } = props
  const isUp = status === 'healthy'

  return (
    <div
      className={cn(
        'flex items-center space-x-2 rounded-full px-3 py-1',
        isUp ? 'bg-green-500/10 text-green-300' : 'bg-error/10 text-error'
      )}
    >
      <span className={cn('h-2 w-2 rounded-full', isUp ? 'bg-green-500' : 'bg-error')} />
      <span className="text-sm font-medium">{isUp ? 'UP' : 'DOWN'}</span>
    </div>
  )
}
