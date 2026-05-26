import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Link from 'next/link'
import { notFound, redirect } from 'next/navigation'

import { buscarUsuario } from '@/app/(app)/configuracoes/usuarios/_actions'
import { ReenviarAtivacaoButton } from '@/app/(app)/configuracoes/usuarios/_components/reenviar-ativacao-button'
import { ResetarSenhaButton } from '@/app/(app)/configuracoes/usuarios/_components/resetar-senha-button'
import { SituacaoBadge } from '@/app/(app)/configuracoes/usuarios/_components/situacao-badge'
import { StatusMembroBadge } from '@/app/(app)/configuracoes/usuarios/_components/status-membro-badge'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { getMeFromSession } from '@/utils/auth-server'

type Props = { params: Promise<{ username: string }> }

export default async function UsuarioDetailPage({ params }: Props) {
  const me = await getMeFromSession()
  if (!me) redirect('/login')
  if (!hasAuthority(me, Permissions.USUARIO_LISTAR)) redirect('/configuracoes')

  const { username } = await params
  const result = await buscarUsuario(username)
  if (!result.success) notFound()
  const usuario = result.data

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <div className="mb-6">
          <Link
            href="/configuracoes/usuarios"
            className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
          >
            <ArrowBackOutlined fontSize="small" /> Voltar
          </Link>
          <h1 className="text-2xl font-bold text-text-primary">{usuario.username}</h1>
        </div>

        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <dl className="space-y-4">
            <div>
              <dt className="text-xs text-text-secondary">Email</dt>
              <dd className="mt-0.5 text-sm text-text-primary">{usuario.email}</dd>
            </div>
            <div className="flex items-center gap-4">
              <div>
                <dt className="text-xs text-text-secondary">Situação</dt>
                <dd className="mt-0.5">
                  <SituacaoBadge ativo={usuario.ativo} />
                </dd>
              </div>
              <div>
                <dt className="text-xs text-text-secondary">Status</dt>
                <dd className="mt-0.5">
                  <StatusMembroBadge status={usuario.status_membro} />
                </dd>
              </div>
            </div>
          </dl>

          {!usuario.ativo && hasAuthority(me, Permissions.USUARIO_REENVIAR_ATIVACAO) && (
            <div className="mt-6 border-t border-white/10 pt-4">
              <ReenviarAtivacaoButton username={usuario.username} />
            </div>
          )}

          {usuario.ativo && hasAuthority(me, Permissions.USUARIO_RESETAR_SENHA) && (
            <div className="mt-6 border-t border-white/10 pt-4">
              <ResetarSenhaButton username={usuario.username} />
            </div>
          )}
        </div>
      </div>
    </main>
  )
}
