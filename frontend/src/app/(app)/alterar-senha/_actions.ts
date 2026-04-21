'use server'

import { env } from 'env.mts'
import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import { ApiError, ClientError } from '@/lib/api/errors'
import { type ErrorResponse, isApiErrorResponse } from '@/lib/api/types'

export type AlterarSenhaState = ErrorResponse | null

export async function alterarSenha(
  _prevState: AlterarSenhaState,
  formData: FormData
): Promise<AlterarSenhaState> {
  const senhaAtual = formData.get('senhaAtual') as string
  const senhaNova = formData.get('senhaNova') as string
  const from = formData.get('from') as string | null

  const cookieStore = await cookies()
  const sessionToken = cookieStore.get('session')?.value

  if (!sessionToken) {
    redirect('/api/sessao/limpar?para=/login')
  }

  let response: Response
  try {
    response = await fetch(`${env.SERVER_API_URL}/v1/auth/alterar-senha`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        Cookie: `SESSION=${sessionToken}`,
      },
      body: JSON.stringify({ senha_atual: senhaAtual, senha_nova: senhaNova }),
    })
  } catch (err) {
    return new ClientError(
      'NETWORK_ERROR',
      err instanceof Error ? err.message : 'Erro de rede',
      'Não foi possível conectar ao servidor. Verifique sua conexão.'
    ).toJSON()
  }

  if (response.status === 401) {
    redirect('/api/sessao/limpar?para=/login')
  }

  if (response.status === 429) {
    const retryAfter = response.headers.get('Retry-After') ?? '60'
    return new ApiError(
      'TOO_MANY_REQUESTS',
      'Limite de tentativas excedido.',
      429,
      `Muitas tentativas. Aguarde ${retryAfter} segundos antes de tentar novamente.`
    ).toJSON()
  }

  if (!response.ok) {
    let responseBody: unknown
    try {
      responseBody = await response.json()
    } catch {
      return new ApiError(
        'UNKNOWN_API_ERROR',
        'O servidor retornou uma resposta inesperada.',
        response.status,
        'Erro inesperado ao alterar senha. Tente novamente.'
      ).toJSON()
    }

    if (isApiErrorResponse(responseBody)) {
      if (
        responseBody.error_code === 'BUSINESS_RULE_VIOLATION' ||
        responseBody.error_code === 'INVALID_CREDENTIALS'
      ) {
        return new ApiError(
          responseBody.error_code,
          responseBody.message,
          responseBody.status_code,
          responseBody.user_action,
          { senhaAtual: 'Senha atual incorreta.' }
        ).toJSON()
      }

      const fieldErrors = responseBody.details?.reduce(
        (acc, { field, message }) => {
          acc[field] = message
          return acc
        },
        {} as Record<string, string>
      )
      return new ApiError(
        responseBody.error_code,
        responseBody.message,
        responseBody.status_code,
        responseBody.user_action,
        fieldErrors
      ).toJSON()
    }

    return new ApiError(
      'UNKNOWN_API_ERROR',
      `API retornou ${response.status.toString()} com formato inesperado.`,
      response.status,
      'O servidor retornou um erro inesperado.'
    ).toJSON()
  }

  // 204 No Content — senha alterada com sucesso.
  // O backend rotacionou a sessão: lê o novo SESSION e atualiza o cookie 'session'
  // do Next.js para evitar que chamadas seguintes usem um session id invalidado.
  const setCookies =
    typeof response.headers.getSetCookie === 'function'
      ? response.headers.getSetCookie()
      : [response.headers.get('set-cookie') ?? '']
  const sessionEntry = setCookies.find(c => c.startsWith('SESSION='))
  const newSessionValue = sessionEntry?.split(';')[0]?.slice('SESSION='.length)
  if (newSessionValue) {
    cookieStore.set('session', newSessionValue, {
      httpOnly: true,
      secure: process.env.NODE_ENV === 'production',
      maxAge: 60 * 60 * 2,
      path: '/',
    })
  }

  cookieStore.delete('deve-alterar-senha')
  const safeFrom =
    typeof from === 'string' && from.startsWith('/') && !from.startsWith('//') ? from : '/'
  redirect(safeFrom)
}
