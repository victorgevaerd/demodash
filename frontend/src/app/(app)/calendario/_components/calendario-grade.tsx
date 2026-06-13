'use client'

import ChecklistOutlined from '@mui/icons-material/ChecklistOutlined'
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
  calcularBarrasSemana,
  diasNoMes,
  ehMultiDia,
  formatarDataLocal,
  offsetPrimeiroDia,
} from '../_utils/calendario-datas'
import { ExcluirEventoDialog } from './excluir-evento-dialog'

/** Altura reservada por lane de barra multi-dia (px). Usado como padding-top nas células. */
const ALTURA_LANE_PX = 20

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
  const canRegistrarPresenca = hasAuthority(me, Permissions.FREQUENCIA_REGISTRAR)

  const offset = offsetPrimeiroDia(ano, mes)
  const totalDias = diasNoMes(ano, mes)

  // Separa eventos multi-dia dos de um único dia
  const eventosMultiDia = eventos.filter(ehMultiDia)
  const eventosPorDia = agruparPorDia(eventos.filter(e => !ehMultiDia(e)))

  const hoje = formatarDataLocal(new Date())

  // Monta as células: offset de vazios + dias 1..totalDias
  const todasCelulas: (number | null)[] = Array.from({ length: offset + totalDias }, (_, i) =>
    i < offset ? null : i - offset + 1
  )

  // Divide em semanas (chunks de 7)
  const semanas: (number | null)[][] = []
  for (let i = 0; i < todasCelulas.length; i += 7) {
    semanas.push(todasCelulas.slice(i, i + 7))
  }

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

      {/* Grade dividida em linhas de semana */}
      <div className="overflow-hidden rounded-lg border border-white/5">
        {semanas.map((semana, semanaIdx) => {
          // Datas locais "YYYY-MM-DD" para cada célula da semana
          const diasDaSemana = semana.map(dia =>
            dia !== null ? formatarDataLocal(new Date(ano, mes, dia)) : ''
          )
          const diasDaSemanaValidos = diasDaSemana.filter(Boolean)

          // Barras multi-dia para esta semana
          const barras = calcularBarrasSemana(diasDaSemanaValidos, eventosMultiDia)
          // Número de lanes ocupadas nesta semana
          const numLanes =
            barras.size > 0 ? Math.max(...Array.from(barras.values()).map(b => b.lane)) + 1 : 0
          const paddingTopCelulas = numLanes * ALTURA_LANE_PX

          return (
            <div
              key={`semana-${String(semanaIdx)}`}
              className="relative grid grid-cols-7 gap-px"
            >
              {/* Barras multi-dia (overlay absoluto) */}
              {Array.from(barras.entries()).map(([eventoId, barra]) => {
                const evento = eventosMultiDia.find(e => e.id === eventoId)
                if (!evento) return null

                const leftPct = (barra.colInicio / 7) * 100
                const widthPct = ((barra.colFim - barra.colInicio + 1) / 7) * 100
                const topPx = barra.lane * ALTURA_LANE_PX

                const roundedL = barra.comecaNaSemana ? 'rounded-l' : ''
                const roundedR = barra.terminaNaSemana ? 'rounded-r' : ''

                return (
                  <div
                    key={eventoId}
                    className={`absolute z-10 flex h-5 items-center overflow-hidden text-xs text-white ${roundedL} ${roundedR} bg-action-primary/80`}
                    style={{
                      left: `${String(leftPct)}%`,
                      width: `${String(widthPct)}%`,
                      top: topPx,
                    }}
                    title={`${TIPO_EVENTO_LABELS[evento.tipo]} — ${evento.titulo}${evento.descricao ? ' · ' + evento.descricao : ''}`}
                  >
                    <span className="truncate px-1.5">
                      {barra.comecaNaSemana ? evento.titulo : `↳ ${evento.titulo}`}
                    </span>
                    {canRegistrarPresenca && (
                      <Link
                        href={`/calendario/${evento.id}/frequencia`}
                        className="ml-auto hidden shrink-0 p-0.5 opacity-70 hover:opacity-100 md:flex"
                        title="Registrar presença"
                        onClick={e => {
                          e.stopPropagation()
                        }}
                      >
                        <ChecklistOutlined sx={{ fontSize: 12 }} />
                      </Link>
                    )}
                    {canEdit && (
                      <Link
                        href={`/calendario/${evento.id}/editar`}
                        className={`${canRegistrarPresenca ? '' : 'ml-auto'} hidden shrink-0 p-0.5 opacity-70 hover:opacity-100 md:flex`}
                        title="Editar"
                        onClick={e => {
                          e.stopPropagation()
                        }}
                      >
                        <EditOutlined sx={{ fontSize: 12 }} />
                      </Link>
                    )}
                    {canDelete && (
                      <button
                        onClick={e => {
                          e.stopPropagation()
                          setExcluindo(evento)
                        }}
                        className="hidden shrink-0 p-0.5 opacity-70 hover:opacity-100 md:flex"
                        title="Excluir"
                      >
                        <DeleteOutlined sx={{ fontSize: 12 }} />
                      </button>
                    )}
                  </div>
                )
              })}

              {/* Células de dia */}
              {semana.map((dia, celIdx) => {
                if (dia === null) {
                  return (
                    <div
                      key={`vazio-${String(semanaIdx)}-${String(celIdx)}`}
                      className="min-h-[80px] bg-background/40 p-1 md:min-h-[100px]"
                      style={{ paddingTop: paddingTopCelulas + 4 }}
                    />
                  )
                }

                const chave = formatarDataLocal(new Date(ano, mes, dia))
                const eventosNoDia = eventosPorDia.get(chave) ?? []
                const eHoje = chave === hoje

                return (
                  <div
                    key={chave}
                    className={`min-h-[80px] bg-surface p-1 md:min-h-[100px] ${eHoje ? 'ring-1 ring-inset ring-action-primary/50' : ''}`}
                    style={{ paddingTop: paddingTopCelulas + 4 }}
                  >
                    <span
                      className={`mb-1 flex h-6 w-6 items-center justify-center rounded-full text-xs font-medium ${
                        eHoje ? 'bg-action-primary text-white' : 'text-text-secondary'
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
                              className={`min-w-0 flex-1 truncate rounded px-1 py-0.5 text-xs hover:opacity-80 ${
                                evento.dia_inteiro
                                  ? 'bg-action-primary/30 font-medium text-action-primary'
                                  : 'text-action-primary hover:bg-action-primary/10'
                              }`}
                              title={`${TIPO_EVENTO_LABELS[evento.tipo]} — ${evento.titulo}${evento.descricao ? ' · ' + evento.descricao : ''}`}
                            >
                              {evento.titulo}
                            </Link>
                          ) : (
                            <span
                              className={`min-w-0 flex-1 truncate rounded px-1 py-0.5 text-xs ${
                                evento.dia_inteiro
                                  ? 'bg-action-primary/30 font-medium text-action-primary'
                                  : 'text-text-secondary'
                              }`}
                              title={`${TIPO_EVENTO_LABELS[evento.tipo]} — ${evento.titulo}${evento.descricao ? ' · ' + evento.descricao : ''}`}
                            >
                              {evento.titulo}
                            </span>
                          )}
                          {canRegistrarPresenca && (
                            <Link
                              href={`/calendario/${evento.id}/frequencia`}
                              className="hidden shrink-0 rounded p-1 text-text-secondary opacity-60 transition-opacity hover:text-text-primary hover:opacity-100 md:inline-flex"
                              title="Registrar presença"
                            >
                              <ChecklistOutlined sx={{ fontSize: 14 }} />
                            </Link>
                          )}
                          {canEdit && (
                            <Link
                              href={`/calendario/${evento.id}/editar`}
                              className="hidden shrink-0 rounded p-1 text-text-secondary opacity-60 transition-opacity hover:text-text-primary hover:opacity-100 md:inline-flex"
                              title="Editar"
                            >
                              <EditOutlined sx={{ fontSize: 14 }} />
                            </Link>
                          )}
                          {canDelete && (
                            <button
                              onClick={() => {
                                setExcluindo(evento)
                              }}
                              className="hidden shrink-0 rounded p-1 text-error opacity-60 transition-opacity hover:bg-error/10 hover:opacity-100 md:inline-flex"
                              title="Excluir"
                            >
                              <DeleteOutlined sx={{ fontSize: 14 }} />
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
