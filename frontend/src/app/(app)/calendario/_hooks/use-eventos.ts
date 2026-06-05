'use client'

import useSWR, { mutate } from 'swr'

import type { InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { listarEventos } from '../_actions'
import type { EventoItem, PageResponse, TipoEvento } from '../_types'

type EventosKey = readonly [
  'eventos',
  string | undefined,
  string | undefined,
  TipoEvento | undefined,
  number,
]

async function fetchEventosPage([, de, ate, tipo, page]: EventosKey): Promise<
  PageResponse<EventoItem>
> {
  return fetcherWrapper(() => listarEventos(de, ate, tipo, page))
}

export function useEventos(de?: string, ate?: string, tipo?: TipoEvento, page = 0) {
  const key: EventosKey = ['eventos', de, ate, tipo, page]
  const { data, error, isLoading } = useSWR<PageResponse<EventoItem>, InternalError | Error>(
    key,
    fetchEventosPage
  )
  return {
    eventos: data?.content ?? [],
    totalPages: data?.total_pages ?? 0,
    totalElements: data?.total_elements ?? 0,
    error,
    isLoading,
    mutate: () => mutate(key),
  }
}
