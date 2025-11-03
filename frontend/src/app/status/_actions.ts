'use server'

import { env } from 'env.mts'

import type { SystemStatusResponse } from './types'

export async function getSystemStatus(): Promise<SystemStatusResponse> {
  const endpoint = '/v1/health/status'
  const response = await fetch(`${env.SERVER_API_URL}${endpoint}`)
  if (!response.ok) throw new Error('Falha no fetch')

  const data = (await response.json()) as SystemStatusResponse
  return data
}
