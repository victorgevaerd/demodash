import type { Permission } from '@/lib/auth/permissions'

export type MeData = {
  id: string
  username: string
  email: string
  superuser: boolean
  ativo: boolean
  deveAlterarSenha: boolean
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

export function canAccessConfigPage(me: MeData): boolean {
  return me.superuser || hasAuthority(me, 'ROLE:LISTAR' as Permission)
}
