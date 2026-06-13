'use client'

import useSWR from 'swr'

import type { InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { listarCategorias } from '../_actions'
import type { CategoriaItem, TipoTransacao } from '../_types'

type CategoriasKey = readonly ['categorias', TipoTransacao]

async function fetchCategorias([, tipo]: CategoriasKey): Promise<CategoriaItem[]> {
  return fetcherWrapper(() => listarCategorias(tipo))
}

export function useCategorias(tipo: TipoTransacao) {
  const key: CategoriasKey = ['categorias', tipo]
  const { data, error, isLoading, mutate } = useSWR<CategoriaItem[], InternalError | Error>(
    key,
    fetchCategorias
  )
  return {
    categorias: data ?? [],
    error,
    isLoading,
    mutate,
  }
}
