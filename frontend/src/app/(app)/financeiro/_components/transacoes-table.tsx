import ReceiptLongOutlined from '@mui/icons-material/ReceiptLongOutlined'
import Link from 'next/link'

import { Badge } from '@/components/ui/badge'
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

type RowProps = {
  t: TransacaoItem
  canEdit: boolean
  canDelete: boolean
}

function TransacaoRow({ t, canEdit, canDelete }: Readonly<RowProps>) {
  return (
    <tr className="border-b border-white/5 last:border-0">
      <td className="px-4 py-3 text-text-secondary">{formatarData(t.data)}</td>
      <td className="py-3 pr-4">
        <Badge
          label={t.tipo === 'ENTRADA' ? 'Entrada' : 'Saída'}
          className={`rounded-full ${t.tipo === 'ENTRADA' ? 'bg-success/10 text-success' : 'bg-error/10 text-error'}`}
        />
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
      <td className="py-3 pr-4">
        {t.comprovante_url ? (
          <a
            href={t.comprovante_url}
            target="_blank"
            rel="noopener noreferrer"
            title="Ver comprovante"
            className="text-text-secondary opacity-70 hover:opacity-100"
          >
            <ReceiptLongOutlined sx={{ fontSize: 18 }} />
          </a>
        ) : (
          <span className="text-text-secondary">—</span>
        )}
      </td>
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
  )
}

function TransacaoCard({ t, canEdit, canDelete }: Readonly<RowProps>) {
  return (
    <div className="rounded-xl border border-white/5 bg-surface p-4">
      <div className="mb-3 flex items-start justify-between gap-2">
        <div className="flex flex-wrap items-center gap-2">
          <Badge
            label={t.tipo === 'ENTRADA' ? 'Entrada' : 'Saída'}
            className={`rounded-full ${t.tipo === 'ENTRADA' ? 'bg-success/10 text-success' : 'bg-error/10 text-error'}`}
          />
          <span className="text-xs text-text-secondary">
            {CATEGORIA_LABELS[t.categoria] ?? t.categoria}
          </span>
        </div>
        <span
          className={`shrink-0 font-medium tabular-nums ${t.tipo === 'ENTRADA' ? 'text-success' : 'text-error'}`}
        >
          {t.tipo === 'SAIDA' ? '-' : ''}
          {formatarValor(t.valor)}
        </span>
      </div>

      <p className="mb-1 text-sm text-text-primary">{t.descricao}</p>
      <p className="text-xs text-text-secondary">{formatarData(t.data)}</p>

      {(Boolean(t.comprovante_url) || canEdit || canDelete) && (
        <div className="mt-3 flex items-center gap-3 border-t border-white/5 pt-3">
          {t.comprovante_url && (
            <a
              href={t.comprovante_url}
              target="_blank"
              rel="noopener noreferrer"
              className="flex items-center gap-1 text-xs text-text-secondary opacity-70 hover:opacity-100"
              title="Ver comprovante"
            >
              <ReceiptLongOutlined sx={{ fontSize: 14 }} />
              Comprovante
            </a>
          )}
          {canEdit && (
            <Link
              href={`/financeiro/${t.id}/editar`}
              className="ml-auto text-sm text-brand-primary hover:underline"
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
      )}
    </div>
  )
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
    <>
      {/* Tabela — md+ */}
      <div className="hidden md:block">
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="border-b border-white/10 text-left text-text-secondary">
                <th className="px-4 pb-3 font-medium">Data</th>
                <th className="pb-3 pr-4 font-medium">Tipo</th>
                <th className="pb-3 pr-4 font-medium">Categoria</th>
                <th className="pb-3 pr-4 font-medium">Valor</th>
                <th className="pb-3 pr-4 font-medium">Descrição</th>
                <th className="pb-3 pr-4 font-medium">Comprovante</th>
                {(canEdit || canDelete) && <th className="pb-3 font-medium">Ações</th>}
              </tr>
            </thead>
            <tbody>
              {transacoes.map(t => (
                <TransacaoRow
                  key={t.id}
                  t={t}
                  canEdit={canEdit}
                  canDelete={canDelete}
                />
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Cards — mobile */}
      <div className="space-y-3 md:hidden">
        {transacoes.map(t => (
          <TransacaoCard
            key={t.id}
            t={t}
            canEdit={canEdit}
            canDelete={canDelete}
          />
        ))}
      </div>
    </>
  )
}
