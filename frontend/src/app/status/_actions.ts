'use server'

import { fetcher } from '@/lib/api/controller'
import { type ServerActionResponse } from '@/lib/api/types'

import type { SystemStatusResponse } from './types'

export async function getSystemStatus(): Promise<ServerActionResponse<SystemStatusResponse>> {
  const endpoint = '/v1/health/status'
  return fetcher<SystemStatusResponse>(endpoint)
}
