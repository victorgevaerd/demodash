'use client'

import BarChartOutlined from '@mui/icons-material/BarChartOutlined'
import DonutLargeOutlined from '@mui/icons-material/DonutLargeOutlined'
import ShowChartOutlined from '@mui/icons-material/ShowChartOutlined'
import { useState } from 'react'

import type { DatasetRosca } from './tab-rosca'
import { TabRosca } from './tab-rosca'

export type Aba = 'rosca' | 'linha' | 'coluna'

/** Valida o parâmetro `tab` da URL; retorna "rosca" se ausente ou inválido */
export function abaValidaOuPadrao(valor: string | undefined): Aba {
  return valor === 'rosca' || valor === 'linha' || valor === 'coluna' ? valor : 'rosca'
}

const ABAS: { value: Aba; label: string; Icon: typeof DonutLargeOutlined }[] = [
  { value: 'rosca', label: 'Rosca', Icon: DonutLargeOutlined },
  { value: 'linha', label: 'Linha', Icon: ShowChartOutlined },
  { value: 'coluna', label: 'Coluna', Icon: BarChartOutlined },
]

type Props = {
  abaInicial: Aba
  datasetRoscaInicial: DatasetRosca
  mes: string
}

export function GraficosTabs({ abaInicial, datasetRoscaInicial, mes }: Readonly<Props>) {
  const [aba, setAba] = useState<Aba>(abaInicial)

  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
      <div
        role="tablist"
        className="mb-6 flex flex-wrap gap-1 border-b border-white/10"
      >
        {ABAS.map(item => (
          <button
            key={item.value}
            type="button"
            role="tab"
            aria-selected={aba === item.value}
            onClick={() => {
              setAba(item.value)
            }}
            className={`-mb-px flex items-center gap-2 border-b-2 px-4 py-2 text-sm font-medium transition-colors ${
              aba === item.value
                ? 'border-action-primary text-text-primary'
                : 'border-transparent text-text-secondary hover:text-text-primary'
            }`}
          >
            <item.Icon fontSize="small" />
            {item.label}
          </button>
        ))}
      </div>

      {aba === 'rosca' && (
        <TabRosca
          datasetInicial={datasetRoscaInicial}
          mesInicial={mes}
        />
      )}
      {aba === 'linha' && (
        <p className="py-12 text-center text-sm text-text-secondary">Em breve.</p>
      )}
      {aba === 'coluna' && (
        <p className="py-12 text-center text-sm text-text-secondary">Em breve.</p>
      )}
    </div>
  )
}
