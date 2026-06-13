'use client'

import { PieChart } from '@mui/x-charts/PieChart'

import { formatarMoeda } from '@/utils/formatters'

import type { TipoTransacao, TotalPorCategoriaItem } from '../_types'
import { corPorCategoriaId } from '../_utils'

type Props = {
  totais: TotalPorCategoriaItem[]
  tipo: TipoTransacao
}

/**
 * Gráfico de rosca com o total de cada categoria. Diferente do card do
 * dashboard, aqui **todas** as categorias com total > 0 são exibidas
 * individualmente (sem agrupar as menores em "Outras categorias"), cada
 * uma com cor própria e estável (`corPorCategoriaId`).
 */
export function CategoriaDonutChart({ totais, tipo }: Readonly<Props>) {
  const dados = totais
    .filter(item => item.total > 0)
    .sort((a, b) => b.total - a.total)
    .map(item => ({
      id: item.categoria_id,
      label: item.categoria_nome,
      value: item.total,
      color: corPorCategoriaId(item.categoria_id),
    }))

  if (dados.length === 0) {
    return (
      <p className="py-12 text-center text-sm text-text-secondary">
        Nenhum valor registrado no período.
      </p>
    )
  }

  return (
    <div className="flex flex-col items-center gap-6 md:flex-row md:items-center md:justify-center">
      <PieChart
        series={[
          {
            data: dados,
            innerRadius: 70,
            outerRadius: 110,
            paddingAngle: 2,
            cornerRadius: 4,
            valueFormatter: item => formatarMoeda(item.value),
          },
        ]}
        height={260}
        width={260}
        hideLegend
        sx={{ '& .MuiPieChart-arc': { stroke: 'none' } }}
      />
      <ul className="flex w-full max-w-md flex-col gap-2">
        {dados.map(item => (
          <li
            key={item.id}
            className="flex items-center justify-between gap-2 text-sm"
          >
            <span className="flex min-w-0 items-center gap-2">
              <span
                className="inline-block h-2.5 w-2.5 shrink-0 rounded-full"
                style={{ backgroundColor: item.color }}
              />
              <span className="truncate text-text-primary">{item.label}</span>
            </span>
            <span
              className={`shrink-0 font-medium tabular-nums ${
                tipo === 'ENTRADA' ? 'text-success' : 'text-error'
              }`}
            >
              {formatarMoeda(item.value)}
            </span>
          </li>
        ))}
      </ul>
    </div>
  )
}
