import Link from 'next/link'

import type { ResumoFinanceiroItem } from '../_types'
import { formatarValor } from '../_utils'

type Props = {
  resumo: ResumoFinanceiroItem
  mes: string
}

export function BalancoMensalCard({ resumo, mes }: Readonly<Props>) {
  const { total_receitas: receitas, total_despesas: despesas } = resumo
  const maior = Math.max(receitas, despesas, 1)
  const resultado = receitas - despesas

  return (
    <Link
      href={`/financeiro/balanco?mes=${mes}`}
      className="block rounded-xl border border-white/10 bg-surface p-4 transition-colors hover:bg-background md:p-6"
    >
      <h2 className="text-base font-semibold text-text-primary">Balanço do mês</h2>

      <div className="mt-4 space-y-3">
        <div>
          <div className="flex items-center justify-between text-sm">
            <span className="text-text-secondary">Receitas</span>
            <span className="text-success font-medium tabular-nums">{formatarValor(receitas)}</span>
          </div>
          <div className="mt-1 h-1.5 w-full overflow-hidden rounded-full bg-background">
            <div
              className="bg-success h-full rounded-full"
              style={{ width: `${String((receitas / maior) * 100)}%` }}
            />
          </div>
        </div>
        <div>
          <div className="flex items-center justify-between text-sm">
            <span className="text-text-secondary">Despesas</span>
            <span className="font-medium tabular-nums text-error">{formatarValor(despesas)}</span>
          </div>
          <div className="mt-1 h-1.5 w-full overflow-hidden rounded-full bg-background">
            <div
              className="h-full rounded-full bg-error"
              style={{ width: `${String((despesas / maior) * 100)}%` }}
            />
          </div>
        </div>
      </div>

      <p className="mt-4 text-sm text-text-secondary">
        Resultado do mês:{' '}
        <span className={`font-medium ${resultado < 0 ? 'text-error' : 'text-success'}`}>
          {formatarValor(resultado)}
        </span>
      </p>
    </Link>
  )
}
