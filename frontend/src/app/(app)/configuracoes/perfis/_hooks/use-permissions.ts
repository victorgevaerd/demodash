'use client'

import useSWR from 'swr'

import type { PermissionItem } from '../_types'

async function fetchPermissions(): Promise<PermissionItem[]> {
  const res = await fetch('/api/v1/permissions', { credentials: 'include' })
  if (!res.ok) throw new Error('Falha ao carregar permissões')
  return res.json() as Promise<PermissionItem[]>
}

export function usePermissions() {
  const { data, error, isLoading } = useSWR<PermissionItem[], Error>(
    '/api/v1/permissions',
    fetchPermissions
  )
  return { permissions: data ?? [], error, isLoading }
}
