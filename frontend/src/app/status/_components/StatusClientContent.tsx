'use client'

import CheckCircleOutlineIcon from '@mui/icons-material/CheckCircleOutline'
import DnsIcon from '@mui/icons-material/Dns'
import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline'
import StorageIcon from '@mui/icons-material/Storage'

import { formatDateTime } from '@/utils/formatters'

import { useSystemStatus } from '../_hooks/useSystemStatus'
import { StatusCard } from './StatusCard'
import { StatusError } from './StatusError'
import { StatusLoading } from './StatusLoading'
import { StatusRow } from './StatusRow'

export function StatusClientContent() {
  const { data: statusData, error, isLoading } = useSystemStatus()

  if (error) {
    return <StatusError message={error.message} />
  }

  if (isLoading || !statusData) {
    return <StatusLoading />
  }

  const { dependencies, updated_at } = statusData
  const isSystemOperational =
    dependencies.database.status === 'healthy' && dependencies.webserver.status === 'healthy'

  return (
    <div className="min-h-screen bg-gray-50 p-4 md:p-8">
      <main className="mx-auto max-w-4xl">
        <header className="mb-6">
          <h1 className="text-3xl font-bold text-gray-900">Status do Sistema</h1>
          <p className="mt-1 text-sm text-gray-500">
            Última atualização: {formatDateTime(updated_at)}
          </p>
        </header>

        <div
          className={`mb-8 flex items-center rounded-lg p-4 ${
            isSystemOperational ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'
          }`}
        >
          {isSystemOperational ? (
            <CheckCircleOutlineIcon className="mr-3 h-6 w-6 text-green-700" />
          ) : (
            <ErrorOutlineIcon className="mr-3 h-6 w-6 text-red-700" />
          )}
          <span className="text-lg font-semibold">
            {isSystemOperational
              ? 'Todos os sistemas operacionais.'
              : 'Um ou mais sistemas estão fora.'}
          </span>
        </div>

        <div className="grid grid-cols-1 gap-6 md:grid-cols-2">
          <StatusCard
            title="API Backend (Webserver)"
            icon={<DnsIcon fontSize="inherit" />}
            status={dependencies.webserver.status}
          >
            <StatusRow
              label="Provedor"
              value={dependencies.webserver.provider ?? 'N/A'}
            />
            <StatusRow
              label="Ambiente"
              value={dependencies.webserver.environment}
            />
            <StatusRow
              label="Versão"
              value={dependencies.webserver.version}
            />
            <StatusRow
              label="Timezone"
              value={dependencies.webserver.timezone}
            />
          </StatusCard>

          <StatusCard
            title="Banco de Dados"
            icon={<StorageIcon fontSize="inherit" />}
            status={dependencies.database.status}
          >
            <StatusRow
              label="Versão"
              value={dependencies.database.version}
            />
            <StatusRow
              label="Conexões (Abertas / Max)"
              value={`${dependencies.database.opened_connections.toString()} / ${dependencies.database.max_connections.toString()}`}
            />
            <StatusRow
              label="Latência"
              value={`${dependencies.database.latency.toFixed(2)} ms`}
            />
          </StatusCard>
        </div>
      </main>
    </div>
  )
}
