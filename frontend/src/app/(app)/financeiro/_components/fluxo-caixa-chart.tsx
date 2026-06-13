'use client'

import { BarPlot } from '@mui/x-charts/BarChart'
import { ChartsAxisHighlight } from '@mui/x-charts/ChartsAxisHighlight'
import { ChartsContainer } from '@mui/x-charts/ChartsContainer'
import { ChartsGrid } from '@mui/x-charts/ChartsGrid'
import { ChartsTooltip } from '@mui/x-charts/ChartsTooltip'
import { ChartsXAxis } from '@mui/x-charts/ChartsXAxis'
import { ChartsYAxis } from '@mui/x-charts/ChartsYAxis'
import { LinePlot } from '@mui/x-charts/LineChart'

import { formatarMoeda } from '@/utils/formatters'

import type { TotalMensalItem } from '../_types'
import { COR_DESPESAS, COR_RECEITAS, COR_SALDO, formatarMesCurto } from '../_utils'
import { ChartThemeProvider } from './chart-theme'

type Props = {
  totais: TotalMensalItem[]
}

const LEGENDA = [
  { label: 'Receitas', cor: COR_RECEITAS },
  { label: 'Despesas', cor: COR_DESPESAS },
  { label: 'Saldo líquido', cor: COR_SALDO },
]

/**
 * Combo de fluxo de caixa: barras empilhadas de receitas e despesas por mês,
 * com uma linha sobreposta do saldo líquido (receitas - despesas), que pode
 * cruzar o eixo zero.
 */
export function FluxoCaixaChart({ totais }: Readonly<Props>) {
  if (totais.length === 0) {
    return (
      <p className="py-12 text-center text-sm text-text-secondary">
        Nenhum valor registrado no período.
      </p>
    )
  }

  const meses = totais.map(t => formatarMesCurto(t.mes))
  const receitas = totais.map(t => t.total_receitas)
  const despesas = totais.map(t => t.total_despesas)
  const saldos = totais.map((t, i) => receitas[i] - despesas[i])
  const valueFormatter = (valor: number | null) => (valor === null ? '' : formatarMoeda(valor))

  return (
    <ChartThemeProvider>
      <div className="space-y-2">
        <ChartsContainer
          xAxis={[{ data: meses, scaleType: 'band', id: 'meses' }]}
          yAxis={[{ id: 'valores' }]}
          series={[
            {
              type: 'bar',
              label: 'Receitas',
              data: receitas,
              color: COR_RECEITAS,
              stack: 'fluxo',
              valueFormatter,
            },
            {
              type: 'bar',
              label: 'Despesas',
              data: despesas,
              color: COR_DESPESAS,
              stack: 'fluxo',
              valueFormatter,
            },
            {
              type: 'line',
              label: 'Saldo líquido',
              data: saldos,
              color: COR_SALDO,
              valueFormatter,
            },
          ]}
          height={300}
        >
          <ChartsGrid horizontal />
          <BarPlot />
          <LinePlot />
          <ChartsXAxis axisId="meses" />
          <ChartsYAxis axisId="valores" />
          <ChartsAxisHighlight x="band" />
          <ChartsTooltip />
        </ChartsContainer>
        <ul className="flex flex-wrap justify-center gap-x-4 gap-y-2">
          {LEGENDA.map(item => (
            <li
              key={item.label}
              className="flex items-center gap-2 text-sm"
            >
              <span
                className="inline-block h-2.5 w-2.5 shrink-0 rounded-full"
                style={{ backgroundColor: item.cor }}
              />
              <span className="text-text-primary">{item.label}</span>
            </li>
          ))}
        </ul>
      </div>
    </ChartThemeProvider>
  )
}
