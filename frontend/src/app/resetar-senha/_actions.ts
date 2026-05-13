'use server'

import { serverFetch } from '@/lib/api/server-fetch'

export async function resetarSenha(token: string, senhaNova: string) {
  return serverFetch<undefined>({
    method: 'POST',
    path: '/v1/auth/resetar-senha',
    body: { token, senha_nova: senhaNova },
  })
}
