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
import { formatarMoeda, formatDate } from '@/utils/formatters'

import type { TransacaoItem } from '../_types'
import { formatarDataHora } from '../_utils'
import { ComprovanteLinkDialog } from './comprovante-link-dialog'
import { DeleteTransacaoModal } from './delete-transacao-modal'

const GRID_COLUNAS = 'md:grid-cols-[100px_90px_130px_120px_1fr]'

type Props = {
  transacoes: TransacaoItem[]
  me: MeData
}

export function TransacoesLista({ transacoes, me }: Readonly<Props>) {
  const [deletingTransacao, setDeletingTransacao] = useState<TransacaoItem | null>(null)
  const [comprovanteUrl, setComprovanteUrl] = useState<string | null>(null)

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
              <AccordionTrigger className="min-w-0">
                <div
                  className={`flex w-full min-w-0 flex-col gap-1 md:grid md:items-center md:gap-4 ${GRID_COLUNAS}`}
                >
                  <div className="flex items-center justify-between gap-2 md:contents">
                    <span className="text-xs text-text-secondary md:text-sm">
                      {formatDate(t.data)}
                    </span>
                    <Badge
                      label={t.tipo === 'ENTRADA' ? 'Entrada' : 'Saída'}
                      className={`rounded-full md:justify-self-start ${t.tipo === 'ENTRADA' ? 'bg-success/10 text-success' : 'bg-error/10 text-error'}`}
                    />
                  </div>
                  <div className="flex items-center justify-between gap-2 md:contents">
                    <span className="text-xs text-text-secondary md:text-sm">
                      {t.categoria_nome}
                    </span>
                    <span
                      className={`font-medium tabular-nums ${t.tipo === 'ENTRADA' ? 'text-success' : 'text-error'}`}
                    >
                      {t.tipo === 'SAIDA' ? '-' : ''}
                      {formatarMoeda(t.valor)}
                    </span>
                  </div>
                  <span className="min-w-0 truncate text-sm text-text-primary">{t.descricao}</span>
                </div>
              </AccordionTrigger>

              {(canEdit || canDelete) && (
                <div className="hidden items-center gap-1 pr-4 md:flex">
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

            {(canEdit || canDelete) && (
              <div className="flex gap-2 border-t border-white/10 px-4 py-3 md:hidden">
                {canEdit && (
                  <Link
                    href={`/financeiro/transacoes/${t.id}/editar`}
                    className="flex-1 rounded border border-white/10 py-1.5 text-center text-xs text-text-secondary hover:bg-white/5"
                  >
                    Editar
                  </Link>
                )}
                {canDelete && (
                  <button
                    onClick={() => {
                      setDeletingTransacao(t)
                    }}
                    className="flex-1 rounded border border-error/30 py-1.5 text-xs text-error hover:bg-error/5"
                  >
                    Excluir
                  </button>
                )}
              </div>
            )}

            <AccordionContent>
              <p className="mb-3 text-text-primary">{t.descricao}</p>
              <dl className="space-y-3">
                <div>
                  <dt className="text-xs">Comprovante</dt>
                  <dd className="mt-0.5">
                    {t.comprovante_url ? (
                      <button
                        type="button"
                        onClick={() => {
                          setComprovanteUrl(t.comprovante_url)
                        }}
                        className="inline-flex items-center gap-1 text-text-primary hover:underline"
                      >
                        <ReceiptLongOutlined fontSize="small" />
                        Ver comprovante
                      </button>
                    ) : (
                      <span className="text-text-primary">—</span>
                    )}
                  </dd>
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <dt className="text-xs">Criado em</dt>
                    <dd className="mt-0.5 text-text-primary">{formatarDataHora(t.created_at)}</dd>
                  </div>
                  <div>
                    <dt className="text-xs">Última edição em</dt>
                    <dd className="mt-0.5 text-text-primary">{formatarDataHora(t.updated_at)}</dd>
                  </div>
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

      {comprovanteUrl && (
        <ComprovanteLinkDialog
          url={comprovanteUrl}
          onClose={() => {
            setComprovanteUrl(null)
          }}
        />
      )}
    </>
  )
}
