'use server'

import { env } from 'env.mts'

import { ApiError, ClientError } from '@/lib/api/errors'
import type { ApiErrorResponse, ServerActionResponse } from '@/lib/api/types'

import type { SystemStatusResponse } from './types'

export async function getSystemStatus(): Promise<ServerActionResponse<SystemStatusResponse>> {
  const endpoint = '/v1/health/status'
  try {
    const response = await fetch(`${env.SERVER_API_URL}${endpoint}`)

    if (!response.ok) {
      const errorPayload = (await response.json()) as ApiErrorResponse
      const fieldErrors = errorPayload.details?.reduce(
        (acc, { field, message }) => {
          acc[field] = message
          return acc
        },
        {} as Record<string, string>
      )
      const error = new ApiError(
        errorPayload.error_code,
        errorPayload.message,
        errorPayload.status_code,
        errorPayload.user_action,
        fieldErrors
      )
      console.error(`[${error.name} - ${error.errorCode}] Falha da API:`, error)

      return { success: false, error: error.toJSON() }
    }

    const data = (await response.json()) as SystemStatusResponse
    return { success: true, data }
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

    console.error(`[${error.name} - ${error.errorCode}] Falha do Server Action:`, error)

    return { success: false, error: error.toJSON() }
  }
}
