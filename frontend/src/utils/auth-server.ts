import { redirect } from 'next/navigation'
import { cache } from 'react'

import { serverFetch } from '@/lib/api/server-fetch'
import { rehydrateError } from '@/utils/errors'

import type { MeData } from './auth'

// cache() garante 1 execução/fetch por request, mesmo chamado em layout + página.
export const requireMe = cache(async (): Promise<MeData> => {
  const result = await serverFetch<MeData>({ method: 'GET', path: '/v1/me' })
  if (result.success) return result.data
  // Só 401 = sessão inválida → limpa o cookie stale e vai para /login (quebra o loop).
  if (result.error.status_code === 401) {
    redirect('/api/sessao/limpar?para=/login')
  }
  // 500, NETWORK_ERROR, BD fora do ar etc. → não limpa sessão; error boundary trata.
  throw rehydrateError(result.error)
})
