'use client'

import useSWR, { mutate } from 'swr'

import type { InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { buscarRole, listarRoles } from '../_actions'
import type { PageResponse, RoleItem } from '../_types'

type RolesKey = readonly ['roles', number, number]
type RoleKey = readonly ['role', string]

async function fetchRolesPage([, page, size]: RolesKey): Promise<PageResponse<RoleItem>> {
  return fetcherWrapper(() => listarRoles(page, size))
}

async function fetchRole([, id]: RoleKey): Promise<RoleItem> {
  return fetcherWrapper(() => buscarRole(id))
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

export function useRole(id: string) {
  const key: RoleKey = ['role', id]
  const { data, error, isLoading } = useSWR<RoleItem, InternalError | Error>(key, fetchRole)
  return { role: data, error, isLoading }
}
