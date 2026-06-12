'use client'

import { ListError } from '@/components/ui/list-error'
import { SkeletonChart } from '@/components/ui/skeleton'

import { useTotaisCategoria } from '../_hooks/use-totais-categoria'
import type { TipoTransacao } from '../_types'
import type { DatasetRosca, GraficosParams } from '../_utils'
import { formatarMesLabel, mesAnterior, proximoMes } from '../_utils'
import { CategoriaDonutChart } from './categoria-donut-chart'
import { GraficoChips } from './grafico-chips'
import type { AtualizarParams } from './graficos-tabs'
import { PeriodoStepper } from './periodo-stepper'

const OPCOES_DATASET: { value: DatasetRosca; label: string }[] = [
  { value: 'despesas', label: 'Despesas por categoria' },
  { value: 'receitas', label: 'Receitas por categoria' },
]

function tipoDoDataset(dataset: DatasetRosca): TipoTransacao {
  return dataset === 'despesas' ? 'SAIDA' : 'ENTRADA'
}

type Props = {
  params: GraficosParams
  atualizar: AtualizarParams
}

export function TabRosca({ params, atualizar }: Readonly<Props>) {
  const { roscaDataset: dataset, roscaMes: mes } = params

  const tipo = tipoDoDataset(dataset)
  const { totais, isLoading, error, mutate } = useTotaisCategoria(tipo, mes)

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <GraficoChips
          opcoes={OPCOES_DATASET}
          valor={dataset}
          onChange={valor => {
            atualizar({ roscaDataset: valor })
          }}
          ariaLabel="Dataset do gráfico de rosca"
        />
        <div className="flex w-full justify-center md:w-auto md:justify-start">
          <PeriodoStepper
            rotulo={formatarMesLabel(mes)}
            onAnterior={() => {
              atualizar({ roscaMes: mesAnterior(mes) })
            }}
            onProximo={() => {
              atualizar({ roscaMes: proximoMes(mes) })
            }}
            ariaLabelAnterior="Mês anterior"
            ariaLabelProximo="Próximo mês"
            mes={mes}
            onSelecionarMes={valor => {
              atualizar({ roscaMes: valor })
            }}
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
        <CategoriaDonutChart
          totais={totais}
          tipo={tipo}
        />
      )}
    </div>
  )
}
