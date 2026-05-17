import AddOutlined from '@mui/icons-material/AddOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { getMeFromSession } from '@/utils/auth-server'

import { RoleListClient } from './_components/role-list-client'

export default async function PerfisPage() {
  const me = await getMeFromSession()
  if (!me) redirect('/login')
  if (!hasAuthority(me, Permissions.ROLE_LISTAR)) redirect('/configuracoes')

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs
        items={[{ label: 'Configurações', href: '/configuracoes' }, { label: 'Perfis' }]}
      />
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">Perfis</h1>
          <p className="mt-1 text-sm text-text-secondary">Gerenciar perfis de acesso</p>
        </div>
        {hasAuthority(me, Permissions.ROLE_CRIAR) && (
          <Link
            href="/configuracoes/perfis/novo"
            className="hidden items-center gap-2 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 md:flex"
          >
            <AddOutlined fontSize="small" />
            Novo Perfil
          </Link>
        )}
      </div>

      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <RoleListClient me={me} />
      </div>

      {hasAuthority(me, Permissions.ROLE_CRIAR) && (
        <Link
          href="/configuracoes/perfis/novo"
          className="fixed bottom-20 right-4 flex h-14 w-14 items-center justify-center rounded-full bg-action-primary text-white shadow-lg md:hidden"
          aria-label="Novo perfil"
        >
          <AddOutlined />
        </Link>
      )}
    </main>
  )
}
