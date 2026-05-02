'use client'

import useSWR, { mutate } from 'swr'

import type { PageResponse, RoleItem } from '../_types'

async function fetchRolesPage(url: string): Promise<PageResponse<RoleItem>> {
  const res = await fetch(url, { credentials: 'include' })
  if (!res.ok) throw new Error('Falha ao carregar perfis')
  return res.json() as Promise<PageResponse<RoleItem>>
}

async function fetchRole(url: string): Promise<RoleItem> {
  const res = await fetch(url, { credentials: 'include' })
  if (!res.ok) throw new Error('Perfil não encontrado')
  return res.json() as Promise<RoleItem>
}

export function useRoles(page = 0, size = 20) {
  const url = `/api/v1/roles?page=${String(page)}&size=${String(size)}&sort=nome,asc`
  const { data, error, isLoading } = useSWR<PageResponse<RoleItem>, Error>(url, fetchRolesPage)
  return {
    roles: data?.content ?? [],
    totalPages: data?.total_pages ?? 0,
    totalElements: data?.total_elements ?? 0,
    error,
    isLoading,
    mutate: () => mutate(url),
  }
}

export function useRole(id: string) {
  const url = `/api/v1/roles/${id}`
  const { data, error, isLoading } = useSWR<RoleItem, Error>(url, fetchRole)
  return { role: data, error, isLoading }
}
