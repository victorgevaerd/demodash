import { ApiError, ClientError } from '@/lib/api/errors'
import type { ErrorResponse } from '@/lib/api/types'

import { rehydrateError } from '../errors'

describe('rehydrateError', () => {
  describe('quando name=ApiError', () => {
    it('retorna ApiError com os campos corretos', () => {
      const response: ErrorResponse = {
        name: 'ApiError',
        error_code: 'RECURSO_NAO_ENCONTRADO',
        message: 'Recurso não encontrado.',
        status_code: 404,
      }

      const result = rehydrateError(response)

      expect(result).toBeInstanceOf(ApiError)
      const apiError = result as ApiError
      expect(apiError.errorCode).toBe('RECURSO_NAO_ENCONTRADO')
      expect(apiError.statusCode).toBe(404)
      expect(apiError.message).toBe('Recurso não encontrado.')
    })

    it('inclui fieldErrors quando presentes', () => {
      const response: ErrorResponse = {
        name: 'ApiError',
        error_code: 'VALIDATION_ERROR',
        message: 'Erro de validação.',
        status_code: 400,
        field_errors: { email: 'Formato inválido.' },
      }

      const result = rehydrateError(response) as ApiError

      expect(result.fieldErrors).toEqual({ email: 'Formato inválido.' })
    })
  })

  describe('quando name=ClientError', () => {
    it('preserva NETWORK_ERROR sem rebaixar', () => {
      const response: ErrorResponse = {
        name: 'ClientError',
        error_code: 'NETWORK_ERROR',
        message: 'Sem conexão.',
      }

      const result = rehydrateError(response) as ClientError

      expect(result).toBeInstanceOf(ClientError)
      expect(result.errorCode).toBe('NETWORK_ERROR')
    })

    it('preserva PARSING_ERROR sem rebaixar', () => {
      const response: ErrorResponse = {
        name: 'ClientError',
        error_code: 'PARSING_ERROR',
        message: 'Resposta inesperada.',
      }

      const result = rehydrateError(response) as ClientError

      expect(result.errorCode).toBe('PARSING_ERROR')
    })

    it('preserva SESSION_MISSING sem rebaixar para UNKNOWN_CLIENT_ERROR', () => {
      const response: ErrorResponse = {
        name: 'ClientError',
        error_code: 'SESSION_MISSING',
        message: 'Sessão não encontrada.',
      }

      const result = rehydrateError(response) as ClientError

      expect(result).toBeInstanceOf(ClientError)
      expect(result.errorCode).toBe('SESSION_MISSING')
    })

    it('rebaixa para UNKNOWN_CLIENT_ERROR quando code é desconhecido', () => {
      const response: ErrorResponse = {
        name: 'ClientError',
        error_code: 'CODIGO_QUALQUER_DESCONHECIDO',
        message: 'Erro inesperado.',
      }

      const result = rehydrateError(response) as ClientError

      expect(result.errorCode).toBe('UNKNOWN_CLIENT_ERROR')
    })
  })

  describe('quando name é desconhecido', () => {
    it('retorna ClientError com UNKNOWN_CLIENT_ERROR', () => {
      const response: ErrorResponse = {
        name: 'OutroErro',
        error_code: 'ALGO',
        message: 'Mensagem qualquer.',
      }

      const result = rehydrateError(response) as ClientError

      expect(result).toBeInstanceOf(ClientError)
      expect(result.errorCode).toBe('UNKNOWN_CLIENT_ERROR')
    })
  })
})
