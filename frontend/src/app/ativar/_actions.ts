'use server'

import { serverFetch } from '@/lib/api/server-fetch'

export async function ativarConta(token: string, senha: string) {
  return serverFetch<undefined>({
    method: 'POST',
    path: '/v1/auth/ativar-conta',
    body: { token, senha },
  })
}
