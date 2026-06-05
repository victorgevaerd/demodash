import { StatusIndicator } from './StatusIndicator'

type StatusCardProps = {
  title: string
  icon: React.ReactNode
  status: string
  children: React.ReactNode
}

export function StatusCard(props: Readonly<StatusCardProps>) {
  const { title, icon, status, children } = props
  const isUp = status === 'healthy' || status === 'configured'

  return (
    <div className="overflow-hidden rounded-lg bg-surface shadow-lg">
      <header className="flex items-center justify-between border-b border-surface p-4">
        <div className="flex items-center space-x-3">
          <span
            className={`flex h-6 w-6 items-center justify-center ${
              isUp ? 'text-brand-secondary' : 'text-error'
            }`}
          >
            {icon}
          </span>
          <h2 className="text-lg font-semibold text-text-primary">{title}</h2>
        </div>
        <StatusIndicator status={status} />
      </header>
      <div className="p-4">{children}</div>
    </div>
  )
}
