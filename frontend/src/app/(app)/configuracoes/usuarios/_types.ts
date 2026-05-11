import type { PageResponse } from '../perfis/_types'

export type { PageResponse }

export type UsuarioItem = {
  id: string
  username: string
  email: string
  ativo: boolean
  status_membro: 'ATIVO' | 'SENIOR' | 'INCOMPLETO' | null
  created_at: string
  updated_at: string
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
