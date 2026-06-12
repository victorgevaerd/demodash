'use server'

import { revalidatePath } from 'next/cache'

import { serverFetch } from '@/lib/api/server-fetch'

import type { EventoItem, EventoPayload, MembroResumo, PageResponse, TipoEvento } from './_types'

// Backend usa Jackson com PropertyNamingStrategies.SNAKE_CASE —
// campos camelCase do payload precisam virar snake_case na wire.
function toEventoApiPayload(payload: EventoPayload) {
  return {
    titulo: payload.titulo,
    descricao: payload.descricao,
    tipo: payload.tipo,
    data_inicio: payload.dataInicio,
    data_fim: payload.dataFim,
    dia_inteiro: payload.diaInteiro,
    local: payload.local,
    gestao_id: payload.gestaoId,
    participantes_ids: payload.participantesIds,
  }
}

export async function listarMembros() {
  return serverFetch<MembroResumo[]>({
    method: 'GET',
    path: '/v1/membros',
  })
}

function buildQueryString(params: Record<string, string | number | undefined | null>) {
  const entries = Object.entries(params).filter(
    ([, v]) => v !== undefined && v !== null && v !== ''
  )
  if (entries.length === 0) return ''
  return '?' + entries.map(([k, v]) => `${k}=${encodeURIComponent(String(v))}`).join('&')
}

export async function listarEventos(
  de?: string,
  ate?: string,
  tipo?: TipoEvento,
  page = 0,
  size = 100
) {
  const qs = buildQueryString({ de, ate, tipo, page, size, sort: 'dataInicio,asc' })
  return serverFetch<PageResponse<EventoItem>>({
    method: 'GET',
    path: `/v1/calendario/eventos${qs}`,
  })
}

export async function buscarEvento(id: string) {
  return serverFetch<EventoItem>({
    method: 'GET',
    path: `/v1/calendario/eventos/${id}`,
  })
}

export async function criarEvento(payload: EventoPayload) {
  const result = await serverFetch<EventoItem>({
    method: 'POST',
    path: '/v1/calendario/eventos',
    body: toEventoApiPayload(payload),
  })
  if (result.success) revalidatePath('/calendario')
  return result
}

export async function editarEvento(id: string, payload: EventoPayload) {
  const result = await serverFetch<EventoItem>({
    method: 'PUT',
    path: `/v1/calendario/eventos/${id}`,
    body: toEventoApiPayload(payload),
  })
  if (result.success) revalidatePath('/calendario')
  return result
}

export async function excluirEvento(id: string) {
  const result = await serverFetch<undefined>({
    method: 'DELETE',
    path: `/v1/calendario/eventos/${id}`,
  })
  if (result.success) revalidatePath('/calendario')
  return result
}
