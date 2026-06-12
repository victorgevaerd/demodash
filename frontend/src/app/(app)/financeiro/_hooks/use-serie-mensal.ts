'use client'

import useSWR, { mutate } from 'swr'

import type { InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { consultarSerieMensal } from '../_actions'
import type { TotalMensalItem } from '../_types'

type SerieMensalKey = readonly ['serie-mensal', string, string]

async function fetchSerieMensal([, inicio, fim]: SerieMensalKey): Promise<TotalMensalItem[]> {
  return fetcherWrapper(() => consultarSerieMensal(inicio, fim))
}

export function useSerieMensal(inicio: string, fim: string) {
  const key: SerieMensalKey = ['serie-mensal', inicio, fim]
  const { data, error, isLoading } = useSWR<TotalMensalItem[], InternalError | Error>(
    key,
    fetchSerieMensal
  )
  return {
    totais: data ?? [],
    error,
    isLoading,
    mutate: () => mutate(key),
  }
}
