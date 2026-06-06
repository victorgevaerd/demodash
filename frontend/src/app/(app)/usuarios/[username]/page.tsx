import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import BlockOutlined from '@mui/icons-material/BlockOutlined'
import InfoOutlined from '@mui/icons-material/InfoOutlined'
import PersonOutlineOutlined from '@mui/icons-material/PersonOutlineOutlined'
import Link from 'next/link'
import { notFound, redirect } from 'next/navigation'

import { listarRoles } from '@/app/(app)/configuracoes/perfis/_actions'
import { buscarUsuario, listarRolesDoUsuario } from '@/app/(app)/configuracoes/usuarios/_actions'
import { SituacaoBadge } from '@/app/(app)/configuracoes/usuarios/_components/situacao-badge'
import { StatusMembroBadge } from '@/app/(app)/configuracoes/usuarios/_components/status-membro-badge'
import { UsuarioRolesEditor } from '@/app/(app)/configuracoes/usuarios/_components/usuario-roles-editor'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'
import { formatDate } from '@/utils/formatters'

import { UsuarioActionsMenu } from './_components/usuario-actions-menu'

type Props = { params: Promise<{ username: string }> }

export default async function UsuarioDetailPage({ params }: Props) {
  const me = await requireMe()

  const { username } = await params
  const [result, rolesAtribuidas, rolesDisponiveis] = await Promise.all([
    buscarUsuario(username),
    listarRolesDoUsuario(username),
    listarRoles(0, 500),
  ])
  if (!result.success) {
    if (result.error.status_code === 403) redirect('/configuracoes')
    notFound()
  }
  const usuario = result.data

  const isSelf = me.id === usuario.id
  if (!isSelf && !hasAuthority(me, Permissions.USUARIO_LISTAR)) redirect('/configuracoes')
  const canSeeSensitive =
    me.superuser || hasAuthority(me, Permissions.USUARIO_LER_COMPLETO) || isSelf
  const canEditRoles =
    (me.superuser || hasAuthority(me, Permissions.USUARIO_ATRIBUIR_ROLE)) &&
    (me.superuser || !usuario.superuser)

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
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div className="flex flex-wrap items-center gap-2">
              <h1 className="text-2xl font-bold text-text-primary">{usuario.username}</h1>
              {usuario.bloqueado && (
                <span className="inline-flex items-center gap-1 rounded-full bg-inactive-bg px-2 py-0.5 text-xs font-medium text-inactive">
                  <BlockOutlined sx={{ fontSize: 12 }} />
                  Inativo
                </span>
              )}
            </div>
            <UsuarioActionsMenu
              usuario={usuario}
              me={me}
            />
          </div>
        </div>

        {isSelf && (
          <div className="mb-4 flex items-center gap-2 rounded-lg border border-action-primary/30 bg-action-primary/10 px-4 py-3 text-sm text-action-primary">
            <PersonOutlineOutlined fontSize="small" />
            Este é o seu perfil
          </div>
        )}

        <div className="space-y-4">
          <div className="rounded-xl border border-white/10 bg-surface p-6">
            <h2 className="mb-4 text-sm font-semibold uppercase tracking-wide text-text-secondary">
              Informações básicas
            </h2>
            <dl className="space-y-4">
              {usuario.nome && (
                <div>
                  <dt className="text-xs text-text-secondary">Nome</dt>
                  <dd className="mt-0.5 text-sm text-text-primary">{usuario.nome}</dd>
                </div>
              )}
              {canSeeSensitive && (
                <div>
                  <dt className="text-xs text-text-secondary">Email</dt>
                  <dd className="mt-0.5 text-sm text-text-primary">{usuario.email}</dd>
                </div>
              )}
              <div className="flex flex-wrap items-start gap-6">
                <div>
                  <dt className="text-xs text-text-secondary">Situação</dt>
                  <dd className="mt-0.5">
                    <SituacaoBadge
                      bloqueado={usuario.bloqueado}
                      pendenteAtivacao={usuario.pendente_ativacao}
                    />
                  </dd>
                </div>
                {usuario.status_membro && (
                  <div>
                    <dt className="text-xs text-text-secondary">Status</dt>
                    <dd className="mt-0.5">
                      <StatusMembroBadge status={usuario.status_membro} />
                    </dd>
                  </div>
                )}
              </div>
            </dl>
          </div>

          {canSeeSensitive ? (
            <div className="rounded-xl border border-white/10 bg-surface p-6">
              <h2 className="mb-4 text-sm font-semibold uppercase tracking-wide text-text-secondary">
                Dados do membro
              </h2>
              <dl className="grid gap-4 sm:grid-cols-2">
                <div>
                  <dt className="text-xs text-text-secondary">ID DeMolay</dt>
                  <dd className="mt-0.5 text-sm text-text-primary">{usuario.id_de_molay ?? '—'}</dd>
                </div>
                <div>
                  <dt className="text-xs text-text-secondary">Data de nascimento</dt>
                  <dd className="mt-0.5 text-sm text-text-primary">
                    {formatDate(usuario.data_nascimento)}
                  </dd>
                </div>
                <div>
                  <dt className="text-xs text-text-secondary">Data de iniciação</dt>
                  <dd className="mt-0.5 text-sm text-text-primary">
                    {formatDate(usuario.data_iniciacao)}
                  </dd>
                </div>
                <div>
                  <dt className="text-xs text-text-secondary">Data de elevação</dt>
                  <dd className="mt-0.5 text-sm text-text-primary">
                    {formatDate(usuario.data_elevacao)}
                  </dd>
                </div>
              </dl>
            </div>
          ) : (
            <div className="flex items-center gap-2 rounded-xl border border-white/10 bg-surface px-5 py-4 text-sm text-text-secondary">
              <InfoOutlined fontSize="small" />
              Informações restritas
            </div>
          )}

          <div className="rounded-xl border border-white/10 bg-surface p-6">
            {canEditRoles ? (
              <UsuarioRolesEditor
                titulo="Perfis"
                username={usuario.username}
                rolesAtuais={rolesAtribuidas.success ? rolesAtribuidas.data : []}
                rolesDisponiveis={rolesDisponiveis.success ? rolesDisponiveis.data.content : []}
                isSuperuser={me.superuser}
              />
            ) : (
              <>
                <h2 className="mb-4 text-sm font-semibold uppercase tracking-wide text-text-secondary">
                  Perfis
                </h2>
                <div className="flex flex-wrap gap-2">
                  {rolesAtribuidas.success && rolesAtribuidas.data.length > 0 ? (
                    rolesAtribuidas.data.map(role => (
                      <span
                        key={role.id}
                        className="rounded-full bg-brand-primary/10 px-3 py-1 text-xs font-medium text-brand-primary"
                      >
                        {role.nome}
                      </span>
                    ))
                  ) : (
                    <p className="text-sm text-text-secondary">Nenhum perfil atribuído.</p>
                  )}
                </div>
              </>
            )}
          </div>
        </div>
      </div>
    </main>
  )
}
