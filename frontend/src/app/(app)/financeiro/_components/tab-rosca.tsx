'use client'

import { useState } from 'react'

import { ListError } from '@/components/ui/list-error'
import { SkeletonChart } from '@/components/ui/skeleton'

import { useTotaisCategoria } from '../_hooks/use-totais-categoria'
import type { TipoTransacao } from '../_types'
import type { DatasetRosca } from '../_utils'
import { formatarMesLabel, mesAnterior, proximoMes } from '../_utils'
import { CategoriaDonutChart } from './categoria-donut-chart'
import { GraficoChips } from './grafico-chips'
import { PeriodoStepper } from './periodo-stepper'

const OPCOES_DATASET: { value: DatasetRosca; label: string }[] = [
  { value: 'despesas', label: 'Despesas por categoria' },
  { value: 'receitas', label: 'Receitas por categoria' },
]

function tipoDoDataset(dataset: DatasetRosca): TipoTransacao {
  return dataset === 'despesas' ? 'SAIDA' : 'ENTRADA'
}

type Props = {
  datasetInicial: DatasetRosca
  mesInicial: string
}

export function TabRosca({ datasetInicial, mesInicial }: Readonly<Props>) {
  const [dataset, setDataset] = useState<DatasetRosca>(datasetInicial)
  const [mes, setMes] = useState(mesInicial)

  const tipo = tipoDoDataset(dataset)
  const { totais, isLoading, error, mutate } = useTotaisCategoria(tipo, mes)

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <GraficoChips
          opcoes={OPCOES_DATASET}
          valor={dataset}
          onChange={setDataset}
          ariaLabel="Dataset do gráfico de rosca"
        />
        <div className="flex w-full justify-center md:w-auto md:justify-start">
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
            mes={mes}
            onSelecionarMes={setMes}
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
