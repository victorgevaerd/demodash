'use client'

import BarChartOutlined from '@mui/icons-material/BarChartOutlined'
import DonutLargeOutlined from '@mui/icons-material/DonutLargeOutlined'
import ShowChartOutlined from '@mui/icons-material/ShowChartOutlined'
import { usePathname, useRouter, useSearchParams } from 'next/navigation'
import type { KeyboardEvent } from 'react'
import { useRef } from 'react'

import type { Aba, GraficosParams } from '../_utils'
import { TabColuna } from './tab-coluna'
import { TabLinha } from './tab-linha'
import { TabRosca } from './tab-rosca'

const ABAS: { value: Aba; label: string; Icon: typeof DonutLargeOutlined }[] = [
  { value: 'rosca', label: 'Rosca', Icon: DonutLargeOutlined },
  { value: 'linha', label: 'Linha', Icon: ShowChartOutlined },
  { value: 'coluna', label: 'Coluna', Icon: BarChartOutlined },
]

export type AtualizarParams = (mudancas: Partial<Record<keyof GraficosParams, string>>) => void

type Props = {
  params: GraficosParams
}

/**
 * Abas da página de gráficos. O estado (aba ativa, dataset e período de cada aba) vive na URL
 * — resolvido no servidor (`resolverGraficosParams`) e atualizado aqui via `router.replace`.
 * Isso torna cada visualização compartilhável e refresh-safe, e evita reavaliar
 * `mesAtual`/`hojeISO`/`anoAtual` no cliente (sem risco de divergência de hidratação).
 */
export function GraficosTabs({ params }: Readonly<Props>) {
  const router = useRouter()
  const pathname = usePathname()
  const searchParams = useSearchParams()
  const tabRefs = useRef<(HTMLButtonElement | null)[]>([])

  const atualizar: AtualizarParams = mudancas => {
    const novosParams = new URLSearchParams(searchParams.toString())
    for (const [chave, valor] of Object.entries(mudancas)) {
      novosParams.set(chave, valor)
    }
    router.replace(`${pathname}?${novosParams.toString()}`)
  }

  const aba = params.tab

  const irParaAba = (index: number) => {
    const destino = ABAS[index]
    atualizar({ tab: destino.value })
    tabRefs.current[index]?.focus()
  }

  const onKeyDownTab = (e: KeyboardEvent<HTMLButtonElement>, index: number) => {
    switch (e.key) {
      case 'ArrowRight':
        e.preventDefault()
        irParaAba((index + 1) % ABAS.length)
        break
      case 'ArrowLeft':
        e.preventDefault()
        irParaAba((index - 1 + ABAS.length) % ABAS.length)
        break
      case 'Home':
        e.preventDefault()
        irParaAba(0)
        break
      case 'End':
        e.preventDefault()
        irParaAba(ABAS.length - 1)
        break
    }
  }

  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
      <div
        role="tablist"
        aria-label="Tipo de gráfico"
        className="mb-6 flex gap-1 border-b border-white/10"
      >
        {ABAS.map((item, index) => (
          <button
            key={item.value}
            ref={el => {
              tabRefs.current[index] = el
            }}
            type="button"
            role="tab"
            id={`grafico-tab-${item.value}`}
            aria-selected={aba === item.value}
            aria-controls={`grafico-painel-${item.value}`}
            tabIndex={aba === item.value ? 0 : -1}
            onClick={() => {
              atualizar({ tab: item.value })
            }}
            onKeyDown={e => {
              onKeyDownTab(e, index)
            }}
            className={`-mb-px flex items-center gap-2 border-b-2 px-3 py-2 text-sm font-medium transition-colors sm:px-4 ${
              aba === item.value
                ? 'border-action-primary text-text-primary'
                : 'border-transparent text-text-secondary hover:text-text-primary'
            }`}
          >
            <item.Icon fontSize="small" />
            <span className="hidden sm:inline">{item.label}</span>
          </button>
        ))}
      </div>

      <div
        role="tabpanel"
        id={`grafico-painel-${aba}`}
        aria-labelledby={`grafico-tab-${aba}`}
      >
        {aba === 'rosca' && (
          <TabRosca
            params={params}
            atualizar={atualizar}
          />
        )}
        {aba === 'linha' && (
          <TabLinha
            params={params}
            atualizar={atualizar}
          />
        )}
        {aba === 'coluna' && (
          <TabColuna
            params={params}
            atualizar={atualizar}
          />
        )}
      </div>
    </div>
  )
}
