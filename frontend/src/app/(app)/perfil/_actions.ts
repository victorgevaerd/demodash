'use server'

import { revalidatePath } from 'next/cache'
import { redirect } from 'next/navigation'

import type { UsuarioItem } from '@/app/(app)/configuracoes/usuarios/_types'
import { serverFetch } from '@/lib/api/server-fetch'

export async function atualizarPerfil(
  username: string,
  payload: { email?: string; nome?: string; dataNascimento?: string }
) {
  const body: Record<string, unknown> = {}
  if (payload.email !== undefined) body.email = payload.email
  if (payload.nome !== undefined) body.nome = payload.nome
  if (payload.dataNascimento !== undefined) body.data_nascimento = payload.dataNascimento

  const result = await serverFetch<UsuarioItem>({
    method: 'PATCH',
    path: `/v1/usuarios/${encodeURIComponent(username)}`,
    body,
  })
  if (!result.success) return result
  revalidatePath('/perfil')
  redirect('/perfil')
}
