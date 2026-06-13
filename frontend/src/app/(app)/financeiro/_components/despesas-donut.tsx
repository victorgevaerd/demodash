'use client'

import { PieChart } from '@mui/x-charts/PieChart'

import { formatarMoeda } from '@/utils/formatters'

import type { SegmentoDespesa } from '../_utils'

type Props = {
  segmentos: SegmentoDespesa[]
  size?: number
}

export function DespesasDonut({ segmentos, size = 140 }: Readonly<Props>) {
  const outerRadius = size / 2
  const innerRadius = outerRadius * 0.7

  return (
    <PieChart
      height={size}
      width={size}
      hideLegend
      series={[
        {
          data: segmentos.map(s => ({ id: s.id, value: s.total, label: s.label, color: s.cor })),
          innerRadius,
          outerRadius,
          paddingAngle: 2,
          valueFormatter: item => formatarMoeda(item.value),
        },
      ]}
      sx={{ '& .MuiPieChart-arc': { stroke: 'none' } }}
    />
  )
}
