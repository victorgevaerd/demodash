'use server'

import { revalidatePath } from 'next/cache'

import { buildQueryString } from '@/lib/api/query'
import { serverFetch } from '@/lib/api/server-fetch'

import type {
  EditarUsuarioPayload,
  PageResponse,
  RoleResumo,
  UsuarioItem,
  UsuarioPayload,
} from './_types'

function toUsuarioApiPayload(payload: UsuarioPayload) {
  return {
    username: payload.username,
    email: payload.email,
    nome: payload.nome,
    id_de_molay: payload.idDeMolay,
    data_nascimento: payload.dataNascimento,
    data_iniciacao: payload.dataIniciacao,
    data_elevacao: payload.dataElevacao,
    role_ids: payload.roleIds,
  }
}

export async function listarUsuarios(page = 0, size = 20, incluirInativos = false) {
  const qs = buildQueryString({
    page,
    size,
    sort: 'username,asc',
    incluirInativos,
  })
  return serverFetch<PageResponse<UsuarioItem>>({
    method: 'GET',
    path: `/v1/usuarios${qs}`,
  })
}

export async function buscarUsuario(username: string) {
  return serverFetch<UsuarioItem>({
    method: 'GET',
    path: `/v1/usuarios/${encodeURIComponent(username)}`,
  })
}

export async function criarUsuario(payload: UsuarioPayload) {
  const result = await serverFetch<UsuarioItem>({
    method: 'POST',
    path: '/v1/usuarios',
    body: toUsuarioApiPayload(payload),
  })
  if (result.success) revalidatePath('/configuracoes/usuarios')
  return result
}

export async function reenviarAtivacao(username: string) {
  const result = await serverFetch<undefined>({
    method: 'POST',
    path: `/v1/usuarios/${encodeURIComponent(username)}/reenviar-ativacao`,
  })
  if (result.success) revalidatePath('/configuracoes/usuarios')
  return result
}

export async function solicitarResetSenhaUsuario(username: string) {
  return serverFetch<undefined>({
    method: 'POST',
    path: `/v1/usuarios/${encodeURIComponent(username)}/resetar-senha`,
  })
}

export async function editarUsuario(username: string, payload: EditarUsuarioPayload) {
  const result = await serverFetch<UsuarioItem>({
    method: 'PATCH',
    path: `/v1/usuarios/${encodeURIComponent(username)}`,
    body: {
      nome: payload.nome,
      id_de_molay: payload.idDeMolay,
      data_nascimento: payload.dataNascimento,
      data_iniciacao: payload.dataIniciacao,
      data_elevacao: payload.dataElevacao,
    },
  })
  if (result.success) revalidatePath('/configuracoes/usuarios')
  return result
}

export async function desativarUsuario(username: string) {
  const result = await serverFetch<undefined>({
    method: 'PATCH',
    path: `/v1/usuarios/${encodeURIComponent(username)}/desativar`,
  })
  if (result.success) revalidatePath('/configuracoes/usuarios')
  return result
}

export async function reativarUsuario(username: string) {
  const result = await serverFetch<undefined>({
    method: 'PATCH',
    path: `/v1/usuarios/${encodeURIComponent(username)}/reativar`,
  })
  if (result.success) revalidatePath('/configuracoes/usuarios')
  return result
}

export async function listarRolesDoUsuario(username: string) {
  return serverFetch<RoleResumo[]>({
    method: 'GET',
    path: `/v1/usuarios/${encodeURIComponent(username)}/roles`,
  })
}

export async function atualizarRolesDoUsuario(username: string, roleIds: string[]) {
  const result = await serverFetch<undefined>({
    method: 'PUT',
    path: `/v1/usuarios/${encodeURIComponent(username)}/roles`,
    body: { role_ids: roleIds },
  })
  if (result.success) revalidatePath(`/usuarios/${encodeURIComponent(username)}`)
  return result
}
