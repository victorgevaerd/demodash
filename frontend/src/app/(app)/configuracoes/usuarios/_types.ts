import type { PageResponse } from '../perfis/_types'

export type { PageResponse }

export type RoleResumo = {
  id: string
  nome: string
  sistema: boolean
  padrao: boolean
}

export type UsuarioItem = {
  id: string
  username: string
  email?: string | null
  nome?: string | null
  ativo: boolean
  bloqueado: boolean
  pendente_ativacao: boolean
  superuser: boolean
  status_membro: 'ATIVO' | 'SENIOR' | 'INCOMPLETO' | null
  created_at: string
  updated_at: string
  id_de_molay?: string | null
  data_nascimento?: string | null
  data_iniciacao?: string | null
  data_elevacao?: string | null
}

export type UsuarioPayload = {
  username: string
  email: string
  nome: string
  idDeMolay: string
  dataNascimento: string
  dataIniciacao: string
  dataElevacao: string | null
  roleIds: string[]
}

export type EditarUsuarioPayload = {
  nome: string
  idDeMolay: string
  dataNascimento: string
  dataIniciacao: string
  dataElevacao: string | null
}
