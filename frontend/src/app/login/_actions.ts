'use server'

import { env } from 'env.mts'
import { cookies } from 'next/headers'
import { redirect } from 'next/navigation'

import { ApiError, ClientError } from '@/lib/api/errors'
import { type ErrorResponse, isApiErrorResponse } from '@/lib/api/types'
import { buildRedirectUrl, safeRedirectPath } from '@/utils/redirect'

export async function authenticate(
  prevState: ErrorResponse | null,
  formData: FormData
): Promise<ErrorResponse> {
  const email = formData.get('email') as string
  const password = formData.get('password') as string

  let response: Response
  try {
    response = await fetch(`${env.SERVER_API_URL}/v1/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password }),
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

  // Parsing do cabeçalho Set-Cookie.
  // Usamos getSetCookie() (padrão WHATWG) para lidar corretamente com múltiplos cookies na
  // mesma resposta — response.headers.get('set-cookie') concatena cookies separados por vírgula
  // em alguns runtimes (undici), o que corrompe valores que contenham vírgulas. O fallback
  // cobre ambientes onde getSetCookie() ainda não esteja disponível.
  const setCookies =
    typeof response.headers.getSetCookie === 'function'
      ? response.headers.getSetCookie()
      : [response.headers.get('set-cookie') ?? '']
  const sessionEntry = setCookies.find(c => c.startsWith('SESSION='))
  const sessionValue = sessionEntry?.split(';')[0]?.slice('SESSION='.length)

  if (!sessionValue) {
    // Backend não retornou o cookie SESSION — situação anômala (ex: regressão no backend,
    // mudança do nome do cookie). Evita gravar cookie vazio + redirecionar para "/",
    // o que geraria loop infinito com o middleware de autenticação.
    return new ClientError(
      'SESSION_MISSING',
      'Backend não retornou cookie de sessão após login bem-sucedido.',
      'Erro inesperado ao iniciar sessão. Por favor, tente novamente.'
    ).toJSON()
  }

  // Nota sobre naming: o backend emite o cookie como 'SESSION' (Spring Session). O Next.js
  // armazena uma cópia sob o nome 'session' (minúsculo) para deixar explícito que é um
  // cookie gerenciado pelo próprio frontend — necessário porque em produção os domínios
  // são distintos (demodash.com.br ↔ api.demodash.com.br), impedindo o cookie do backend
  // de ser enviado automaticamente pelo browser.
  const cookieStore = await cookies()
  cookieStore.set('session', sessionValue, {
    httpOnly: true,
    secure: process.env.NODE_ENV === 'production',
    maxAge: 60 * 60 * 2, // 2 horas
    path: '/',
  })

  const destination = safeRedirectPath(formData.get('para') as string | null)

  // Consulta deve_alterar_senha com a nova sessão antes de redirecionar para evitar
  // o double-hop: destino → layout redireciona para /alterar-senha.
  let deveAlterarSenha = false
  try {
    const meResponse = await fetch(`${env.SERVER_API_URL}/v1/me`, {
      headers: { Cookie: `SESSION=${sessionValue}` },
    })
    if (meResponse.ok) {
      const meBody = (await meResponse.json()) as { deve_alterar_senha: boolean }
      deveAlterarSenha = meBody.deve_alterar_senha
    }
  } catch {
    // Se /v1/me falhar, o layout trata o redirecionamento como fallback
  }

  if (deveAlterarSenha) {
    cookieStore.set('deve-alterar-senha', 'true', {
      httpOnly: true,
      secure: process.env.NODE_ENV === 'production',
      maxAge: 60 * 60 * 2,
      path: '/',
    })
    redirect(buildRedirectUrl('/alterar-senha', destination))
  }
  cookieStore.delete({ name: 'deve-alterar-senha', path: '/' })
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

  cookieStore.delete({ name: 'deve-alterar-senha', path: '/' })
  cookieStore.delete({ name: 'session', path: '/' })
  redirect('/login')
}
