'use client'

import { ListError } from '@/components/ui/list-error'
import { SkeletonChart } from '@/components/ui/skeleton'

import { useSerieMensal } from '../_hooks/use-serie-mensal'
import type { DatasetColuna, GraficosParams } from '../_utils'
import {
  formatarIntervaloMeses,
  formatarMesLabel,
  mesAnterior,
  proximoMes,
  resolverIntervaloColuna,
} from '../_utils'
import { BalancoMensalChart } from './balanco-mensal-chart'
import { FluxoCaixaChart } from './fluxo-caixa-chart'
import { GraficoChips } from './grafico-chips'
import type { AtualizarParams } from './graficos-tabs'
import { PeriodoStepper } from './periodo-stepper'

const OPCOES_DATASET: { value: DatasetColuna; label: string }[] = [
  { value: 'balanco', label: 'Balanço mensal' },
  { value: 'fluxo', label: 'Fluxo de caixa semestral' },
]

type Props = {
  params: GraficosParams
  atualizar: AtualizarParams
}

export function TabColuna({ params, atualizar }: Readonly<Props>) {
  const {
    colunaDataset: dataset,
    colunaMesInicio: mesInicio,
    colunaMesFim: mesFim,
    colunaMesFluxo: mesFluxo,
  } = params

  const { intervalo, invalido: intervaloInvalido } = resolverIntervaloColuna(dataset, {
    mesInicio,
    mesFim,
    mesFluxo,
  })

  const { totais, isLoading, error, mutate } = useSerieMensal(intervalo.inicio, intervalo.fim)

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <GraficoChips
          opcoes={OPCOES_DATASET}
          valor={dataset}
          onChange={valor => {
            atualizar({ colunaDataset: valor })
          }}
          ariaLabel="Dataset do gráfico de coluna"
        />
        <div className="flex w-full justify-center md:w-auto md:justify-start">
          {dataset === 'balanco' ? (
            <div className="flex flex-nowrap items-center justify-center gap-1 md:gap-2">
              <PeriodoStepper
                rotulo={formatarMesLabel(mesInicio)}
                onAnterior={() => {
                  atualizar({ colunaMesInicio: mesAnterior(mesInicio) })
                }}
                onProximo={() => {
                  atualizar({ colunaMesInicio: proximoMes(mesInicio) })
                }}
                ariaLabelAnterior="Mês inicial anterior"
                ariaLabelProximo="Próximo mês inicial"
                mes={mesInicio}
                onSelecionarMes={valor => {
                  atualizar({ colunaMesInicio: valor })
                }}
              />
              <span className="text-sm text-text-secondary">até</span>
              <PeriodoStepper
                rotulo={formatarMesLabel(mesFim)}
                onAnterior={() => {
                  atualizar({ colunaMesFim: mesAnterior(mesFim) })
                }}
                onProximo={() => {
                  atualizar({ colunaMesFim: proximoMes(mesFim) })
                }}
                ariaLabelAnterior="Mês final anterior"
                ariaLabelProximo="Próximo mês final"
                mes={mesFim}
                onSelecionarMes={valor => {
                  atualizar({ colunaMesFim: valor })
                }}
              />
            </div>
          ) : (
            <PeriodoStepper
              rotulo={formatarIntervaloMeses(intervalo.inicio, intervalo.fim)}
              onAnterior={() => {
                atualizar({ colunaMesFluxo: mesAnterior(mesFluxo) })
              }}
              onProximo={() => {
                atualizar({ colunaMesFluxo: proximoMes(mesFluxo) })
              }}
              ariaLabelAnterior="Mês anterior"
              ariaLabelProximo="Próximo mês"
              mes={mesFluxo}
              onSelecionarMes={valor => {
                atualizar({ colunaMesFluxo: valor })
              }}
            />
          )}
        </div>
      </div>

      {intervaloInvalido ? (
        <p className="py-12 text-center text-sm text-text-secondary">
          O mês inicial deve ser anterior ou igual ao mês final.
        </p>
      ) : isLoading ? (
        <SkeletonChart />
      ) : error ? (
        <ListError
          message="Não foi possível carregar os dados."
          onRetry={() => {
            void mutate()
          }}
        />
      ) : dataset === 'balanco' ? (
        <BalancoMensalChart totais={totais} />
      ) : (
        <FluxoCaixaChart totais={totais} />
      )}
    </div>
  )
}
