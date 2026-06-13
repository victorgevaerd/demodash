import Link from 'next/link'

import { formatarMoeda } from '@/utils/formatters'

import type { ResumoFinanceiroItem } from '../_types'
import { BalancoBarras } from './balanco-barras'

type Props = {
  resumo: ResumoFinanceiroItem
  mes: string
}

export function BalancoMensalCard({ resumo, mes }: Readonly<Props>) {
  const { total_receitas: receitas, total_despesas: despesas } = resumo
  const resultado = receitas - despesas

  return (
    <Link
      href={`/financeiro/balanco?mes=${mes}`}
      className="block rounded-xl border border-white/10 bg-surface p-4 transition-colors hover:bg-background md:p-6"
    >
      <h2 className="text-base font-semibold text-text-primary">Balanço do mês</h2>

      <div className="mt-4 flex flex-wrap items-center gap-4">
        <div className="shrink-0">
          <div className="md:hidden">
            <BalancoBarras
              receitas={receitas}
              despesas={despesas}
              size={120}
            />
          </div>
          <div className="hidden md:block">
            <BalancoBarras
              receitas={receitas}
              despesas={despesas}
              size={140}
            />
          </div>
        </div>

        <div className="min-w-0 flex-1 space-y-3">
          <div className="flex items-center justify-between text-sm">
            <span className="truncate text-text-secondary">Receitas</span>
            <span className="font-medium tabular-nums text-success">{formatarMoeda(receitas)}</span>
          </div>
          <div className="flex items-center justify-between text-sm">
            <span className="truncate text-text-secondary">Despesas</span>
            <span className="font-medium tabular-nums text-error">{formatarMoeda(despesas)}</span>
          </div>
          <div className="flex items-center justify-between border-t border-white/10 pt-3 text-sm">
            <span className="truncate text-text-secondary">Saldo</span>
            <span
              className={`whitespace-nowrap font-medium tabular-nums ${resultado < 0 ? 'text-error' : 'text-success'}`}
            >
              {formatarMoeda(resultado)}
            </span>
          </div>
        </div>
      </div>
    </Link>
  )
}
