import { StatusIndicator } from './StatusIndicator'

type StatusCardProps = {
  title: string
  icon: React.ReactNode
  status: string
  children: React.ReactNode
}

export function StatusCard(props: Readonly<StatusCardProps>) {
  const { title, icon, status, children } = props
  const isUp = status === 'healthy'
  return (
    <div className="overflow-hidden rounded-lg bg-white shadow-md">
      <header className="flex items-center justify-between border-b border-gray-200 p-4">
        <div className="flex items-center space-x-3">
          <span
            className={`flex h-6 w-6 items-center justify-center ${
              isUp ? 'text-blue-600' : 'text-red-600'
            }`}
          >
            {icon}
          </span>
          <h2 className="text-lg font-semibold text-gray-800">{title}</h2>
        </div>
        <StatusIndicator status={status} />
      </header>
      <div className="space-y-3 p-4">{children}</div>
    </div>
  )
}
