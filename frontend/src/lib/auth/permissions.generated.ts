// AUTO-GENERATED — não editar manualmente.
// Para regenerar: ./mvnw exec:java@gen-permissions-ts
// Fonte: backend enum Permissao

export const Permissions = {
  USUARIO_CRIAR: 'USUARIO:CRIAR',
  USUARIO_LISTAR: 'USUARIO:LISTAR',
  USUARIO_EDITAR: 'USUARIO:EDITAR',
  USUARIO_DESATIVAR: 'USUARIO:DESATIVAR',
  USUARIO_REENVIAR_ATIVACAO: 'USUARIO:REENVIAR_ATIVACAO',
  ROLE_CRIAR: 'ROLE:CRIAR',
  ROLE_LISTAR: 'ROLE:LISTAR',
  ROLE_EDITAR: 'ROLE:EDITAR',
  ROLE_DELETAR: 'ROLE:DELETAR',
  PERMISSION_LISTAR: 'PERMISSION:LISTAR',
} as const

export type Permission = (typeof Permissions)[keyof typeof Permissions]

export const PermissionModules: Record<Permission, string> = {
  'USUARIO:CRIAR': 'USUARIO',
  'USUARIO:LISTAR': 'USUARIO',
  'USUARIO:EDITAR': 'USUARIO',
  'USUARIO:DESATIVAR': 'USUARIO',
  'USUARIO:REENVIAR_ATIVACAO': 'USUARIO',
  'ROLE:CRIAR': 'ROLE',
  'ROLE:LISTAR': 'ROLE',
  'ROLE:EDITAR': 'ROLE',
  'ROLE:DELETAR': 'ROLE',
  'PERMISSION:LISTAR': 'PERMISSION',
}

export const PermissionModuleLabels: Record<string, string> = {
  USUARIO: 'Usuários',
  ROLE: 'Perfis',
  PERMISSION: 'Permissões',
}

export const PermissionActionLabels: Record<Permission, string> = {
  'USUARIO:CRIAR': 'Criar',
  'USUARIO:LISTAR': 'Listar',
  'USUARIO:EDITAR': 'Editar',
  'USUARIO:DESATIVAR': 'Desativar',
  'USUARIO:REENVIAR_ATIVACAO': 'Reenviar ativação',
  'ROLE:CRIAR': 'Criar',
  'ROLE:LISTAR': 'Listar',
  'ROLE:EDITAR': 'Editar',
  'ROLE:DELETAR': 'Excluir',
  'PERMISSION:LISTAR': 'Listar',
}

export const PermissionsByModule: Record<string, readonly Permission[]> = {
  USUARIO: ['USUARIO:CRIAR', 'USUARIO:LISTAR', 'USUARIO:EDITAR', 'USUARIO:DESATIVAR', 'USUARIO:REENVIAR_ATIVACAO'],
  ROLE: ['ROLE:CRIAR', 'ROLE:LISTAR', 'ROLE:EDITAR', 'ROLE:DELETAR'],
  PERMISSION: ['PERMISSION:LISTAR'],
}

export const SystemPermissions: ReadonlySet<Permission> = new Set([
  'USUARIO:CRIAR',
  'USUARIO:EDITAR',
  'ROLE:CRIAR',
  'ROLE:EDITAR',
  'ROLE:DELETAR',
])
