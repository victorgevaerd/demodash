'use client'

import { useState } from 'react'

import { ListError } from '@/components/ui/list-error'
import { SkeletonList } from '@/components/ui/skeleton'

import { useTotaisCategoria } from '../_hooks/use-totais-categoria'
import type { TipoTransacao } from '../_types'
import { formatarMesLabel, mesAnterior, proximoMes } from '../_utils'
import { CategoriaDonutChart } from './categoria-donut-chart'
import { GraficoChips } from './grafico-chips'
import { PeriodoStepper } from './periodo-stepper'

export type DatasetRosca = 'despesas' | 'receitas'

const OPCOES_DATASET: { value: DatasetRosca; label: string }[] = [
  { value: 'despesas', label: 'Despesas por categoria' },
  { value: 'receitas', label: 'Receitas por categoria' },
]

function tipoDoDataset(dataset: DatasetRosca): TipoTransacao {
  return dataset === 'despesas' ? 'SAIDA' : 'ENTRADA'
}

/** Valida o parâmetro `dataset` da URL; retorna "despesas" se ausente ou inválido */
export function datasetRoscaValidoOuPadrao(valor: string | undefined): DatasetRosca {
  return valor === 'despesas' || valor === 'receitas' ? valor : 'despesas'
}

type Props = {
  datasetInicial: DatasetRosca
  mesInicial: string
}

export function TabRosca({ datasetInicial, mesInicial }: Readonly<Props>) {
  const [dataset, setDataset] = useState<DatasetRosca>(datasetInicial)
  const [mes, setMes] = useState(mesInicial)

  const { totais, isLoading, error, mutate } = useTotaisCategoria(tipoDoDataset(dataset), mes)

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <GraficoChips
          opcoes={OPCOES_DATASET}
          valor={dataset}
          onChange={setDataset}
          ariaLabel="Dataset do gráfico de rosca"
        />
        <PeriodoStepper
          rotulo={formatarMesLabel(mes)}
          onAnterior={() => {
            setMes(mesAnterior(mes))
          }}
          onProximo={() => {
            setMes(proximoMes(mes))
          }}
          ariaLabelAnterior="Mês anterior"
          ariaLabelProximo="Próximo mês"
        />
      </div>

      {isLoading ? (
        <SkeletonList count={3} />
      ) : error ? (
        <ListError
          message="Não foi possível carregar os dados."
          onRetry={() => {
            void mutate()
          }}
        />
      ) : (
        <CategoriaDonutChart totais={totais} />
      )}
    </div>
  )
}
