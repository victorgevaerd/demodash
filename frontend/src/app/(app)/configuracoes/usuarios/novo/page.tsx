import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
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
        <div className="mb-6">
          <Breadcrumbs
            items={[
              { label: 'Configurações', href: '/configuracoes' },
              { label: 'Usuários', href: '/configuracoes/usuarios' },
              { label: 'Novo usuário' },
            ]}
          />
          <Link
            href="/configuracoes/usuarios"
            className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
          >
            <ArrowBackOutlined fontSize="small" /> Voltar
          </Link>
          <h1 className="text-2xl font-bold text-text-primary">Novo Usuário</h1>
          <p className="mt-1 text-sm text-text-secondary">
            O usuário receberá um email para definir sua senha.
          </p>
        </div>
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
