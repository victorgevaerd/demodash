'use client'

import { BarChart } from '@mui/x-charts/BarChart'

import { formatarMoeda } from '@/utils/formatters'

type Props = {
  receitas: number
  despesas: number
  size?: number
}

export function BalancoBarras({ receitas, despesas, size = 140 }: Readonly<Props>) {
  return (
    <BarChart
      height={size}
      width={size * 0.8}
      hideLegend
      slotProps={{ bar: { rx: 7, ry: 7 } }}
      xAxis={[
        {
          id: 'categorias',
          data: ['Receitas', 'Despesas'],
          scaleType: 'band',
          position: 'none',
          categoryGapRatio: 0.5,
          colorMap: {
            type: 'ordinal',
            values: ['Receitas', 'Despesas'],
            colors: ['#4CAF50', '#BF3F3F'],
          },
        },
      ]}
      yAxis={[{ min: 0, position: 'none' }]}
      series={[{ data: [receitas, despesas], valueFormatter: value => formatarMoeda(value ?? 0) }]}
    />
  )
}
