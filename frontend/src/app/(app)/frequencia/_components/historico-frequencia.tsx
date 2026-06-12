import CancelOutlined from '@mui/icons-material/CancelOutlined'
import CheckCircleOutlined from '@mui/icons-material/CheckCircleOutlined'

import { formatDateTime } from '@/utils/formatters'

import type { HistoricoFrequenciaMembro } from '../_types'

type Props = {
  dados: HistoricoFrequenciaMembro
}

function PercentualBadge({ valor }: Readonly<{ valor: number }>) {
  const pct = Math.round(valor * 100)
  const cor =
    pct >= 75
      ? 'bg-success-400/20 text-success-400'
      : pct >= 50
        ? 'bg-warning/20 text-warning'
        : 'bg-error/20 text-error'
  return <span className={`rounded-full px-3 py-1 text-sm font-semibold ${cor}`}>{pct}%</span>
}

export function HistoricoFrequenciaCard({ dados }: Readonly<Props>) {
  return (
    <div className="space-y-6">
      {/* Resumo */}
      <div className="grid grid-cols-3 gap-4 rounded-xl border border-white/10 bg-surface p-4 text-center">
        <div>
          <p className="text-2xl font-bold text-text-primary">{dados.total_presencas}</p>
          <p className="mt-0.5 text-xs text-text-secondary">Presenças</p>
        </div>
        <div>
          <p className="text-2xl font-bold text-text-primary">{dados.total_registros}</p>
          <p className="mt-0.5 text-xs text-text-secondary">Registros</p>
        </div>
        <div className="flex flex-col items-center">
          <PercentualBadge valor={dados.percentual} />
          <p className="mt-0.5 text-xs text-text-secondary">Frequência</p>
        </div>
      </div>

      {/* Histórico */}
      {dados.historico.length === 0 ? (
        <p className="py-8 text-center text-sm text-text-secondary">
          Nenhum evento registrado ainda.
        </p>
      ) : (
        <div className="rounded-xl border border-white/10 bg-surface">
          <div className="divide-y divide-white/5">
            {dados.historico.map(item => (
              <div
                key={item.evento_id}
                className="flex items-center gap-3 px-4 py-3"
              >
                {item.presente ? (
                  <CheckCircleOutlined
                    fontSize="small"
                    className="text-success-400 shrink-0"
                  />
                ) : (
                  <CancelOutlined
                    fontSize="small"
                    className="shrink-0 text-error"
                  />
                )}
                <div className="min-w-0 flex-1">
                  <p className="truncate text-sm text-text-primary">{item.evento_titulo}</p>
                  <p className="text-xs text-text-secondary">
                    {formatDateTime(item.evento_data_inicio)}
                  </p>
                </div>
                <span
                  className={`shrink-0 text-xs font-medium ${
                    item.presente ? 'text-success-400' : 'text-error'
                  }`}
                >
                  {item.presente ? 'Presente' : 'Ausente'}
                </span>
              </div>
            ))}
          </div>
        </div>
      )}
    </div>
  )
}
