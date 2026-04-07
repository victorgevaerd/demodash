'use server'

import { env } from 'env.mts'
import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import { ApiError, ClientError } from '@/lib/api/errors'
import { type ErrorResponse, isApiErrorResponse } from '@/lib/api/types'

export async function authenticate(
  prevState: ErrorResponse | null,
  formData: FormData
): Promise<ErrorResponse> {
  const email = formData.get('login') as string
  const password = formData.get('password') as string

  let response: Response
  try {
    response = await fetch(`${env.SERVER_API_URL}/v1/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: email, password }),
    })
  } catch (err) {
    return new ClientError(
      'NETWORK_ERROR',
      err instanceof Error ? err.message : 'Erro de rede',
      'Não foi possível conectar ao servidor. Verifique sua conexão.'
    ).toJSON()
  }

  if (!response.ok) {
    let responseBody: unknown
    try {
      responseBody = await response.json()
    } catch {
      return new ClientError(
        'PARSING_ERROR',
        'O servidor retornou uma resposta não-JSON.',
        'O servidor retornou uma resposta inesperada.'
      ).toJSON()
    }

    if (isApiErrorResponse(responseBody)) {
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
        fieldErrors,
        { cause: responseBody }
      ).toJSON()
    }

    return new ApiError(
      'UNKNOWN_API_ERROR',
      `API retornou ${response.status.toString()} com formato inesperado.`,
      response.status,
      'O servidor retornou um erro inesperado.'
    ).toJSON()
  }

  const setCookieHeader = response.headers.get('set-cookie') ?? ''
  const sessionPart = setCookieHeader.split(';')[0] // "SESSION=<valor>"
  const sessionValue = sessionPart.split('=').slice(1).join('=')

  const cookieStore = await cookies()
  cookieStore.set('session', sessionValue, {
    httpOnly: true,
    secure: process.env.NODE_ENV === 'production',
    maxAge: 60 * 60 * 2, // 2 horas
    path: '/',
  })

  const from = formData.get('from')
  const destination =
    typeof from === 'string' && from.startsWith('/') && !from.startsWith('//') ? from : '/'
  redirect(destination)
}

export async function logout() {
  const cookieStore = await cookies()
  const sessionCookie = cookieStore.get('session')

  if (sessionCookie?.value) {
    try {
      await fetch(`${env.SERVER_API_URL}/v1/auth/logout`, {
        method: 'POST',
        headers: { Cookie: `SESSION=${sessionCookie.value}` },
      })
    } catch {
      // Ignora erros de rede no logout; prossegue com limpeza local do cookie
    }
  }

  cookieStore.delete('session')
  redirect('/login')
}
