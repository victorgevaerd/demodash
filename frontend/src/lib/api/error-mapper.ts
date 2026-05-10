import type { ErrorResponse } from './types'

export type FormErrorOutcome = {
  fieldErrors: Record<string, string>
  globalError: string | null
}

type Mapping =
  | { scope: 'field'; field: string; message: string }
  | { scope: 'global'; message: string }

const ROLE_ERROR_MAP: Record<string, Mapping | undefined> = {
  ROLE_NOME_DUPLICADO: {
    scope: 'field',
    field: 'nome',
    message: 'Já existe um perfil com este nome.',
  },
  PERMISSAO_SISTEMA_REQUER_ADMIN: {
    scope: 'global',
    message: 'Atribuição de permissões do sistema requer privilégios de administrador.',
  },
  RESOURCE_CONFLICT: {
    scope: 'global',
    message:
      'Este perfil está atribuído a usuários e não pode ser excluído. Remova a atribuição antes de excluí-lo.',
  },
}

export function mapRoleError(err: ErrorResponse): FormErrorOutcome {
  const mapping = ROLE_ERROR_MAP[err.error_code]
  if (mapping?.scope === 'field')
    return { fieldErrors: { [mapping.field]: mapping.message }, globalError: null }
  if (mapping?.scope === 'global') return { fieldErrors: {}, globalError: mapping.message }
  if (err.field_errors && Object.keys(err.field_errors).length > 0)
    return { fieldErrors: err.field_errors, globalError: null }
  return { fieldErrors: {}, globalError: err.message }
}
