'use client'

import { BarChart } from '@mui/x-charts/BarChart'

import { formatarMoeda } from '@/utils/formatters'

import type { TotalMensalItem } from '../_types'
import { COR_DESPESAS, COR_RECEITAS, formatarMesCurto } from '../_utils'
import { ChartThemeProvider } from './chart-theme'

type Props = {
  totais: TotalMensalItem[]
}

/** Gráfico de colunas agrupadas com receitas e despesas de cada mês do intervalo. */
export function BalancoMensalChart({ totais }: Readonly<Props>) {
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
  const valueFormatter = (valor: number | null) => (valor === null ? '' : formatarMoeda(valor))

  return (
    <ChartThemeProvider>
      <BarChart
        xAxis={[{ data: meses, scaleType: 'band', id: 'meses' }]}
        series={[
          { label: 'Receitas', data: receitas, color: COR_RECEITAS, valueFormatter },
          { label: 'Despesas', data: despesas, color: COR_DESPESAS, valueFormatter },
        ]}
        height={300}
      />
    </ChartThemeProvider>
  )
}
