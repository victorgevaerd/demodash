'use client'

import { useState } from 'react'

import { ListError } from '@/components/ui/list-error'
import { SkeletonChart } from '@/components/ui/skeleton'

import { useSerieTemporal } from '../_hooks/use-serie-temporal'
import type { Granularidade } from '../_types'
import {
  anoAnterior,
  anoAtual,
  formatarIntervaloSemana,
  formatarMesLabel,
  hojeISO,
  intervaloDaSemana,
  intervaloDoAno,
  intervaloDoMes,
  mesAnterior,
  mesAtual,
  proximaSemana,
  proximoAno,
  proximoMes,
  semanaAnterior,
} from '../_utils'
import { GraficoChips } from './grafico-chips'
import { PeriodoStepper } from './periodo-stepper'
import { SerieLinhaChart } from './serie-linha-chart'

type DatasetLinha = 'semana' | 'mes' | 'ano'

const OPCOES_DATASET: { value: DatasetLinha; label: string }[] = [
  { value: 'semana', label: 'Despesas da semana' },
  { value: 'mes', label: 'Despesas do mês' },
  { value: 'ano', label: 'Despesas do ano' },
]

export function TabLinha() {
  const [dataset, setDataset] = useState<DatasetLinha>('semana')
  const [semanaAncora, setSemanaAncora] = useState(hojeISO())
  const [mes, setMes] = useState(mesAtual())
  const [ano, setAno] = useState(anoAtual())

  let inicio: string
  let fim: string
  let granularidade: Granularidade
  let rotulo: string
  let onAnterior: () => void
  let onProximo: () => void
  let mesSelecionavel: string | undefined
  let onSelecionarMes: ((mes: string) => void) | undefined

  switch (dataset) {
    case 'semana': {
      const intervalo = intervaloDaSemana(semanaAncora)
      inicio = intervalo.inicio
      fim = intervalo.fim
      granularidade = 'DIA'
      rotulo = formatarIntervaloSemana(intervalo.inicio, intervalo.fim)
      onAnterior = () => {
        setSemanaAncora(semanaAnterior(semanaAncora))
      }
      onProximo = () => {
        setSemanaAncora(proximaSemana(semanaAncora))
      }
      break
    }
    case 'mes': {
      const intervalo = intervaloDoMes(mes)
      inicio = intervalo.inicio
      fim = intervalo.fim
      granularidade = 'DIA'
      rotulo = formatarMesLabel(mes)
      onAnterior = () => {
        setMes(mesAnterior(mes))
      }
      onProximo = () => {
        setMes(proximoMes(mes))
      }
      mesSelecionavel = mes
      onSelecionarMes = setMes
      break
    }
    case 'ano': {
      const intervalo = intervaloDoAno(ano)
      inicio = intervalo.inicio
      fim = intervalo.fim
      granularidade = 'MES'
      rotulo = ano
      onAnterior = () => {
        setAno(anoAnterior(ano))
      }
      onProximo = () => {
        setAno(proximoAno(ano))
      }
      break
    }
  }

  const { pontos, isLoading, error, mutate } = useSerieTemporal('SAIDA', granularidade, inicio, fim)

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <GraficoChips
          opcoes={OPCOES_DATASET}
          valor={dataset}
          onChange={setDataset}
          ariaLabel="Dataset do gráfico de linha"
        />
        <div className="flex w-full justify-center md:w-auto md:justify-start">
          <PeriodoStepper
            rotulo={rotulo}
            onAnterior={onAnterior}
            onProximo={onProximo}
            mes={mesSelecionavel}
            onSelecionarMes={onSelecionarMes}
          />
        </div>
      </div>

      {isLoading ? (
        <SkeletonChart />
      ) : error ? (
        <ListError
          message="Não foi possível carregar os dados."
          onRetry={() => {
            void mutate()
          }}
        />
      ) : (
        <SerieLinhaChart
          pontos={pontos}
          granularidade={granularidade}
        />
      )}
    </div>
  )
}
