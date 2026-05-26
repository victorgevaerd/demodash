import PeopleOutlined from '@mui/icons-material/PeopleOutlined'
import SecurityOutlined from '@mui/icons-material/SecurityOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { getMeFromSession } from '@/utils/auth-server'

export default async function ConfiguracoesPage() {
  const me = await getMeFromSession()
  if (!me) redirect('/login')

  const podeVerPerfis = hasAuthority(me, Permissions.ROLE_LISTAR)
  const podeVerUsuarios = hasAuthority(me, Permissions.USUARIO_LISTAR)

  if (!podeVerPerfis && !podeVerUsuarios) redirect('/')

  return (
    <main className="p-4 md:p-8">
      <h1 className="mb-1 text-2xl font-bold text-text-primary">Configurações</h1>
      <p className="mb-8 text-sm text-text-secondary">Administração do sistema</p>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
        {podeVerPerfis && (
          <Link
            href="/configuracoes/perfis"
            className="flex items-start gap-4 rounded-xl border border-white/10 bg-surface p-5 transition-colors hover:border-white/20 hover:bg-white/5"
          >
            <div className="rounded-lg bg-brand-primary/10 p-2 text-brand-primary">
              <SecurityOutlined />
            </div>
            <div>
              <h2 className="font-semibold text-text-primary">Perfis</h2>
              <p className="mt-1 text-sm text-text-secondary">
                Gerenciar perfis de acesso e permissões
              </p>
            </div>
          </Link>
        )}

        {podeVerUsuarios && (
          <Link
            href="/configuracoes/usuarios"
            className="flex items-start gap-4 rounded-xl border border-white/10 bg-surface p-5 transition-colors hover:border-white/20 hover:bg-white/5"
          >
            <div className="rounded-lg bg-brand-primary/10 p-2 text-brand-primary">
              <PeopleOutlined />
            </div>
            <div>
              <h2 className="font-semibold text-text-primary">Usuários</h2>
              <p className="mt-1 text-sm text-text-secondary">
                Gerenciar contas de acesso ao sistema
              </p>
            </div>
          </Link>
        )}
      </div>
    </main>
  )
}
