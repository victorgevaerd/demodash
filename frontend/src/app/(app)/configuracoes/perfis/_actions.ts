'use server'

import { env } from 'env.mts'
import { cookies } from 'next/headers'

import { ApiError, ClientError } from '@/lib/api/errors'
import { isApiErrorResponse, type ServerActionResponse } from '@/lib/api/types'

import type { RoleItem } from './_types'

async function getSessionToken(): Promise<string | undefined> {
  const cookieStore = await cookies()
  return cookieStore.get('session')?.value
}

type RolePayload = {
  nome: string
  descricao: string | null
  permissionIds: string[]
}

async function upsertRole(
  url: string,
  method: 'POST' | 'PUT',
  payload: RolePayload,
  token: string | undefined
): Promise<ServerActionResponse<RoleItem>> {
  let response: Response
  try {
    response = await fetch(url, {
      method,
      headers: {
        'Content-Type': 'application/json',
        ...(token ? { Cookie: `SESSION=${token}` } : {}),
      },
      // Backend usa Jackson com PropertyNamingStrategies.SNAKE_CASE —
      // permissionIds (camelCase) precisa virar permission_ids na wire.
      body: JSON.stringify({
        nome: payload.nome,
        descricao: payload.descricao,
        permission_ids: payload.permissionIds,
      }),
      cache: 'no-store',
    })
  } catch (err) {
    return {
      success: false,
      error: new ClientError(
        'NETWORK_ERROR',
        err instanceof Error ? err.message : 'Erro de rede',
        'Não foi possível conectar ao servidor.'
      ).toJSON(),
    }
  }

  let body: unknown
  try {
    body = await response.json()
  } catch {
    return {
      success: false,
      error: new ApiError(
        'UNKNOWN_API_ERROR',
        `API retornou ${String(response.status)} sem corpo JSON.`,
        response.status
      ).toJSON(),
    }
  }

  if (!response.ok) {
    if (isApiErrorResponse(body)) {
      const fieldErrors = body.details?.reduce(
        (acc, { field, message }) => {
          acc[field] = message
          return acc
        },
        {} as Record<string, string>
      )
      return {
        success: false,
        error: new ApiError(
          body.error_code,
          body.message,
          body.status_code,
          body.user_action,
          fieldErrors
        ).toJSON(),
      }
    }
    return {
      success: false,
      error: new ApiError(
        'UNKNOWN_API_ERROR',
        `Erro ${String(response.status)}`,
        response.status
      ).toJSON(),
    }
  }

  return { success: true, data: body as RoleItem }
}

export async function criarRole(payload: RolePayload): Promise<ServerActionResponse<RoleItem>> {
  const token = await getSessionToken()
  return upsertRole(`${env.SERVER_API_URL}/v1/roles`, 'POST', payload, token)
}

export async function editarRole(
  id: string,
  payload: RolePayload
): Promise<ServerActionResponse<RoleItem>> {
  const token = await getSessionToken()
  return upsertRole(`${env.SERVER_API_URL}/v1/roles/${id}`, 'PUT', payload, token)
}

export async function deletarRole(id: string): Promise<ServerActionResponse<void>> {
  const token = await getSessionToken()
  let response: Response
  try {
    response = await fetch(`${env.SERVER_API_URL}/v1/roles/${id}`, {
      method: 'DELETE',
      headers: token ? { Cookie: `SESSION=${token}` } : {},
      cache: 'no-store',
    })
  } catch (err) {
    return {
      success: false,
      error: new ClientError(
        'NETWORK_ERROR',
        err instanceof Error ? err.message : 'Erro de rede',
        'Não foi possível conectar ao servidor.'
      ).toJSON(),
    }
  }

  if (response.status === 204) return { success: true, data: undefined }

  let body: unknown
  try {
    body = await response.json()
  } catch {
    return {
      success: false,
      error: new ApiError(
        'UNKNOWN_API_ERROR',
        `Erro ${String(response.status)}`,
        response.status
      ).toJSON(),
    }
  }

  if (isApiErrorResponse(body)) {
    return {
      success: false,
      error: new ApiError(
        body.error_code,
        body.message,
        body.status_code,
        body.user_action
      ).toJSON(),
    }
  }

  return {
    success: false,
    error: new ApiError(
      'UNKNOWN_API_ERROR',
      `Erro ${String(response.status)}`,
      response.status
    ).toJSON(),
  }
}
