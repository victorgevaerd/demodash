'use server'

import { serverFetch } from '@/lib/api/server-fetch'

import type { ResumoFinanceiro, ResumoFinanceiroFiltros } from './_types'

export async function consultarResumo(filtros: ResumoFinanceiroFiltros) {
  const query = new URLSearchParams()
  if (filtros.dataInicio) query.set('dataInicio', filtros.dataInicio)
  if (filtros.dataFim) query.set('dataFim', filtros.dataFim)
  if (filtros.tipo) query.set('tipo', filtros.tipo)
  if (filtros.categoria) query.set('categoria', filtros.categoria)

  const qs = query.toString()
  return serverFetch<ResumoFinanceiro>({
    method: 'GET',
    path: `/v1/transparencia/financeiro/resumo${qs ? `?${qs}` : ''}`,
  })
}
