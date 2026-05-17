import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { getMeFromSession } from '@/utils/auth-server'

import { UsuarioFab, UsuarioListActions, UsuarioListClient } from './_components/usuario-list'

export default async function UsuariosPage() {
  const me = await getMeFromSession()
  if (!me) redirect('/login')
  if (!hasAuthority(me, Permissions.USUARIO_LISTAR)) redirect('/configuracoes')

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs
        items={[{ label: 'Configurações', href: '/configuracoes' }, { label: 'Usuários' }]}
      />
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">Usuários</h1>
          <p className="mt-1 text-sm text-text-secondary">Gerenciar contas de acesso ao sistema</p>
        </div>
        <UsuarioListActions me={me} />
      </div>

      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <UsuarioListClient me={me} />
      </div>

      <UsuarioFab me={me} />
    </main>
  )
}
