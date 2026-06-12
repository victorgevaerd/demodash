'use client'

import DeleteOutlined from '@mui/icons-material/DeleteOutlined'
import EditOutlined from '@mui/icons-material/EditOutlined'
import ReceiptLongOutlined from '@mui/icons-material/ReceiptLongOutlined'
import Link from 'next/link'
import { useState } from 'react'

import {
  Accordion,
  AccordionContent,
  AccordionItem,
  AccordionTrigger,
} from '@/components/ui/accordion'
import { Badge } from '@/components/ui/badge'
import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import type { TransacaoItem } from '../_types'
import { CATEGORIA_LABELS, formatarData, formatarDataHora, formatarValor } from '../_utils'
import { DeleteTransacaoModal } from './delete-transacao-modal'

const GRID_COLUNAS = 'md:grid-cols-[100px_90px_130px_120px_1fr]'

type Props = {
  transacoes: TransacaoItem[]
  me: MeData
}

export function TransacoesLista({ transacoes, me }: Readonly<Props>) {
  const [deletingTransacao, setDeletingTransacao] = useState<TransacaoItem | null>(null)

  const canEdit = hasAuthority(me, Permissions.FINANCEIRO_EDITAR)
  const canDelete = hasAuthority(me, Permissions.FINANCEIRO_DELETAR)

  if (transacoes.length === 0) {
    return (
      <p className="py-8 text-center text-sm text-text-secondary">Nenhuma transação registrada.</p>
    )
  }

  return (
    <>
      <div
        className={`hidden gap-4 px-4 pb-2 text-xs font-medium text-text-secondary md:grid ${GRID_COLUNAS}`}
      >
        <span>Data</span>
        <span>Tipo</span>
        <span>Categoria</span>
        <span>Valor</span>
        <span>Descrição</span>
      </div>

      <Accordion
        type="multiple"
        className="space-y-2"
      >
        {transacoes.map(t => (
          <AccordionItem
            key={t.id}
            value={t.id}
          >
            <div className="flex items-stretch">
              <AccordionTrigger>
                <div
                  className={`flex w-full flex-col gap-1 md:grid md:items-center md:gap-4 ${GRID_COLUNAS}`}
                >
                  <div className="flex items-center justify-between gap-2 md:contents">
                    <span className="text-xs text-text-secondary md:text-sm">
                      {formatarData(t.data)}
                    </span>
                    <Badge
                      label={t.tipo === 'ENTRADA' ? 'Entrada' : 'Saída'}
                      className={`rounded-full ${t.tipo === 'ENTRADA' ? 'bg-success/10 text-success' : 'bg-error/10 text-error'}`}
                    />
                  </div>
                  <div className="flex items-center justify-between gap-2 md:contents">
                    <span className="text-xs text-text-secondary md:text-sm">
                      {CATEGORIA_LABELS[t.categoria]}
                    </span>
                    <span
                      className={`font-medium tabular-nums ${t.tipo === 'ENTRADA' ? 'text-success' : 'text-error'}`}
                    >
                      {t.tipo === 'SAIDA' ? '-' : ''}
                      {formatarValor(t.valor)}
                    </span>
                  </div>
                  <span className="truncate text-sm text-text-primary">{t.descricao}</span>
                </div>
              </AccordionTrigger>

              {(canEdit || canDelete) && (
                <div className="flex items-center gap-1 pr-4">
                  {canEdit && (
                    <Link
                      href={`/financeiro/transacoes/${t.id}/editar`}
                      className="rounded p-1.5 text-text-secondary transition-colors hover:bg-white/10 hover:text-text-primary"
                      title="Editar"
                    >
                      <EditOutlined fontSize="small" />
                    </Link>
                  )}
                  {canDelete && (
                    <button
                      onClick={() => {
                        setDeletingTransacao(t)
                      }}
                      className="rounded p-1.5 text-error transition-colors hover:bg-error/10"
                      title="Excluir"
                    >
                      <DeleteOutlined fontSize="small" />
                    </button>
                  )}
                </div>
              )}
            </div>

            <AccordionContent>
              <p className="mb-3 text-text-primary">{t.descricao}</p>
              <dl className="grid gap-2 sm:grid-cols-2">
                <div>
                  <dt className="text-xs">Comprovante</dt>
                  <dd className="mt-0.5">
                    {t.comprovante_url ? (
                      <a
                        href={t.comprovante_url}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="inline-flex items-center gap-1 text-text-primary hover:underline"
                      >
                        <ReceiptLongOutlined fontSize="small" />
                        Ver comprovante
                      </a>
                    ) : (
                      <span className="text-text-primary">—</span>
                    )}
                  </dd>
                </div>
                <div>
                  <dt className="text-xs">Criado em</dt>
                  <dd className="mt-0.5 text-text-primary">{formatarDataHora(t.created_at)}</dd>
                </div>
                <div>
                  <dt className="text-xs">Última edição em</dt>
                  <dd className="mt-0.5 text-text-primary">{formatarDataHora(t.updated_at)}</dd>
                </div>
              </dl>
            </AccordionContent>
          </AccordionItem>
        ))}
      </Accordion>

      {deletingTransacao && (
        <DeleteTransacaoModal
          id={deletingTransacao.id}
          descricao={deletingTransacao.descricao}
          onClose={() => {
            setDeletingTransacao(null)
          }}
          onSuccess={() => {
            setDeletingTransacao(null)
          }}
        />
      )}
    </>
  )
}
