'use client'

import { LineChart } from '@mui/x-charts/LineChart'

import { formatarMoeda } from '@/utils/formatters'

import type { Granularidade, PontoSerieItem } from '../_types'
import { COR_RECEITAS, formatarPontoSerie } from '../_utils'
import { ChartThemeProvider } from './chart-theme'

type Props = {
  pontos: PontoSerieItem[]
  granularidade: Granularidade
}

/** Gráfico de linha com o valor (não acumulado) de cada período da série. */
export function SerieLinhaChart({ pontos, granularidade }: Readonly<Props>) {
  if (pontos.length === 0) {
    return (
      <p className="py-12 text-center text-sm text-text-secondary">
        Nenhum valor registrado no período.
      </p>
    )
  }

  const rotulos = pontos.map(p => formatarPontoSerie(p.periodo, granularidade))
  const valores = pontos.map(p => p.total)
  const valueFormatter = (valor: number | null) => (valor === null ? '' : formatarMoeda(valor))

  return (
    <ChartThemeProvider>
      <LineChart
        xAxis={[{ data: rotulos, scaleType: 'point', id: 'periodo' }]}
        series={[
          {
            label: 'Despesas',
            data: valores,
            color: COR_RECEITAS,
            area: true,
            valueFormatter,
          },
        ]}
        height={300}
      />
    </ChartThemeProvider>
  )
}
