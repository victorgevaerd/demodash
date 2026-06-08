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
  ROLE_SISTEMA_REQUER_ADMIN: {
    scope: 'global',
    message: 'Apenas superusuários podem criar, editar ou excluir perfis do sistema.',
  },
  RESOURCE_CONFLICT: {
    scope: 'global',
    message:
      'Este perfil está atribuído a usuários e não pode ser excluído. Remova a atribuição antes de excluí-lo.',
  },
  ROLE_PADRAO_COM_PERMISSAO_SISTEMA: {
    scope: 'global',
    message:
      'Um perfil padrão não pode conter permissões do sistema. Remova as permissões do sistema ou desmarque a opção de perfil padrão.',
  },
  ULTIMA_ROLE_PADRAO: {
    scope: 'global',
    message:
      'O sistema deve ter pelo menos um perfil padrão. Crie ou marque outro perfil como padrão antes de realizar esta operação.',
  },
}

const USUARIO_ERROR_MAP: Record<string, Mapping | undefined> = {
  USERNAME_DUPLICADO: {
    scope: 'field',
    field: 'username',
    message: 'Já existe um usuário com este nome de usuário.',
  },
  EMAIL_DUPLICADO: {
    scope: 'field',
    field: 'email',
    message: 'Já existe um membro com este email.',
  },
  ID_DEMOLAY_DUPLICADO: {
    scope: 'field',
    field: 'idDeMolay',
    message: 'Já existe um membro com este ID DeMolay.',
  },
  ROLE_SISTEMA_REQUER_ADMIN: {
    scope: 'global',
    message: 'Atribuição de perfil de sistema requer privilégios de administrador.',
  },
  USUARIO_JA_ATIVO: {
    scope: 'global',
    message: 'Este usuário já ativou a conta.',
  },
  REENVIO_LIMITE_EXCEDIDO: {
    scope: 'global',
    message: 'Muitas tentativas de reenvio. Aguarde alguns minutos.',
  },
}

export function mapUsuarioError(err: ErrorResponse): FormErrorOutcome {
  const mapping = USUARIO_ERROR_MAP[err.error_code]
  if (mapping?.scope === 'field')
    return { fieldErrors: { [mapping.field]: mapping.message }, globalError: null }
  if (mapping?.scope === 'global') return { fieldErrors: {}, globalError: mapping.message }
  if (err.field_errors && Object.keys(err.field_errors).length > 0)
    return { fieldErrors: err.field_errors, globalError: null }
  return { fieldErrors: {}, globalError: err.message }
}

const FINANCEIRO_ERROR_MAP: Record<string, Mapping | undefined> = {
  TIPO_TRANSACAO_NAO_AUTORIZADO: {
    scope: 'global',
    message: 'Você não tem permissão para registrar esse tipo de transação.',
  },
}

export function mapFinanceiroError(err: ErrorResponse): FormErrorOutcome {
  const mapping = FINANCEIRO_ERROR_MAP[err.error_code]
  if (mapping?.scope === 'field')
    return { fieldErrors: { [mapping.field]: mapping.message }, globalError: null }
  if (mapping?.scope === 'global') return { fieldErrors: {}, globalError: mapping.message }
  if (err.field_errors && Object.keys(err.field_errors).length > 0)
    return { fieldErrors: err.field_errors, globalError: null }
  return { fieldErrors: {}, globalError: err.message }
}

// Vazio intencionalmente: o fallback (field_errors → err.message) cobre todos os
// casos de erro do backend atual. Adicionar entradas aqui quando o domínio de
// Calendário introduzir error_codes específicos (ex.: conflito de horário).
const EVENTO_ERROR_MAP: Record<string, Mapping | undefined> = {}

export function mapEventoError(err: ErrorResponse): FormErrorOutcome {
  const mapping = EVENTO_ERROR_MAP[err.error_code]
  if (mapping?.scope === 'field')
    return { fieldErrors: { [mapping.field]: mapping.message }, globalError: null }
  if (mapping?.scope === 'global') return { fieldErrors: {}, globalError: mapping.message }
  if (err.field_errors && Object.keys(err.field_errors).length > 0)
    return { fieldErrors: err.field_errors, globalError: null }
  return { fieldErrors: {}, globalError: err.message }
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
