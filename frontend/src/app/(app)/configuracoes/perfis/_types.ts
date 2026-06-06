export type PermissionItem = {
  id: string
  nome: string
  sistema: boolean
}

export type RolePayload = {
  nome: string
  descricao: string | null
  sistema?: boolean
  padrao?: boolean
  permissionIds: string[]
}

export type RoleItem = {
  id: string
  nome: string
  descricao: string | null
  sistema: boolean
  padrao: boolean
  permissions: PermissionItem[] | null
  created_at: string
  updated_at: string
}

export type PageResponse<T> = {
  content: T[]
  total_elements: number
  total_pages: number
  number: number
  size: number
}

export type UsuarioResumo = {
  id: string
  username: string
  ativo: boolean
}
