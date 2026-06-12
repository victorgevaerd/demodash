'use client'

import { PieChart } from '@mui/x-charts/PieChart'

import type { TotalPorCategoriaItem } from '../_types'
import { CATEGORIA_CORES, CATEGORIA_LABELS, formatarValor } from '../_utils'

type Props = {
  totais: TotalPorCategoriaItem[]
}

/**
 * Gráfico de rosca com o total de cada categoria. Diferente do card do
 * dashboard, aqui **todas** as categorias com total > 0 são exibidas
 * individualmente (sem agrupar as menores em "Outras categorias"), cada
 * uma com cor própria e estável (`CATEGORIA_CORES`).
 */
export function CategoriaDonutChart({ totais }: Readonly<Props>) {
  const dados = totais
    .filter(item => item.total > 0)
    .sort((a, b) => b.total - a.total)
    .map(item => ({
      id: item.categoria,
      label: CATEGORIA_LABELS[item.categoria],
      value: item.total,
      color: CATEGORIA_CORES[item.categoria],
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
            valueFormatter: item => formatarValor(item.value),
          },
        ]}
        height={260}
        width={260}
        hideLegend
        sx={{ '& .MuiPieChart-arc': { stroke: 'none' } }}
      />
      <ul className="flex w-full max-w-md flex-wrap gap-x-4 gap-y-2 md:w-auto">
        {dados.map(item => (
          <li
            key={item.id}
            className="flex items-center gap-2 text-sm"
          >
            <span
              className="inline-block h-2.5 w-2.5 shrink-0 rounded-full"
              style={{ backgroundColor: item.color }}
            />
            <span className="text-text-primary">{item.label}</span>
            <span className="font-medium tabular-nums text-text-secondary">
              {formatarValor(item.value)}
            </span>
          </li>
        ))}
      </ul>
    </div>
  )
}
