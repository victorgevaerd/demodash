'use server'

import { serverFetch } from '@/lib/api/server-fetch'

import type { HistoricoFrequenciaMembro, PageResponse, ResumoFrequenciaMembro } from './_types'

export async function getMinhaFrequencia() {
  return serverFetch<HistoricoFrequenciaMembro>({
    method: 'GET',
    path: '/v1/frequencia/me',
  })
}

export async function getFrequenciaMembro(membroId: string) {
  return serverFetch<HistoricoFrequenciaMembro>({
    method: 'GET',
    path: `/v1/frequencia/membros/${membroId}`,
  })
}

export async function listarFrequenciaMembros(page = 0, size = 20) {
  return serverFetch<PageResponse<ResumoFrequenciaMembro>>({
    method: 'GET',
    path: `/v1/frequencia/membros?page=${String(page)}&size=${String(size)}&sort=totalPresencas,desc`,
  })
}
