'use client'

import { ListError } from '@/components/ui/list-error'
import { SkeletonChart } from '@/components/ui/skeleton'

import { useSerieTemporal } from '../_hooks/use-serie-temporal'
import type { DatasetLinha, GraficosParams } from '../_utils'
import {
  anoAnterior,
  mesAnterior,
  proximaSemana,
  proximoAno,
  proximoMes,
  resolverParametrosLinha,
  semanaAnterior,
} from '../_utils'
import { GraficoChips } from './grafico-chips'
import type { AtualizarParams } from './graficos-tabs'
import { PeriodoStepper } from './periodo-stepper'
import { SerieLinhaChart } from './serie-linha-chart'

const OPCOES_DATASET: { value: DatasetLinha; label: string }[] = [
  { value: 'semana', label: 'Despesas da semana' },
  { value: 'mes', label: 'Despesas do mês' },
  { value: 'ano', label: 'Despesas do ano' },
]

type Props = {
  params: GraficosParams
  atualizar: AtualizarParams
}

export function TabLinha({ params, atualizar }: Readonly<Props>) {
  const { linhaDataset: dataset, linhaSemana: semana, linhaMes: mes, linhaAno: ano } = params

  const { inicio, fim, granularidade, rotulo } = resolverParametrosLinha(dataset, {
    semana,
    mes,
    ano,
  })

  let onAnterior: () => void
  let onProximo: () => void
  let mesSelecionavel: string | undefined
  let onSelecionarMes: ((mes: string) => void) | undefined

  switch (dataset) {
    case 'semana':
      onAnterior = () => {
        atualizar({ linhaSemana: semanaAnterior(semana) })
      }
      onProximo = () => {
        atualizar({ linhaSemana: proximaSemana(semana) })
      }
      break
    case 'mes':
      onAnterior = () => {
        atualizar({ linhaMes: mesAnterior(mes) })
      }
      onProximo = () => {
        atualizar({ linhaMes: proximoMes(mes) })
      }
      mesSelecionavel = mes
      onSelecionarMes = valor => {
        atualizar({ linhaMes: valor })
      }
      break
    case 'ano':
      onAnterior = () => {
        atualizar({ linhaAno: anoAnterior(ano) })
      }
      onProximo = () => {
        atualizar({ linhaAno: proximoAno(ano) })
      }
      break
  }

  const { pontos, isLoading, error, mutate } = useSerieTemporal('SAIDA', granularidade, inicio, fim)

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <GraficoChips
          opcoes={OPCOES_DATASET}
          valor={dataset}
          onChange={valor => {
            atualizar({ linhaDataset: valor })
          }}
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
