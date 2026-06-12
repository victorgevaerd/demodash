'use client'

import { useState } from 'react'

import { ListError } from '@/components/ui/list-error'
import { SkeletonList } from '@/components/ui/skeleton'

import { useSerieMensal } from '../_hooks/use-serie-mensal'
import { formatarMesLabel, mesAnterior, mesAtual, proximoMes, ultimosMeses } from '../_utils'
import { BalancoMensalChart } from './balanco-mensal-chart'
import { FluxoCaixaChart } from './fluxo-caixa-chart'
import { GraficoChips } from './grafico-chips'
import { PeriodoStepper } from './periodo-stepper'

type DatasetColuna = 'balanco' | 'fluxo'

const OPCOES_DATASET: { value: DatasetColuna; label: string }[] = [
  { value: 'balanco', label: 'Balanço mensal' },
  { value: 'fluxo', label: 'Fluxo de caixa semestral' },
]

export function TabColuna() {
  const [dataset, setDataset] = useState<DatasetColuna>('balanco')
  const [mesInicio, setMesInicio] = useState(mesAtual())
  const [mesFim, setMesFim] = useState(mesAtual())
  const [mesFluxo, setMesFluxo] = useState(mesAtual())

  const intervaloInvalido = dataset === 'balanco' && mesInicio > mesFim
  const intervalo =
    dataset === 'balanco'
      ? { inicio: intervaloInvalido ? mesFim : mesInicio, fim: mesFim }
      : ultimosMeses(mesFluxo, 6)

  const { totais, isLoading, error, mutate } = useSerieMensal(intervalo.inicio, intervalo.fim)

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <GraficoChips
          opcoes={OPCOES_DATASET}
          valor={dataset}
          onChange={setDataset}
          ariaLabel="Dataset do gráfico de coluna"
        />
        {dataset === 'balanco' ? (
          <div className="flex flex-wrap items-center gap-2">
            <PeriodoStepper
              rotulo={formatarMesLabel(mesInicio)}
              onAnterior={() => {
                setMesInicio(mesAnterior(mesInicio))
              }}
              onProximo={() => {
                setMesInicio(proximoMes(mesInicio))
              }}
              ariaLabelAnterior="Mês inicial anterior"
              ariaLabelProximo="Próximo mês inicial"
            />
            <span className="text-sm text-text-secondary">até</span>
            <PeriodoStepper
              rotulo={formatarMesLabel(mesFim)}
              onAnterior={() => {
                setMesFim(mesAnterior(mesFim))
              }}
              onProximo={() => {
                setMesFim(proximoMes(mesFim))
              }}
              ariaLabelAnterior="Mês final anterior"
              ariaLabelProximo="Próximo mês final"
            />
          </div>
        ) : (
          <PeriodoStepper
            rotulo={formatarMesLabel(mesFluxo)}
            onAnterior={() => {
              setMesFluxo(mesAnterior(mesFluxo))
            }}
            onProximo={() => {
              setMesFluxo(proximoMes(mesFluxo))
            }}
            ariaLabelAnterior="Mês anterior"
            ariaLabelProximo="Próximo mês"
          />
        )}
      </div>

      {intervaloInvalido ? (
        <p className="py-12 text-center text-sm text-text-secondary">
          O mês inicial deve ser anterior ou igual ao mês final.
        </p>
      ) : isLoading ? (
        <SkeletonList count={3} />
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
