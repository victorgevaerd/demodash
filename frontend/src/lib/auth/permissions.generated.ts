// AUTO-GENERATED — não editar manualmente.
// Para regenerar: ./mvnw exec:java@gen-permissions-ts
// Fonte: backend enum Permissao

export const Permissions = {
  USUARIO_CRIAR: 'USUARIO:CRIAR',
  USUARIO_LISTAR: 'USUARIO:LISTAR',
  USUARIO_EDITAR: 'USUARIO:EDITAR',
  USUARIO_DESATIVAR: 'USUARIO:DESATIVAR',
  ROLE_CRIAR: 'ROLE:CRIAR',
  ROLE_LISTAR: 'ROLE:LISTAR',
  ROLE_EDITAR: 'ROLE:EDITAR',
  ROLE_DELETAR: 'ROLE:DELETAR',
  PERMISSION_LISTAR: 'PERMISSION:LISTAR',
} as const

export type Permission = (typeof Permissions)[keyof typeof Permissions]

export const PermissionLabels: Record<Permission, string> = {
  'USUARIO:CRIAR': 'Usuário > Criar',
  'USUARIO:LISTAR': 'Usuário > Listar',
  'USUARIO:EDITAR': 'Usuário > Editar',
  'USUARIO:DESATIVAR': 'Usuário > Desativar',
  'ROLE:CRIAR': 'Perfil > Criar',
  'ROLE:LISTAR': 'Perfil > Listar',
  'ROLE:EDITAR': 'Perfil > Editar',
  'ROLE:DELETAR': 'Perfil > Excluir',
  'PERMISSION:LISTAR': 'Permissão > Listar',
}

export const SystemPermissions: ReadonlySet<Permission> = new Set([
  'ROLE:CRIAR',
  'ROLE:EDITAR',
  'ROLE:DELETAR',
])
