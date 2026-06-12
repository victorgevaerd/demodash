'use client'

import useSWR, { mutate } from 'swr'

import type { InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { consultarSerieTemporal } from '../_actions'
import type { Granularidade, PontoSerieItem, TipoTransacao } from '../_types'

type SerieTemporalKey = readonly ['serie-temporal', TipoTransacao, Granularidade, string, string]

async function fetchSerieTemporal([, tipo, granularidade, inicio, fim]: SerieTemporalKey): Promise<
  PontoSerieItem[]
> {
  return fetcherWrapper(() => consultarSerieTemporal(tipo, granularidade, inicio, fim))
}

export function useSerieTemporal(
  tipo: TipoTransacao,
  granularidade: Granularidade,
  inicio: string,
  fim: string
) {
  const key: SerieTemporalKey = ['serie-temporal', tipo, granularidade, inicio, fim]
  const { data, error, isLoading } = useSWR<PontoSerieItem[], InternalError | Error>(
    key,
    fetchSerieTemporal
  )
  return {
    pontos: data ?? [],
    error,
    isLoading,
    mutate: () => mutate(key),
  }
}
