import { ApiError, ClientError, type ClientErrorCode, type InternalError } from '@/lib/api/errors'
import type { ErrorResponse } from '@/lib/api/types'

// Helper para verificar se o código é um ClientErrorCode
function isClientErrorCode(code: string): code is ClientErrorCode {
  return ['NETWORK_ERROR', 'PARSING_ERROR', 'UNKNOWN_CLIENT_ERROR', 'SESSION_MISSING'].includes(
    code
  )
}

/**
 * Reidrata um objeto de erro (ErrorResponse) de volta para sua
 * instância de classe (ApiError or ClientError).
 *
 * @param errorResponse O objeto de erro simples vindo do JSON.
 * @returns Uma instância de ApiError ou ClientError.
 */
export function rehydrateError(errorResponse: ErrorResponse): InternalError {
  const { name, message, error_code, status_code, field_errors } = errorResponse

  switch (name) {
    case ApiError.name:
      return new ApiError(error_code, message, status_code ?? 0, undefined, field_errors)
    case ClientError.name: {
      const validCode = isClientErrorCode(error_code) ? error_code : 'UNKNOWN_CLIENT_ERROR'
      return new ClientError(validCode, message)
    }
    default:
      return new ClientError('UNKNOWN_CLIENT_ERROR', message, undefined, { cause: errorResponse })
  }
}
