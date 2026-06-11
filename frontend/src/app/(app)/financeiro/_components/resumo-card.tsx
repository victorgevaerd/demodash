import type { ResumoFinanceiroItem } from '../_types'
import { formatarValor } from '../_utils'

type Props = {
  resumo: ResumoFinanceiroItem
}

export function ResumoCard({ resumo }: Readonly<Props>) {
  return (
    <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <p className="text-sm text-text-secondary">Saldo acumulado</p>
        <p
          className={`mt-1 text-2xl font-bold tabular-nums ${resumo.saldo_acumulado < 0 ? 'text-error' : 'text-text-primary'}`}
        >
          {formatarValor(resumo.saldo_acumulado)}
        </p>
      </div>
      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <p className="text-sm text-text-secondary">Receitas no mês</p>
        <p className="text-success mt-1 text-2xl font-bold tabular-nums">
          {formatarValor(resumo.total_receitas)}
        </p>
      </div>
      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <p className="text-sm text-text-secondary">Despesas no mês</p>
        <p className="mt-1 text-2xl font-bold tabular-nums text-error">
          {formatarValor(resumo.total_despesas)}
        </p>
      </div>
    </div>
  )
}
