import Link from 'next/link'

import { formatarMoeda } from '@/utils/formatters'

import type { ResumoFinanceiroItem } from '../_types'
import { intervaloDoMes } from '../_utils'
import { MesSelector } from './mes-selector'

type Props = {
  resumo: ResumoFinanceiroItem | null
  mes: string
  basePath?: string
  variant?: 'acumulado' | 'mes'
}

export function ResumoCard({ resumo, mes, basePath, variant = 'acumulado' }: Readonly<Props>) {
  const { inicio, fim } = intervaloDoMes(mes)

  const valorPrincipal = resumo
    ? variant === 'mes'
      ? resumo.total_receitas - resumo.total_despesas
      : resumo.saldo_acumulado
    : null

  const rotuloPrincipal = variant === 'mes' ? 'Balanço do mês' : 'Saldo acumulado'

  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
      <div className="flex justify-center">
        <MesSelector
          mes={mes}
          basePath={basePath}
        />
      </div>

      <Link
        href={`/financeiro/transacoes?dataInicio=${inicio}&dataFim=${fim}`}
        className="mt-4 block rounded-lg p-2 text-center transition-colors hover:bg-background"
      >
        <p className="text-sm text-text-secondary">{rotuloPrincipal}</p>
        <p
          className={`mt-1 text-3xl font-bold tabular-nums ${valorPrincipal !== null && valorPrincipal < 0 ? 'text-error' : 'text-text-primary'}`}
        >
          {valorPrincipal !== null ? formatarMoeda(valorPrincipal) : '—'}
        </p>
      </Link>

      <div className="mt-4 grid grid-cols-2 gap-4">
        <Link
          href={`/financeiro/transacoes?tipo=ENTRADA&dataInicio=${inicio}&dataFim=${fim}`}
          className="block rounded-lg p-2 text-center transition-colors hover:bg-background"
        >
          <p className="text-sm text-text-secondary">Receitas no mês</p>
          <p className="mt-1 text-2xl font-bold tabular-nums text-success">
            {resumo ? formatarMoeda(resumo.total_receitas) : '—'}
          </p>
        </Link>
        <Link
          href={`/financeiro/transacoes?tipo=SAIDA&dataInicio=${inicio}&dataFim=${fim}`}
          className="block rounded-lg p-2 text-center transition-colors hover:bg-background"
        >
          <p className="text-sm text-text-secondary">Despesas no mês</p>
          <p className="mt-1 text-2xl font-bold tabular-nums text-error">
            {resumo ? formatarMoeda(resumo.total_despesas) : '—'}
          </p>
        </Link>
      </div>
    </div>
  )
}
