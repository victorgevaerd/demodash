'use client'

import useSWR, { mutate } from 'swr'

import type { InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { listarRoles } from '../_actions'
import type { PageResponse, RoleItem } from '../_types'

type RolesKey = readonly ['roles', number, number]

async function fetchRolesPage([, page, size]: RolesKey): Promise<PageResponse<RoleItem>> {
  return fetcherWrapper(() => listarRoles(page, size))
}

export function useRoles(page = 0, size = 20) {
  const key: RolesKey = ['roles', page, size]
  const { data, error, isLoading } = useSWR<PageResponse<RoleItem>, InternalError | Error>(
    key,
    fetchRolesPage
  )
  return {
    roles: data?.content ?? [],
    totalPages: data?.total_pages ?? 0,
    totalElements: data?.total_elements ?? 0,
    error,
    isLoading,
    mutate: () => mutate(key),
  }
}
