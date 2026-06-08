import Link from 'next/link'

import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import type { TransacaoItem } from '../_types'
import { ExcluirTransacaoDialog } from './excluir-transacao-dialog'

const CATEGORIA_LABELS: Record<string, string> = {
  MENSALIDADE: 'Mensalidade',
  DOACAO: 'Doação',
  EVENTO: 'Evento',
  MATERIAL: 'Material',
  TAXA: 'Taxa',
  OUTROS: 'Outros',
}

function formatarValor(valor: number) {
  return new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(valor)
}

function formatarData(data: string) {
  return new Date(`${data}T12:00:00`).toLocaleDateString('pt-BR')
}

type Props = {
  transacoes: TransacaoItem[]
  me: MeData
}

export function TransacoesTable({ transacoes, me }: Readonly<Props>) {
  const canEdit = hasAuthority(me, Permissions.FINANCEIRO_EDITAR)
  const canDelete = hasAuthority(me, Permissions.FINANCEIRO_DELETAR)

  if (transacoes.length === 0) {
    return (
      <p className="py-8 text-center text-sm text-text-secondary">Nenhuma transação registrada.</p>
    )
  }

  return (
    <div className="overflow-x-auto">
      <table className="w-full text-sm">
        <thead>
          <tr className="border-b border-white/10 text-left text-text-secondary">
            <th className="pb-3 pr-4 font-medium">Data</th>
            <th className="pb-3 pr-4 font-medium">Tipo</th>
            <th className="pb-3 pr-4 font-medium">Categoria</th>
            <th className="pb-3 pr-4 font-medium">Valor</th>
            <th className="pb-3 pr-4 font-medium">Descrição</th>
            {(canEdit || canDelete) && <th className="pb-3 font-medium">Ações</th>}
          </tr>
        </thead>
        <tbody>
          {transacoes.map(t => (
            <tr
              key={t.id}
              className="border-b border-white/5 last:border-0"
            >
              <td className="py-3 pr-4 text-text-secondary">{formatarData(t.data)}</td>
              <td className="py-3 pr-4">
                <span
                  className={`inline-flex items-center rounded-full px-2 py-0.5 text-xs font-medium ${
                    t.tipo === 'ENTRADA' ? 'bg-success/10 text-success' : 'bg-error/10 text-error'
                  }`}
                >
                  {t.tipo === 'ENTRADA' ? 'Entrada' : 'Saída'}
                </span>
              </td>
              <td className="py-3 pr-4 text-text-secondary">
                {CATEGORIA_LABELS[t.categoria] ?? t.categoria}
              </td>
              <td
                className={`py-3 pr-4 font-medium tabular-nums ${t.tipo === 'ENTRADA' ? 'text-success' : 'text-error'}`}
              >
                {t.tipo === 'SAIDA' ? '-' : ''}
                {formatarValor(t.valor)}
              </td>
              <td className="max-w-xs truncate py-3 pr-4 text-text-primary">{t.descricao}</td>
              {(canEdit || canDelete) && (
                <td className="py-3">
                  <div className="flex gap-3">
                    {canEdit && (
                      <Link
                        href={`/financeiro/${t.id}/editar`}
                        className="text-sm text-brand-primary hover:underline"
                      >
                        Editar
                      </Link>
                    )}
                    {canDelete && (
                      <ExcluirTransacaoDialog
                        id={t.id}
                        descricao={t.descricao}
                      />
                    )}
                  </div>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
