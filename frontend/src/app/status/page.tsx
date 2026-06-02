'use client'

import CheckCircleOutlineIcon from '@mui/icons-material/CheckCircleOutline'
import DnsIcon from '@mui/icons-material/Dns'
import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline'
import StorageIcon from '@mui/icons-material/Storage'

import { formatDateTime } from '@/utils/formatters'

import { StatusCard } from './_components/StatusCard'
import { StatusError } from './_components/StatusError'
import { StatusLoading } from './_components/StatusLoading'
import { StatusRow } from './_components/StatusRow'
import { useSystemStatus } from './_hooks/useSystemStatus'

export default function StatusPage() {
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

  const db = dependencies.database
  const ws = dependencies.webserver

  return (
    <div className="mx-auto max-w-4xl">
      <header className="mb-6">
        <h1 className="text-3xl font-bold text-text-primary">Status do Sistema</h1>
        <p className="mt-1 text-sm text-text-secondary">
          Última atualização: {formatDateTime(updated_at)}
        </p>
      </header>

      <div
        className={`mb-8 flex items-center rounded-lg p-4 ${
          isSystemOperational ? 'bg-green-500/10 text-green-300' : 'bg-error/10 text-error'
        }`}
      >
        {isSystemOperational ? (
          <CheckCircleOutlineIcon className="mr-3 h-6 w-6 text-green-400" />
        ) : (
          <ErrorOutlineIcon className="mr-3 h-6 w-6 text-error" />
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
          status={ws.status}
        >
          {ws.provider !== null && ws.provider !== undefined && (
            <StatusRow
              label="Provedor"
              value={ws.provider}
            />
          )}
          {ws.environment !== null && ws.environment !== undefined && (
            <StatusRow
              label="Ambiente"
              value={ws.environment}
            />
          )}
          {ws.version !== null && ws.version !== undefined && (
            <StatusRow
              label="Versão"
              value={ws.version}
            />
          )}
          {ws.timezone !== null && ws.timezone !== undefined && (
            <StatusRow
              label="Timezone"
              value={ws.timezone}
            />
          )}
        </StatusCard>

        <StatusCard
          title="Banco de Dados"
          icon={<StorageIcon fontSize="inherit" />}
          status={db.status}
        >
          {db.version !== null && db.version !== undefined && (
            <StatusRow
              label="Versão"
              value={db.version}
            />
          )}
          {db.opened_connections !== null &&
            db.opened_connections !== undefined &&
            db.max_connections !== null &&
            db.max_connections !== undefined && (
              <StatusRow
                label="Conexões (Abertas / Max)"
                value={`${db.opened_connections.toString()} / ${db.max_connections.toString()}`}
              />
            )}
          {db.latency !== null && db.latency !== undefined && (
            <StatusRow
              label="Latência"
              value={`${db.latency.toFixed(2)} ms`}
            />
          )}
        </StatusCard>
      </div>
    </div>
  )
}
