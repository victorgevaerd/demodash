/**
 * Representa um erro de campo individual (ex: 'email' falhou).
 */
export type ValidationErrorDetail = {
  field: string
  message: string
}

/**
 * A estrutura de erro padronizada da API do Backend.
 * Este é o "wire format" (formato do JSON).
 */
export type ApiErrorResponse = {
  status_code: number
  error_code: string
  message: string
  user_action?: string
  details?: ValidationErrorDetail[]
}

/**
 * Verifica se um objeto desconhecido tem o formato de um ApiErrorResponse.
 */
export function isApiErrorResponse(payload: unknown): payload is ApiErrorResponse {
  if (!payload || typeof payload !== 'object') return false

  const obj = payload as Record<string, unknown>

  return (
    'error_code' in obj &&
    typeof obj.error_code === 'string' &&
    'message' in obj &&
    typeof obj.message === 'string' &&
    'status_code' in obj &&
    typeof obj.status_code === 'number'
  )
}

/**
 * A estrutura de erro padronizada do server do Next.js.
 * Este é o "wire format" (formato do JSON).
 */
export type ErrorResponse = {
  name: string
  message: string
  error_code: string
  status_code?: number
  field_errors?: Record<string, string>
}

export type ServerActionResponse<T> =
  | {
      success: true
      data: T
    }
  | {
      success: false
      error: ErrorResponse
    }
