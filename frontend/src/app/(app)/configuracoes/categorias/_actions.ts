'use server'

import { revalidatePath } from 'next/cache'

import { serverFetch } from '@/lib/api/server-fetch'

import type {
  CategoriaItem,
  CategoriaPayload,
  CriarCategoriaPayload,
  TipoTransacao,
} from './_types'

export async function listarCategorias(tipo?: TipoTransacao) {
  const query = tipo ? `?tipo=${tipo}` : ''
  return serverFetch<CategoriaItem[]>({
    method: 'GET',
    path: `/v1/financeiro/categorias${query}`,
  })
}

export async function buscarCategoria(id: string) {
  return serverFetch<CategoriaItem>({
    method: 'GET',
    path: `/v1/financeiro/categorias/${id}`,
  })
}

export async function criarCategoria(payload: CriarCategoriaPayload) {
  const result = await serverFetch<CategoriaItem>({
    method: 'POST',
    path: '/v1/financeiro/categorias',
    body: { nome: payload.nome, tipo: payload.tipo, descricao: payload.descricao },
  })
  if (result.success) revalidatePath('/configuracoes/categorias')
  return result
}

export async function editarCategoria(id: string, payload: CategoriaPayload) {
  const result = await serverFetch<CategoriaItem>({
    method: 'PUT',
    path: `/v1/financeiro/categorias/${id}`,
    body: { nome: payload.nome, descricao: payload.descricao },
  })
  if (result.success) revalidatePath('/configuracoes/categorias')
  return result
}

export async function deletarCategoria(id: string) {
  const result = await serverFetch<undefined>({
    method: 'DELETE',
    path: `/v1/financeiro/categorias/${id}`,
  })
  if (result.success) revalidatePath('/configuracoes/categorias')
  return result
}
