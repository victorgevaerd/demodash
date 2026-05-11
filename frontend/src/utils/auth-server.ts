import { serverFetch } from '@/lib/api/server-fetch'

import type { MeData } from './auth'

export async function getMeFromSession(): Promise<MeData | null> {
  const result = await serverFetch<MeData>({ method: 'GET', path: '/v1/me' })
  return result.success ? result.data : null
}
