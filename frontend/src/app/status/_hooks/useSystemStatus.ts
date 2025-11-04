'use client'

import useSWR from 'swr'

import { ClientError, type InternalError } from '@/lib/api/errors'
import { fetcherWrapper } from '@/utils/fetcherWrapper'

import { getSystemStatus } from '../_actions'
import type { SystemStatusResponse } from '../types'

export function useSystemStatus() {
  return useSWR<SystemStatusResponse, InternalError | Error>(
    'system-status',
    () => fetcherWrapper<SystemStatusResponse>(getSystemStatus),
    {
      refreshInterval: 2000, // 2 segundos
      errorRetryInterval: 30000, // 30 segundos
      shouldRetryOnError: error => {
        if (error instanceof ClientError && error.errorCode === 'NETWORK_ERROR') {
          return true
        }
        return false
      },
    }
  )
}
