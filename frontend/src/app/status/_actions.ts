'use server'

import { serverFetch } from '@/lib/api/server-fetch'
import { type ServerActionResponse } from '@/lib/api/types'

import type { SystemStatusResponse } from './types'

export async function getSystemStatus(): Promise<ServerActionResponse<SystemStatusResponse>> {
  return serverFetch<SystemStatusResponse>({ method: 'GET', path: '/v1/health/status' })
}
