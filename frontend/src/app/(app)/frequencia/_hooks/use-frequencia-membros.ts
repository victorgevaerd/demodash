'use client'

import useSWR from 'swr'

import type { InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { listarFrequenciaMembros } from '../_actions'
import type { PageResponse, ResumoFrequenciaMembro } from '../_types'

type FrequenciaKey = readonly ['frequencia-membros', number, number]

async function fetchPage([, page, size]: FrequenciaKey): Promise<
  PageResponse<ResumoFrequenciaMembro>
> {
  return fetcherWrapper(() => listarFrequenciaMembros(page, size))
}

export function useFrequenciaMembros(page = 0, size = 20) {
  const key: FrequenciaKey = ['frequencia-membros', page, size]
  const { data, error, isLoading, mutate } = useSWR<
    PageResponse<ResumoFrequenciaMembro>,
    InternalError | Error
  >(key, fetchPage)
  return {
    membros: data?.content ?? [],
    totalPages: data?.total_pages ?? 0,
    totalElements: data?.total_elements ?? 0,
    error,
    isLoading,
    mutate,
  }
}
