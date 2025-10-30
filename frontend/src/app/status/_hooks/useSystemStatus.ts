'use client'

import useSWR from 'swr'

import { getSystemStatus } from '../_actions'
import type { SystemStatusResponse } from '../types'

export function useSystemStatus() {
  const { data, error, isLoading } = useSWR<SystemStatusResponse, Error>(
    'system-status',
    getSystemStatus,
    {
      refreshInterval: 2000, // 2 segundos
      shouldRetryOnError: false,
    }
  )

  return {
    statusData: data,
    error,
    isLoading,
  }
}
