'use client'

import useSWR, { mutate } from 'swr'

import type { InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { listarTotaisPorCategoria } from '../_actions'
import type { TipoTransacao, TotalPorCategoriaItem } from '../_types'

type TotaisCategoriaKey = readonly ['totais-categoria', TipoTransacao, string]

async function fetchTotaisCategoria([, tipo, mes]: TotaisCategoriaKey): Promise<
  TotalPorCategoriaItem[]
> {
  return fetcherWrapper(() => listarTotaisPorCategoria(tipo, mes))
}

export function useTotaisCategoria(tipo: TipoTransacao, mes: string) {
  const key: TotaisCategoriaKey = ['totais-categoria', tipo, mes]
  const { data, error, isLoading } = useSWR<TotalPorCategoriaItem[], InternalError | Error>(
    key,
    fetchTotaisCategoria
  )
  return {
    totais: data ?? [],
    error,
    isLoading,
    mutate: () => mutate(key),
  }
}
