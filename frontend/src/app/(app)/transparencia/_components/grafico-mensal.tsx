'use client'

import { BarChart } from '@mui/x-charts/BarChart'

import type { TotalMensal } from '../_types'

type GraficoMensalProps = {
  serieMensal: TotalMensal[]
}

export function GraficoMensal({ serieMensal }: Readonly<GraficoMensalProps>) {
  if (serieMensal.length === 0) {
    return (
      <div className="flex h-64 items-center justify-center text-sm text-text-secondary">
        Nenhum dado disponível para o período
      </div>
    )
  }

  const meses = serieMensal.map(item => {
    const [ano, mes] = item.mes.split('-')
    return `${mes}/${ano}`
  })

  const entradas = serieMensal.map(item => item.entradas)
  const saidas = serieMensal.map(item => item.saidas)

  const formatarMoeda = (value: number | null) =>
    value === null
      ? ''
      : new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(value)

  return (
    <BarChart
      xAxis={[{ data: meses, scaleType: 'band' }]}
      series={[
        { data: entradas, label: 'Entradas', valueFormatter: formatarMoeda },
        { data: saidas, label: 'Saídas', valueFormatter: formatarMoeda },
      ]}
      height={300}
    />
  )
}
