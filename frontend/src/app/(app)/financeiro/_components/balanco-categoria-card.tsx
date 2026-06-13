import Link from 'next/link'

import { formatarMoeda } from '@/utils/formatters'

import type { TipoTransacao, TotalPorCategoriaItem } from '../_types'
import { intervaloDoMes } from '../_utils'

const CORES = {
  success: { texto: 'text-success', barra: 'bg-success' },
  error: { texto: 'text-error', barra: 'bg-error' },
} as const

type Props = {
  titulo: string
  tipo: TipoTransacao
  totais: TotalPorCategoriaItem[]
  mes: string
  cor: keyof typeof CORES
}

export function BalancoCategoriaCard({ titulo, tipo, totais, mes, cor }: Readonly<Props>) {
  const { inicio, fim } = intervaloDoMes(mes)
  const total = totais.reduce((acc, item) => acc + item.total, 0)
  const ordenados = [...totais].filter(item => item.total > 0).sort((a, b) => b.total - a.total)
  const { texto, barra } = CORES[cor]

  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
      <div className="flex items-center justify-between">
        <h2 className="text-base font-semibold text-text-primary">{titulo}</h2>
        <span className={`text-sm font-medium tabular-nums ${texto}`}>{formatarMoeda(total)}</span>
      </div>

      {ordenados.length === 0 ? (
        <p className="mt-4 text-sm text-text-secondary">Nenhum lançamento registrado no mês.</p>
      ) : (
        <ul className="mt-4 space-y-3">
          {ordenados.map(item => {
            const percentual = total > 0 ? (item.total / total) * 100 : 0
            return (
              <li key={item.categoria_id}>
                <Link
                  href={`/financeiro/transacoes?tipo=${tipo}&categoria=${item.categoria_id}&dataInicio=${inicio}&dataFim=${fim}`}
                  className="block rounded-lg transition-colors hover:bg-background"
                >
                  <div className="flex items-center justify-between text-sm">
                    <span className="text-text-primary">{item.categoria_nome}</span>
                    <span className="font-medium tabular-nums text-text-primary">
                      {formatarMoeda(item.total)}
                    </span>
                  </div>
                  <div className="mt-1 h-1.5 w-full overflow-hidden rounded-full bg-background">
                    <div
                      className={`h-full rounded-full ${barra}`}
                      style={{ width: `${String(percentual)}%` }}
                    />
                  </div>
                </Link>
              </li>
            )
          })}
        </ul>
      )}
    </div>
  )
}
