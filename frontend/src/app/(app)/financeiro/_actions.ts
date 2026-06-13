'use server'

import { revalidatePath } from 'next/cache'

import { serverFetch } from '@/lib/api/server-fetch'

import type {
  CategoriaFinanceira,
  EditarTransacaoPayload,
  Granularidade,
  PageResponse,
  PontoSerieItem,
  RegistrarTransacaoPayload,
  ResumoFinanceiroItem,
  TipoTransacao,
  TotalMensalItem,
  TotalPorCategoriaItem,
  TransacaoItem,
} from './_types'

export async function listarCategorias(tipo?: TipoTransacao) {
  const query = tipo ? `?tipo=${tipo}` : ''
  return serverFetch<CategoriaFinanceira[]>({
    method: 'GET',
    path: `/v1/financeiro/categorias${query}`,
  })
}

export async function listarTransacoes(params: {
  tipo?: string
  categoria?: string[]
  dataInicio?: string
  dataFim?: string
  page?: number
  size?: number
}) {
  const query = new URLSearchParams()
  if (params.tipo) query.set('tipo', params.tipo)
  params.categoria?.forEach(c => {
    query.append('categoria', c)
  })
  if (params.dataInicio) query.set('dataInicio', params.dataInicio)
  if (params.dataFim) query.set('dataFim', params.dataFim)
  query.set('page', String(params.page ?? 0))
  query.set('size', String(params.size ?? 20))

  return serverFetch<PageResponse<TransacaoItem>>({
    method: 'GET',
    path: `/v1/financeiro/transacoes?${query.toString()}`,
  })
}

/** Revalida o dashboard e a listagem, ambos exibem dados de transações */
function revalidarFinanceiro() {
  revalidatePath('/financeiro')
  revalidatePath('/financeiro/transacoes')
}

export async function buscarTransacao(id: string) {
  return serverFetch<TransacaoItem>({
    method: 'GET',
    path: `/v1/financeiro/transacoes/${id}`,
  })
}

export async function registrarTransacao(payload: RegistrarTransacaoPayload) {
  const result = await serverFetch<TransacaoItem>({
    method: 'POST',
    path: '/v1/financeiro/transacoes',
    body: {
      tipo: payload.tipo,
      categoria_id: payload.categoria_id,
      valor: parseFloat(payload.valor),
      descricao: payload.descricao,
      data: payload.data,
      comprovante_url: payload.comprovante_url ?? null,
    },
  })
  if (result.success) revalidarFinanceiro()
  return result
}

export async function editarTransacao(id: string, payload: EditarTransacaoPayload) {
  const body: Record<string, unknown> = {}
  if (payload.categoria_id !== undefined) body.categoria_id = payload.categoria_id
  if (payload.valor !== undefined) body.valor = parseFloat(payload.valor)
  if (payload.descricao !== undefined) body.descricao = payload.descricao
  if (payload.data !== undefined) body.data = payload.data
  if (payload.comprovante_url !== undefined) body.comprovante_url = payload.comprovante_url

  const result = await serverFetch<TransacaoItem>({
    method: 'PATCH',
    path: `/v1/financeiro/transacoes/${id}`,
    body,
  })
  if (result.success) revalidarFinanceiro()
  return result
}

export async function consultarResumo(mes: string) {
  return serverFetch<ResumoFinanceiroItem>({
    method: 'GET',
    path: `/v1/financeiro/resumo?mes=${mes}`,
  })
}

export async function listarTotaisPorCategoria(tipo: TipoTransacao, mes: string) {
  return serverFetch<TotalPorCategoriaItem[]>({
    method: 'GET',
    path: `/v1/financeiro/por-categoria?tipo=${tipo}&mes=${mes}`,
  })
}

export async function consultarSerieMensal(inicio: string, fim: string) {
  const params = new URLSearchParams({ inicio, fim })
  return serverFetch<TotalMensalItem[]>({
    method: 'GET',
    path: `/v1/financeiro/serie-mensal?${params.toString()}`,
  })
}

export async function consultarSerieTemporal(
  tipo: TipoTransacao,
  granularidade: Granularidade,
  inicio: string,
  fim: string
) {
  const params = new URLSearchParams({ tipo, granularidade, inicio, fim })
  return serverFetch<PontoSerieItem[]>({
    method: 'GET',
    path: `/v1/financeiro/serie-temporal?${params.toString()}`,
  })
}

export async function excluirTransacao(id: string) {
  const result = await serverFetch<undefined>({
    method: 'DELETE',
    path: `/v1/financeiro/transacoes/${id}`,
  })
  if (result.success) revalidarFinanceiro()
  return result
}
