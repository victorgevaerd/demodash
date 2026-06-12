import Link from 'next/link'

import { Badge } from '@/components/ui/badge'

import type { TransacaoItem } from '../_types'
import { CATEGORIA_LABELS, formatarData, formatarValor } from '../_utils'

type Props = {
  transacoes: TransacaoItem[]
}

export function UltimasTransacoesCard({ transacoes }: Readonly<Props>) {
  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
      <div className="flex items-center justify-between">
        <h2 className="text-base font-semibold text-text-primary">Últimas transações</h2>
        <Link
          href="/financeiro/transacoes"
          className="text-sm text-brand-primary hover:underline"
        >
          Ver todas
        </Link>
      </div>

      {transacoes.length === 0 ? (
        <p className="mt-4 text-sm text-text-secondary">Nenhuma transação registrada no mês.</p>
      ) : (
        <ul className="mt-4 space-y-3">
          {transacoes.map(t => (
            <li
              key={t.id}
              className="flex items-center justify-between gap-3 text-sm"
            >
              <div className="min-w-0">
                <p className="truncate text-text-primary">{t.descricao}</p>
                <p className="text-text-secondary">
                  {formatarData(t.data)} · {CATEGORIA_LABELS[t.categoria]}
                </p>
              </div>
              <div className="flex shrink-0 items-center gap-2">
                <span
                  className={`font-medium tabular-nums ${t.tipo === 'ENTRADA' ? 'text-success' : 'text-error'}`}
                >
                  {t.tipo === 'SAIDA' ? '-' : ''}
                  {formatarValor(t.valor)}
                </span>
                <Badge
                  label={t.tipo === 'ENTRADA' ? 'Entrada' : 'Saída'}
                  className={`hidden rounded-full sm:inline-flex ${t.tipo === 'ENTRADA' ? 'bg-success/10 text-success' : 'bg-error/10 text-error'}`}
                />
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  )
}
