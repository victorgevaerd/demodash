import type { Permission } from '@/lib/auth/permissions.generated'

export type MeData = {
  id: string
  username: string
  email: string
  nome: string | null
  superuser: boolean
  ativo: boolean
  deveAlterarSenha: boolean
  membroId: string | null
  authorities: string[]
  createdAt: string
  updatedAt: string
}

export function isSuperuser(me: MeData): boolean {
  return me.superuser
}

export function hasAuthority(me: MeData, permission: Permission): boolean {
  if (me.superuser) return true
  return me.authorities.includes(permission)
}
