import { redirect } from 'next/navigation'

import { PageHeader } from '@/components/app/page-header'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { listarRoles } from '../../perfis/_actions'
import { UsuarioForm } from '../_components/usuario-form'

export default async function NovoUsuarioPage() {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.USUARIO_CRIAR)) redirect('/configuracoes/usuarios')

  const rolesResult = await listarRoles(0, 500)
  const roles = rolesResult.success ? rolesResult.data.content : []

  const callerPodeAtribuirRole = me.superuser || hasAuthority(me, Permissions.USUARIO_ATRIBUIR_ROLE)

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <PageHeader
          breadcrumbs={[
            { label: 'Configurações', href: '/configuracoes' },
            { label: 'Usuários', href: '/configuracoes/usuarios' },
            { label: 'Novo usuário' },
          ]}
          backHref="/configuracoes/usuarios"
          title="Novo Usuário"
          description="O usuário receberá um email para definir sua senha."
        />
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <UsuarioForm
            roles={roles}
            isSuperuser={me.superuser}
            callerPodeAtribuirRole={callerPodeAtribuirRole}
          />
        </div>
      </div>
    </main>
  )
}
