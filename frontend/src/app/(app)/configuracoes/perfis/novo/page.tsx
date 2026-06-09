import { redirect } from 'next/navigation'

import { PageHeader } from '@/components/app/page-header'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { listarPermissions } from '../_actions'
import { RoleForm } from '../_components/role-form'

export default async function NovoPerfilPage() {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.ROLE_CRIAR)) redirect('/configuracoes/perfis')

  const permissionsResult = await listarPermissions()
  if (!permissionsResult.success) redirect('/configuracoes/perfis')
  const permissions = permissionsResult.data

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <PageHeader
          breadcrumbs={[
            { label: 'Configurações', href: '/configuracoes' },
            { label: 'Perfis', href: '/configuracoes/perfis' },
            { label: 'Novo perfil' },
          ]}
          backHref="/configuracoes/perfis"
          title="Novo Perfil"
        />
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <RoleForm
            mode="criar"
            permissions={permissions}
            isSuperuser={me.superuser}
          />
        </div>
      </div>
    </main>
  )
}
