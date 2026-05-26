'use client'

import useSWR from 'swr'

import type { InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { listarUsuarios } from '../_actions'
import type { PageResponse, UsuarioItem } from '../_types'

type UsuariosKey = readonly ['usuarios', number, number, boolean]

async function fetchUsuariosPage([, page, size, incluirInativos]: UsuariosKey): Promise<
  PageResponse<UsuarioItem>
> {
  return fetcherWrapper(() => listarUsuarios(page, size, incluirInativos))
}

export function useUsuarios(page = 0, size = 20, incluirInativos = false) {
  const key: UsuariosKey = ['usuarios', page, size, incluirInativos]
  const { data, error, isLoading, mutate } = useSWR<
    PageResponse<UsuarioItem>,
    InternalError | Error
  >(key, fetchUsuariosPage)
  return {
    usuarios: data?.content ?? [],
    totalPages: data?.total_pages ?? 0,
    totalElements: data?.total_elements ?? 0,
    error,
    isLoading,
    mutate,
  }
}
