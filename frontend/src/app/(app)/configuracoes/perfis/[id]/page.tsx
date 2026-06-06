import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import EditOutlined from '@mui/icons-material/EditOutlined'
import Link from 'next/link'
import { notFound, redirect } from 'next/navigation'

import { listarUsuarios } from '@/app/(app)/configuracoes/usuarios/_actions'
import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions, SystemPermissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { buscarRole, listarUsuariosDoRole } from '../_actions'
import { RoleUsuariosEditor } from '../_components/role-usuarios-editor'
import type { UsuarioResumo } from '../_types'

export default async function PerfilDetailPage({
  params,
}: Readonly<{ params: Promise<{ id: string }> }>) {
  const { id } = await params
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.ROLE_LISTAR)) redirect('/configuracoes')

  const [roleResult, usuariosDoRoleResult, todosUsuariosResult] = await Promise.all([
    buscarRole(id),
    listarUsuariosDoRole(id),
    listarUsuarios(0, 500),
  ])

  if (!roleResult.success) {
    if (roleResult.error.status_code === 404) notFound()
    redirect('/configuracoes/perfis')
  }

  const role = roleResult.data
  const roleHasSystemPermissions =
    role.permissions?.some(p => SystemPermissions.has(p.nome as never)) ?? true
  const canListUsers = me.superuser || hasAuthority(me, Permissions.USUARIO_LISTAR)
  const canEditUsers =
    (me.superuser || hasAuthority(me, Permissions.USUARIO_ATRIBUIR_ROLE)) &&
    (me.superuser || !roleHasSystemPermissions)

  const usuariosDoRole: UsuarioResumo[] = usuariosDoRoleResult.success
    ? usuariosDoRoleResult.data
    : []
  const todosUsuarios: UsuarioResumo[] = todosUsuariosResult.success
    ? todosUsuariosResult.data.content.map(u => ({
        id: u.id,
        username: u.username,
        ativo: u.ativo,
      }))
    : []

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <div className="mb-6">
          <Breadcrumbs
            items={[
              { label: 'Configurações', href: '/configuracoes' },
              { label: 'Perfis', href: '/configuracoes/perfis' },
              { label: role.nome },
            ]}
          />
          <Link
            href="/configuracoes/perfis"
            className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
          >
            <ArrowBackOutlined fontSize="small" /> Voltar
          </Link>
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div className="flex flex-wrap items-center gap-2">
              <h1 className="text-2xl font-bold text-text-primary">{role.nome}</h1>
              {role.sistema && (
                <span className="rounded bg-yellow-500/20 px-1.5 py-0.5 text-xs text-yellow-400">
                  Sistema
                </span>
              )}
              {role.padrao && (
                <span className="rounded bg-action-primary/20 px-1.5 py-0.5 text-xs text-action-primary">
                  Padrão
                </span>
              )}
            </div>
            {hasAuthority(me, Permissions.ROLE_EDITAR) && (me.superuser || !role.sistema) && (
              <Link
                href={`/configuracoes/perfis/${role.id}/editar`}
                className="inline-flex items-center gap-1.5 rounded-lg border border-white/10 px-3 py-1.5 text-sm text-text-secondary transition-colors hover:bg-white/5 hover:text-text-primary"
              >
                <EditOutlined fontSize="small" />
                Editar
              </Link>
            )}
          </div>
        </div>

        <div className="space-y-4">
          <div className="rounded-xl border border-white/10 bg-surface p-6">
            <h2 className="mb-4 text-sm font-semibold uppercase tracking-wide text-text-secondary">
              Informações
            </h2>
            <dl className="space-y-4">
              {role.descricao && (
                <div>
                  <dt className="text-xs text-text-secondary">Descrição</dt>
                  <dd className="mt-0.5 text-sm text-text-primary">{role.descricao}</dd>
                </div>
              )}
              <div>
                <dt className="text-xs text-text-secondary">Permissões</dt>
                <dd className="mt-1.5">
                  {!role.permissions ? (
                    <p className="text-sm text-text-secondary">Informações restritas.</p>
                  ) : role.permissions.length === 0 ? (
                    <p className="text-sm text-text-secondary">Nenhuma permissão atribuída.</p>
                  ) : (
                    <div className="flex flex-wrap gap-1.5">
                      {role.permissions.map(p => (
                        <span
                          key={p.id}
                          className={`rounded px-2 py-0.5 text-xs ${
                            p.sistema
                              ? 'bg-yellow-500/20 text-yellow-400'
                              : 'bg-white/10 text-text-secondary'
                          }`}
                        >
                          {p.nome}
                        </span>
                      ))}
                    </div>
                  )}
                </dd>
              </div>
            </dl>
          </div>

          {canListUsers && (
            <div className="rounded-xl border border-white/10 bg-surface p-6">
              {canEditUsers ? (
                <RoleUsuariosEditor
                  titulo="Usuários"
                  roleId={role.id}
                  usuariosAtuais={usuariosDoRole}
                  usuariosDisponiveis={todosUsuarios}
                />
              ) : (
                <>
                  <h2 className="mb-4 text-sm font-semibold uppercase tracking-wide text-text-secondary">
                    Usuários
                  </h2>
                  {roleHasSystemPermissions && !me.superuser && (
                    <p className="mb-3 text-xs text-text-secondary">
                      Apenas superusuários podem alterar usuários deste perfil.
                    </p>
                  )}
                  <div className="flex flex-wrap gap-2">
                    {usuariosDoRole.length > 0 ? (
                      usuariosDoRole.map(u => (
                        <span
                          key={u.id}
                          className="rounded-full bg-brand-primary/10 px-3 py-1 text-xs font-medium text-brand-primary"
                        >
                          {u.username}
                        </span>
                      ))
                    ) : (
                      <p className="text-sm text-text-secondary">Nenhum usuário atribuído.</p>
                    )}
                  </div>
                </>
              )}
            </div>
          )}
        </div>
      </div>
    </main>
  )
}
