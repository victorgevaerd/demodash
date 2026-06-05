'use client'

import DeleteOutlined from '@mui/icons-material/DeleteOutlined'
import EditOutlined from '@mui/icons-material/EditOutlined'
import Link from 'next/link'
import { useState } from 'react'

import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import type { EventoItem } from '../_types'
import { TIPO_EVENTO_LABELS } from '../_types'
import {
  agruparPorDia,
  CABECALHO_SEMANA,
  chaveDiaLocal,
  diasNoMes,
  formatarDataLocal,
  offsetPrimeiroDia,
} from '../_utils/calendario-datas'
import { ExcluirEventoDialog } from './excluir-evento-dialog'

type Props = {
  ano: number
  mes: number
  eventos: EventoItem[]
  me: MeData
  onMutate: () => void
}

export function CalendarioGrade({ ano, mes, eventos, me, onMutate }: Readonly<Props>) {
  const [excluindo, setExcluindo] = useState<EventoItem | null>(null)

  const canEdit = hasAuthority(me, Permissions.CALENDARIO_EDITAR)
  const canDelete = hasAuthority(me, Permissions.CALENDARIO_DELETAR)

  const offset = offsetPrimeiroDia(ano, mes)
  const totalDias = diasNoMes(ano, mes)
  const eventosPorDia = agruparPorDia(eventos)

  // Células da grade: offset vazios + dias do mês
  const celulas = Array.from({ length: offset + totalDias }, (_, i) => {
    if (i < offset) return null
    return i - offset + 1
  })

  const hoje = formatarDataLocal(new Date())

  return (
    <>
      {/* Cabeçalho dos dias da semana */}
      <div className="mb-1 grid grid-cols-7 gap-px">
        {CABECALHO_SEMANA.map(dia => (
          <div
            key={dia}
            className="py-2 text-center text-xs font-medium uppercase text-text-secondary"
          >
            {dia}
          </div>
        ))}
      </div>

      {/* Grade de dias */}
      <div className="grid grid-cols-7 gap-px overflow-hidden rounded-lg border border-white/5">
        {celulas.map((dia, idx) => {
          if (dia === null) {
            return (
              <div
                key={`vazio-${String(idx)}`}
                className="min-h-[80px] bg-background/40 p-1 md:min-h-[100px]"
              />
            )
          }

          const chave = formatarDataLocal(new Date(ano, mes, dia))
          const eventosNoDia = eventosPorDia.get(chave) ?? []
          const eHoje = chave === hoje

          return (
            <div
              key={chave}
              className={`min-h-[80px] bg-surface p-1 md:min-h-[100px] ${eHoje ? 'ring-1 ring-inset ring-brand-primary/50' : ''}`}
            >
              <span
                className={`mb-1 flex h-6 w-6 items-center justify-center rounded-full text-xs font-medium ${
                  eHoje ? 'bg-brand-primary text-white' : 'text-text-secondary'
                }`}
              >
                {dia}
              </span>
              <div className="space-y-0.5">
                {eventosNoDia.slice(0, 3).map(evento => (
                  <div
                    key={evento.id}
                    className="group flex items-center gap-1"
                  >
                    {canEdit ? (
                      <Link
                        href={`/calendario/${evento.id}/editar`}
                        className="min-w-0 flex-1 truncate rounded px-1 py-0.5 text-xs text-brand-primary hover:bg-brand-primary/10"
                        title={`${TIPO_EVENTO_LABELS[evento.tipo]} — ${evento.titulo}`}
                      >
                        {evento.titulo}
                      </Link>
                    ) : (
                      <span
                        className="min-w-0 flex-1 truncate rounded px-1 py-0.5 text-xs text-text-secondary"
                        title={`${TIPO_EVENTO_LABELS[evento.tipo]} — ${evento.titulo}`}
                      >
                        {evento.titulo}
                      </span>
                    )}
                    {canEdit && (
                      <Link
                        href={`/calendario/${evento.id}/editar`}
                        className="hidden shrink-0 rounded p-0.5 text-text-secondary opacity-0 transition-opacity hover:text-text-primary group-hover:opacity-100 md:block"
                        title="Editar"
                      >
                        <EditOutlined sx={{ fontSize: 12 }} />
                      </Link>
                    )}
                    {canDelete && (
                      <button
                        onClick={() => {
                          setExcluindo(evento)
                        }}
                        className="hidden shrink-0 rounded p-0.5 text-error opacity-0 transition-opacity hover:bg-error/10 group-hover:opacity-100 md:block"
                        title="Excluir"
                      >
                        <DeleteOutlined sx={{ fontSize: 12 }} />
                      </button>
                    )}
                  </div>
                ))}
                {eventosNoDia.length > 3 && (
                  <p className="px-1 text-xs text-text-secondary">
                    +{eventosNoDia.length - 3} mais
                  </p>
                )}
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

/** Obtém a chave de dia local de um evento — exposto para teste via chaveDiaLocal */
export { chaveDiaLocal }
