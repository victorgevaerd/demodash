import Link from 'next/link'

import type { TotalPorCategoriaItem } from '../_types'
import { CATEGORIA_LABELS, formatarValor, intervaloDoMes } from '../_utils'

type Props = {
  totais: TotalPorCategoriaItem[]
  mes: string
}

export function DespesasPorCategoriaCard({ totais, mes }: Readonly<Props>) {
  const { inicio, fim } = intervaloDoMes(mes)
  const total = totais.reduce((acc, item) => acc + item.total, 0)
  const ordenados = [...totais].filter(item => item.total > 0).sort((a, b) => b.total - a.total)

  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
      <h2 className="text-base font-semibold text-text-primary">Despesas por categoria</h2>

      {ordenados.length === 0 ? (
        <p className="mt-4 text-sm text-text-secondary">Nenhuma despesa registrada no mês.</p>
      ) : (
        <ul className="mt-4 space-y-3">
          {ordenados.map(item => {
            const percentual = total > 0 ? (item.total / total) * 100 : 0
            return (
              <li key={item.categoria}>
                <Link
                  href={`/financeiro/transacoes?tipo=SAIDA&categoria=${item.categoria}&dataInicio=${inicio}&dataFim=${fim}`}
                  className="block rounded-lg transition-colors hover:bg-background"
                >
                  <div className="flex items-center justify-between text-sm">
                    <span className="text-text-primary">{CATEGORIA_LABELS[item.categoria]}</span>
                    <span className="font-medium tabular-nums text-text-primary">
                      {formatarValor(item.total)}
                    </span>
                  </div>
                  <div className="mt-1 h-1.5 w-full overflow-hidden rounded-full bg-background">
                    <div
                      className="h-full rounded-full bg-error"
                      style={{ width: `${String(percentual)}%` }}
                    />
                  </div>
                </Link>
              </li>
            )
          })}
        </ul>
      )}
    </div>
  )
}
