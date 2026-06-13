import Link from 'next/link'

import type { HistoricoFrequenciaMembro } from '../frequencia/_types'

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

type Props = {
  isSuperuser: boolean
  frequencia: HistoricoFrequenciaMembro | null
  erro?: string
}

export function MinhaFrequenciaCard({ isSuperuser, frequencia, erro }: Readonly<Props>) {
  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4">
      <div className="mb-3 flex items-center justify-between">
        <h2 className="text-sm font-semibold text-text-primary">Minha Frequência</h2>
        <Link
          href="/frequencia"
          className="text-xs text-brand-primary hover:underline"
        >
          Ver detalhes
        </Link>
      </div>

      {isSuperuser ? (
        <p className="text-sm text-text-secondary">
          Superusuários não possuem registro de frequência.
        </p>
      ) : erro ? (
        <div
          role="alert"
          className="rounded-lg bg-error/10 p-3 text-sm text-error"
        >
          {erro}
        </div>
      ) : frequencia ? (
        <div className="grid grid-cols-3 gap-4 text-center">
          <div>
            <p className="text-2xl font-bold text-text-primary">{frequencia.total_presencas}</p>
            <p className="mt-0.5 text-xs text-text-secondary">Presenças</p>
          </div>
          <div>
            <p className="text-2xl font-bold text-text-primary">{frequencia.total_registros}</p>
            <p className="mt-0.5 text-xs text-text-secondary">Registros</p>
          </div>
          <div className="flex flex-col items-center">
            <PercentualBadge valor={frequencia.percentual} />
            <p className="mt-0.5 text-xs text-text-secondary">Frequência</p>
          </div>
        </div>
      ) : (
        <p className="text-sm text-text-secondary">Nenhum registro de frequência encontrado.</p>
      )}
    </div>
  )
}
