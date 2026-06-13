'use server'

import { revalidatePath } from 'next/cache'

import { serverFetch } from '@/lib/api/server-fetch'

import type { ItemChamadaEvento, ItemPresencaPayload, RegistrarPresencasPayload } from './_types'

export async function getChamadaEvento(eventoId: string) {
  return serverFetch<ItemChamadaEvento[]>({
    method: 'GET',
    path: `/v1/calendario/eventos/${eventoId}/frequencia`,
  })
}

export async function salvarChamada(eventoId: string, presencas: ItemPresencaPayload[]) {
  const payload: RegistrarPresencasPayload = { presencas }
  const result = await serverFetch<undefined>({
    method: 'PUT',
    path: `/v1/calendario/eventos/${eventoId}/frequencia`,
    body: payload,
  })
  if (result.success) revalidatePath(`/calendario/${eventoId}/frequencia`)
  return result
}
