'use client'

import ChecklistOutlined from '@mui/icons-material/ChecklistOutlined'
import DeleteOutlined from '@mui/icons-material/DeleteOutlined'
import EditOutlined from '@mui/icons-material/EditOutlined'
import Link from 'next/link'
import { useState } from 'react'

import { Badge } from '@/components/ui/badge'
import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'
import { formatDateTime } from '@/utils/formatters'

import type { EventoItem } from '../_types'
import { TIPO_EVENTO_LABELS } from '../_types'
import { agruparPorDia } from '../_utils/calendario-datas'
import { ExcluirEventoDialog } from './excluir-evento-dialog'

type Props = {
  eventos: EventoItem[]
  me: MeData
  onMutate: () => void
}

export function EventosAgenda({ eventos, me, onMutate }: Readonly<Props>) {
  const [excluindo, setExcluindo] = useState<EventoItem | null>(null)

  const canEdit = hasAuthority(me, Permissions.CALENDARIO_EDITAR)
  const canDelete = hasAuthority(me, Permissions.CALENDARIO_DELETAR)
  const canRegistrarPresenca = hasAuthority(me, Permissions.FREQUENCIA_REGISTRAR)

  if (eventos.length === 0) {
    return (
      <div className="py-12 text-center text-text-secondary">
        <p className="text-sm">Nenhum evento neste mês.</p>
      </div>
    )
  }

  const eventosPorDia = agruparPorDia(eventos)
  // Ordenar as chaves de dia
  const diasOrdenados = Array.from(eventosPorDia.keys()).sort()

  return (
    <>
      <div className="space-y-6">
        {diasOrdenados.map(chave => {
          const [ano, mes, dia] = chave.split('-').map(Number)
          const dataLabel = new Date(ano, mes - 1, dia).toLocaleDateString('pt-BR', {
            weekday: 'long',
            day: 'numeric',
            month: 'long',
          })
          const eventosNoDia = eventosPorDia.get(chave) ?? []

          return (
            <div key={chave}>
              <h3 className="mb-2 text-sm font-semibold capitalize text-text-secondary">
                {dataLabel}
              </h3>
              <div className="space-y-2">
                {eventosNoDia.map(evento => (
                  <div
                    key={evento.id}
                    className="flex items-start gap-3 rounded-lg border border-white/5 bg-surface p-3"
                  >
                    <div className="min-w-0 flex-1">
                      <div className="flex items-center gap-2">
                        <Badge
                          label={TIPO_EVENTO_LABELS[evento.tipo]}
                          className="rounded bg-action-primary/20 text-action-primary"
                        />
                        {evento.dia_inteiro && (
                          <span className="rounded bg-action-primary/20 px-1.5 py-0.5 text-xs text-action-primary">
                            Dia todo
                          </span>
                        )}
                        <p className="truncate text-sm font-medium text-text-primary">
                          {evento.titulo}
                        </p>
                      </div>
                      <p className="mt-1 text-xs text-text-secondary">
                        {evento.dia_inteiro ? 'Dia inteiro' : formatDateTime(evento.data_inicio)}
                        {evento.data_fim && !evento.dia_inteiro && (
                          <> &rarr; {formatDateTime(evento.data_fim)}</>
                        )}
                      </p>
                      {evento.local && (
                        <p className="mt-0.5 text-xs text-text-secondary">{evento.local}</p>
                      )}
                      {evento.descricao && (
                        <p className="mt-0.5 line-clamp-2 text-xs text-text-secondary">
                          {evento.descricao}
                        </p>
                      )}
                    </div>
                    <div className="flex shrink-0 gap-1">
                      {canRegistrarPresenca && (
                        <Link
                          href={`/calendario/${evento.id}/frequencia`}
                          className="rounded p-1.5 text-text-secondary transition-colors hover:bg-white/10 hover:text-text-primary"
                          title="Registrar presença"
                        >
                          <ChecklistOutlined fontSize="small" />
                        </Link>
                      )}
                      {canEdit && (
                        <Link
                          href={`/calendario/${evento.id}/editar`}
                          className="rounded p-1.5 text-text-secondary transition-colors hover:bg-white/10 hover:text-text-primary"
                          title="Editar"
                        >
                          <EditOutlined fontSize="small" />
                        </Link>
                      )}
                      {canDelete && (
                        <button
                          onClick={() => {
                            setExcluindo(evento)
                          }}
                          className="rounded p-1.5 text-error transition-colors hover:bg-error/10"
                          title="Excluir"
                        >
                          <DeleteOutlined fontSize="small" />
                        </button>
                      )}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )
        })}
      </div>

      {excluindo && (
        <ExcluirEventoDialog
          eventoId={excluindo.id}
          eventoTitulo={excluindo.titulo}
          onClose={() => {
            setExcluindo(null)
          }}
          onSuccess={() => {
            setExcluindo(null)
            onMutate()
          }}
        />
      )}
    </>
  )
}
