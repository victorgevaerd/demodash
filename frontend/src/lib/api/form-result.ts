import type { FormErrorOutcome } from './error-mapper'
import type { ErrorResponse, ServerActionResponse } from './types'

/**
 * Opções para applyActionResult.
 *
 * - mapper:           função que converte um ErrorResponse em fieldErrors + globalError.
 * - onSuccess:        callback chamado quando result.success === true.
 * - setServerErrors:  setter de erros por campo (variante "completa").
 * - setGlobalError:   setter do erro global do formulário.
 */
type ApplyActionResultOptions<T> = {
  mapper: (err: ErrorResponse) => FormErrorOutcome
  onSuccess: (data: T) => void
  setServerErrors?: (errors: Record<string, string | undefined>) => void
  setGlobalError: (error: string | null) => void
}

/**
 * Desempacota o resultado de uma server action e despacha os erros ou
 * o callback de sucesso nos setters do formulário.
 *
 * Elimina o padrão repetido:
 *   if (result.success) { ... } else {
 *     const { fieldErrors, globalError } = mapXxxError(result.error)
 *     setServerErrors(fieldErrors)
 *     setGlobalError(globalError)
 *   }
 *
 * presente em 6 call sites do projeto.
 */
export function applyActionResult<T>(
  result: ServerActionResponse<T>,
  { mapper, onSuccess, setServerErrors, setGlobalError }: ApplyActionResultOptions<T>
): void {
  if (result.success) {
    onSuccess(result.data)
    return
  }
  const { fieldErrors, globalError } = mapper(result.error)
  setServerErrors?.(fieldErrors)
  setGlobalError(globalError)
}
