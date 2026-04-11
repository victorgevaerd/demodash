import { env } from 'env.mts'

import type { InternalError } from '@/lib/api/errors'
import { ApiError, ClientError } from '@/lib/api/errors'
import { isApiErrorResponse, type ServerActionResponse } from '@/lib/api/types'

export async function fetcher<T>(
  endpoint: string,
  requestInit?: RequestInit,
  sessionToken?: string
): Promise<ServerActionResponse<T>> {
  const headers: HeadersInit = {
    ...(requestInit?.headers as Record<string, string> | undefined),
    ...(sessionToken ? { Cookie: `SESSION=${sessionToken}` } : {}),
  }

  try {
    const response = await fetch(`${env.SERVER_API_URL}${endpoint}`, {
      ...requestInit,
      headers,
    })
    const responseBody: unknown = await response.json()

    if (!response.ok) {
      let error: InternalError
      if (isApiErrorResponse(responseBody)) {
        const fieldErrors = responseBody.details?.reduce(
          (acc, { field, message }) => {
            acc[field] = message
            return acc
          },
          {} as Record<string, string>
        )
        error = new ApiError(
          responseBody.error_code,
          responseBody.message,
          responseBody.status_code,
          responseBody.user_action,
          fieldErrors,
          { cause: responseBody }
        )
      } else {
        error = new ApiError(
          'UNKNOWN_API_ERROR',
          `API retornou ${response.status.toString()} com formato JSON de erro inesperado.`,
          response.status,
          'O servidor de API retornou um formato de erro inesperado.',
          undefined,
          { cause: responseBody }
        )
      }
      console.error(`[${error.name} - ${error.errorCode}]:`, error.message)
      return { success: false, error: error.toJSON() }
    }

    return { success: true, data: responseBody as T }
  } catch (err: unknown) {
    let error: ClientError

    if (err instanceof TypeError && err.message.includes('fetch')) {
      error = new ClientError(
        'NETWORK_ERROR',
        err.message,
        'Não foi possível conectar ao servidor. Verifique sua conexão.',
        { cause: err }
      )
    } else if (err instanceof SyntaxError) {
      error = new ClientError(
        'PARSING_ERROR',
        err.message,
        'O servidor retornou uma resposta inesperada ou mal formatada.',
        { cause: err }
      )
    } else {
      let unknownMessage: string
      if (err instanceof Error) {
        unknownMessage = err.message
      } else if (typeof err === 'string') {
        unknownMessage = err
      } else {
        unknownMessage = 'Erro da aplicação cliente'
      }

      error = new ClientError(
        'UNKNOWN_CLIENT_ERROR',
        unknownMessage,
        'Ocorreu um erro inesperado na aplicação.',
        {
          cause: err,
        }
      )
    }

    console.error(`[${error.name} - ${error.errorCode}]:`, error.message)

    return { success: false, error: error.toJSON() }
  }
}
