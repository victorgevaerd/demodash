'use server'

import { revalidatePath } from 'next/cache'

import { serverFetch } from '@/lib/api/server-fetch'

import type { PageResponse, PermissionItem, RoleItem, RolePayload, UsuarioResumo } from './_types'

// Backend usa Jackson com PropertyNamingStrategies.SNAKE_CASE —
// permissionIds (camelCase) precisa virar permission_ids na wire.
function toRoleApiPayload(payload: RolePayload) {
  return {
    nome: payload.nome,
    descricao: payload.descricao,
    sistema: payload.sistema ?? false,
    padrao: payload.padrao ?? false,
    permission_ids: payload.permissionIds,
  }
}

export async function listarRoles(page = 0, size = 20) {
  return serverFetch<PageResponse<RoleItem>>({
    method: 'GET',
    path: `/v1/roles?page=${String(page)}&size=${String(size)}&sort=nome,asc`,
  })
}

export async function listarPermissions() {
  return serverFetch<PermissionItem[]>({
    method: 'GET',
    path: '/v1/permissions',
  })
}

export async function buscarRole(id: string) {
  return serverFetch<RoleItem>({
    method: 'GET',
    path: `/v1/roles/${id}`,
  })
}

export async function criarRole(payload: RolePayload) {
  const result = await serverFetch<RoleItem>({
    method: 'POST',
    path: '/v1/roles',
    body: toRoleApiPayload(payload),
  })
  if (result.success) revalidatePath('/configuracoes/perfis')
  return result
}

export async function editarRole(id: string, payload: RolePayload) {
  const result = await serverFetch<RoleItem>({
    method: 'PUT',
    path: `/v1/roles/${id}`,
    body: toRoleApiPayload(payload),
  })
  if (result.success) revalidatePath('/configuracoes/perfis')
  return result
}

export async function deletarRole(id: string) {
  const result = await serverFetch<undefined>({
    method: 'DELETE',
    path: `/v1/roles/${id}`,
  })
  if (result.success) revalidatePath('/configuracoes/perfis')
  return result
}

export async function listarUsuariosDoRole(id: string) {
  return serverFetch<UsuarioResumo[]>({
    method: 'GET',
    path: `/v1/roles/${id}/usuarios`,
  })
}

export async function atualizarUsuariosDoRole(id: string, usuarioIds: string[]) {
  const result = await serverFetch<undefined>({
    method: 'PUT',
    path: `/v1/roles/${id}/usuarios`,
    body: { usuario_ids: usuarioIds },
  })
  if (result.success) revalidatePath(`/configuracoes/perfis/${id}`)
  return result
}
