import Link from 'next/link'

import { formatarMoeda } from '@/utils/formatters'

import type { TotalPorCategoriaItem } from '../_types'
import { agruparDespesasParaGrafico } from '../_utils'
import { DespesasDonut } from './despesas-donut'

type Props = {
  totais: TotalPorCategoriaItem[]
  mes: string
}

export function DespesasPorCategoriaCard({ totais, mes }: Readonly<Props>) {
  const segmentos = agruparDespesasParaGrafico(totais)

  return (
    <Link
      href={`/financeiro/graficos?tab=rosca&roscaDataset=despesas&roscaMes=${mes}`}
      className="block rounded-xl border border-white/10 bg-surface p-4 transition-colors hover:bg-background md:p-6"
    >
      <h2 className="text-base font-semibold text-text-primary">Despesas por categoria</h2>

      {segmentos.length === 0 ? (
        <p className="mt-4 text-sm text-text-secondary">Nenhuma despesa registrada no mês.</p>
      ) : (
        <div className="mt-4 flex flex-wrap items-center gap-4">
          <div className="shrink-0">
            <div className="md:hidden">
              <DespesasDonut
                segmentos={segmentos}
                size={90}
              />
            </div>
            <div className="hidden md:block">
              <DespesasDonut
                segmentos={segmentos}
                size={140}
              />
            </div>
          </div>
          <ul className="min-w-0 flex-1 space-y-2">
            {segmentos.map(item => (
              <li
                key={item.id}
                className="flex min-w-0 items-center justify-between gap-2 text-sm"
              >
                <span className="flex min-w-0 items-center gap-2 text-text-primary">
                  <span
                    className="inline-block h-2.5 w-2.5 shrink-0 rounded-full"
                    style={{ backgroundColor: item.cor }}
                  />
                  <span className="truncate">{item.label}</span>
                </span>
                <span className="shrink-0 font-medium tabular-nums text-text-primary">
                  {formatarMoeda(item.total)}
                </span>
              </li>
            ))}
          </ul>
        </div>
      )}
    </Link>
  )
}
