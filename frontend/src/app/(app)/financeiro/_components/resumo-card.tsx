import Link from 'next/link'

import type { ResumoFinanceiroItem } from '../_types'
import { formatarValor } from '../_utils'
import { MesSelector } from './mes-selector'

type Props = {
  resumo: ResumoFinanceiroItem | null
  mes: string
}

export function ResumoCard({ resumo, mes }: Readonly<Props>) {
  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
      <div className="flex justify-center">
        <MesSelector mes={mes} />
      </div>

      <Link
        href={`/financeiro/transacoes?mes=${mes}`}
        className="mt-4 block rounded-lg p-2 text-center transition-colors hover:bg-background"
      >
        <p className="text-sm text-text-secondary">Saldo acumulado</p>
        <p
          className={`mt-1 text-3xl font-bold tabular-nums ${resumo && resumo.saldo_acumulado < 0 ? 'text-error' : 'text-text-primary'}`}
        >
          {resumo ? formatarValor(resumo.saldo_acumulado) : '—'}
        </p>
      </Link>

      <div className="mt-4 grid grid-cols-2 gap-4">
        <Link
          href={`/financeiro/transacoes?tipo=ENTRADA&mes=${mes}`}
          className="block rounded-lg p-2 text-center transition-colors hover:bg-background"
        >
          <p className="text-sm text-text-secondary">Receitas no mês</p>
          <p className="mt-1 text-2xl font-bold tabular-nums text-success">
            {resumo ? formatarValor(resumo.total_receitas) : '—'}
          </p>
        </Link>
        <Link
          href={`/financeiro/transacoes?tipo=SAIDA&mes=${mes}`}
          className="block rounded-lg p-2 text-center transition-colors hover:bg-background"
        >
          <p className="text-sm text-text-secondary">Despesas no mês</p>
          <p className="mt-1 text-2xl font-bold tabular-nums text-error">
            {resumo ? formatarValor(resumo.total_despesas) : '—'}
          </p>
        </Link>
      </div>
    </div>
  )
}
