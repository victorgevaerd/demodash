import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { getMeFromSession } from '@/utils/auth-server'

import { listarPermissions } from '../_actions'
import { RoleForm } from '../_components/role-form'

export default async function NovoPerfilPage() {
  const me = await getMeFromSession()
  if (!me) redirect('/login')
  if (!hasAuthority(me, Permissions.ROLE_CRIAR)) redirect('/configuracoes/perfis')

  const permissionsResult = await listarPermissions()
  if (!permissionsResult.success) redirect('/configuracoes/perfis')
  const permissions = permissionsResult.data

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <div className="mb-6">
          <Breadcrumbs
            items={[
              { label: 'Configurações', href: '/configuracoes' },
              { label: 'Perfis', href: '/configuracoes/perfis' },
              { label: 'Novo perfil' },
            ]}
          />
          <Link
            href="/configuracoes/perfis"
            className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
          >
            <ArrowBackOutlined fontSize="small" /> Voltar
          </Link>
          <h1 className="text-2xl font-bold text-text-primary">Novo Perfil</h1>
        </div>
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
