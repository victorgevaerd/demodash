'use client'

import { PieChart } from '@mui/x-charts/PieChart'

import type { TotalPorCategoria } from '../_types'

const CATEGORIA_LABELS: Record<string, string> = {
  MENSALIDADE: 'Mensalidade',
  DOACAO: 'Doação',
  EVENTO: 'Evento',
  MATERIAL: 'Material',
  TAXA: 'Taxa',
  OUTROS: 'Outros',
}

type GraficoCategoriaProps = {
  porCategoria: TotalPorCategoria[]
}

export function GraficoCategoria({ porCategoria }: Readonly<GraficoCategoriaProps>) {
  if (porCategoria.length === 0) {
    return (
      <div className="flex h-64 items-center justify-center text-sm text-text-secondary">
        Nenhuma transação no período
      </div>
    )
  }

  const data = porCategoria.map((item, index) => ({
    id: index,
    value: item.total,
    label: CATEGORIA_LABELS[item.categoria] ?? item.categoria,
  }))

  return (
    <div className="flex justify-center">
      <PieChart
        series={[
          {
            data,
            highlightScope: { fade: 'global', highlight: 'item' },
            faded: { innerRadius: 30, additionalRadius: -30 },
            valueFormatter: value => {
              return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(
                value.value
              )
            },
          },
        ]}
        width={400}
        height={250}
      />
    </div>
  )
}
