import type { Permission } from './permissions'
import { Permissions } from './permissions'

const labels: Partial<Record<Permission, string>> = {
  [Permissions.USUARIO_CRIAR]: 'Usuário > Criar',
  [Permissions.USUARIO_LISTAR]: 'Usuário > Listar',
  [Permissions.USUARIO_EDITAR]: 'Usuário > Editar',
  [Permissions.USUARIO_DESATIVAR]: 'Usuário > Desativar',
  [Permissions.ROLE_CRIAR]: 'Perfil > Criar',
  [Permissions.ROLE_LISTAR]: 'Perfil > Listar',
  [Permissions.ROLE_EDITAR]: 'Perfil > Editar',
  [Permissions.ROLE_DELETAR]: 'Perfil > Excluir',
  [Permissions.PERMISSION_LISTAR]: 'Permissão > Listar',
}

export function friendlyPermissionLabel(permission: Permission): string {
  return labels[permission] ?? permission
}
