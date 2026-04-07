import type { ErrorResponse } from './types'

/**
 * Classe "pai" para todos os erros controlados da aplicação (sejam da API ou do cliente).
 */
export abstract class InternalError extends Error {
  public readonly name: string
  public readonly errorCode: string
  public readonly message: string
  public readonly userAction?: string

  constructor(
    name: string,
    errorCode: string,
    message: string,
    userAction?: string,
    options?: { cause: unknown }
  ) {
    super(message, options)
    this.name = name
    this.errorCode = errorCode
    this.message = message
    this.userAction = userAction
  }

  toJSON(): ErrorResponse {
    return {
      name: this.name,
      message: this.userAction ?? this.message,
      error_code: this.errorCode,
    }
  }
}

/**
 * Representa um erro que veio do backend.
 */
export class ApiError extends InternalError {
  public readonly statusCode: number
  public readonly fieldErrors?: Record<string, string>

  constructor(
    errorCode: string,
    message: string,
    statusCode: number,
    userAction?: string,
    fieldErrors?: Record<string, string>,
    options?: { cause: unknown }
  ) {
    super(ApiError.name, errorCode, message, userAction, options)
    this.statusCode = statusCode
    this.fieldErrors = fieldErrors
  }

  toJSON(): ErrorResponse {
    return {
      name: this.name,
      message: this.userAction ?? this.message,
      error_code: this.errorCode,
      status_code: this.statusCode,
      field_errors: this.fieldErrors,
    }
  }
}

/** Códigos para erros que se originam no próprio frontend (fetcher/action) */
export type ClientErrorCode =
  | 'NETWORK_ERROR'
  | 'PARSING_ERROR'
  | 'UNKNOWN_CLIENT_ERROR'
  | 'SESSION_MISSING'

/**
 * Representa um erro que ocorreu no lado do cliente (rede, parsing, etc.).
 */
export class ClientError extends InternalError {
  constructor(
    code: ClientErrorCode,
    message: string,
    userAction?: string,
    options?: { cause: unknown }
  ) {
    super(ClientError.name, code, message, userAction ?? message, options)
  }
}
