// AUTO-GENERATED — não editar manualmente.
// Para regenerar: ./mvnw exec:java@gen-permissions-ts
// Fonte: backend enum Permissao

export const Permissions = {
  USUARIO_CRIAR: 'USUARIO:CRIAR',
  USUARIO_LISTAR: 'USUARIO:LISTAR',
  USUARIO_EDITAR: 'USUARIO:EDITAR',
  USUARIO_DESATIVAR: 'USUARIO:DESATIVAR',
  USUARIO_REENVIAR_ATIVACAO: 'USUARIO:REENVIAR_ATIVACAO',
  USUARIO_RESETAR_SENHA: 'USUARIO:RESETAR_SENHA',
  USUARIO_LER_COMPLETO: 'USUARIO:LER_COMPLETO',
  USUARIO_ATRIBUIR_ROLE: 'USUARIO:ATRIBUIR_ROLE',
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
  'USUARIO:RESETAR_SENHA': 'USUARIO',
  'USUARIO:LER_COMPLETO': 'USUARIO',
  'USUARIO:ATRIBUIR_ROLE': 'USUARIO',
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
  'USUARIO:CRIAR': 'Criar usuários',
  'USUARIO:LISTAR': 'Listar usuários',
  'USUARIO:EDITAR': 'Editar usuários',
  'USUARIO:DESATIVAR': 'Desativar usuários',
  'USUARIO:REENVIAR_ATIVACAO': 'Reenviar e-mail de ativação',
  'USUARIO:RESETAR_SENHA': 'Resetar senha de usuário',
  'USUARIO:LER_COMPLETO': 'Ver dados completos de usuários',
  'USUARIO:ATRIBUIR_ROLE': 'Atribuir perfis a usuários',
  'ROLE:CRIAR': 'Criar perfis',
  'ROLE:LISTAR': 'Listar perfis',
  'ROLE:EDITAR': 'Editar perfis',
  'ROLE:DELETAR': 'Excluir perfis',
  'PERMISSION:LISTAR': 'Listar permissões',
}

export const PermissionsByModule: Record<string, readonly Permission[]> = {
  USUARIO: ['USUARIO:CRIAR', 'USUARIO:LISTAR', 'USUARIO:EDITAR', 'USUARIO:DESATIVAR', 'USUARIO:REENVIAR_ATIVACAO', 'USUARIO:RESETAR_SENHA', 'USUARIO:LER_COMPLETO', 'USUARIO:ATRIBUIR_ROLE'],
  ROLE: ['ROLE:CRIAR', 'ROLE:LISTAR', 'ROLE:EDITAR', 'ROLE:DELETAR'],
  PERMISSION: ['PERMISSION:LISTAR'],
}

export const SystemPermissions: ReadonlySet<Permission> = new Set([
  'USUARIO:CRIAR',
  'USUARIO:EDITAR',
  'USUARIO:DESATIVAR',
  'USUARIO:REENVIAR_ATIVACAO',
  'USUARIO:RESETAR_SENHA',
  'USUARIO:ATRIBUIR_ROLE',
  'ROLE:CRIAR',
  'ROLE:EDITAR',
  'ROLE:DELETAR',
])
