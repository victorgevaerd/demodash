import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { buscarRole, listarPermissions } from '../../_actions'
import { RoleForm } from '../../_components/role-form'

export default async function EditarPerfilPage({
  params,
}: Readonly<{ params: Promise<{ id: string }> }>) {
  const { id } = await params
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.ROLE_EDITAR)) redirect('/configuracoes/perfis')

  const [roleResult, permissionsResult] = await Promise.all([buscarRole(id), listarPermissions()])

  if (!roleResult.success) redirect('/configuracoes/perfis')

  const role = roleResult.data
  const permissions = permissionsResult.success ? permissionsResult.data : []

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <div className="mb-6">
          <Breadcrumbs
            items={[
              { label: 'Configurações', href: '/configuracoes' },
              { label: 'Perfis', href: '/configuracoes/perfis' },
              { label: 'Editar perfil' },
            ]}
          />
          <Link
            href="/configuracoes/perfis"
            className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
          >
            <ArrowBackOutlined fontSize="small" /> Voltar
          </Link>
          <h1 className="text-2xl font-bold text-text-primary">Editar Perfil</h1>
        </div>
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          {role.sistema && !me.superuser ? (
            <div
              role="alert"
              className="rounded-lg bg-blue-500/10 p-4 text-sm text-blue-400"
            >
              Este perfil é do sistema e só pode ser editado por superusuários.
            </div>
          ) : (
            <RoleForm
              mode="editar"
              roleId={id}
              initialData={{
                nome: role.nome,
                descricao: role.descricao,
                padrao: role.padrao,
                permissionIds: role.permissions?.map(p => p.id) ?? [],
              }}
              permissions={permissions}
              isSuperuser={me.superuser}
            />
          )}
        </div>
      </div>
    </main>
  )
}
