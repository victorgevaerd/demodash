import AddOutlined from '@mui/icons-material/AddOutlined'
import { env } from 'env.mts'
import { cookies } from 'next/headers'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import { RoleListClient } from './_components/role-list-client'

async function getMe(): Promise<MeData | null> {
  const cookieStore = await cookies()
  const token = cookieStore.get('session')?.value
  if (!token) return null
  try {
    const res = await fetch(`${env.SERVER_API_URL}/v1/me`, {
      headers: { Cookie: `SESSION=${token}` },
      cache: 'no-store',
    })
    if (!res.ok) return null
    return (await res.json()) as MeData
  } catch {
    return null
  }
}

export default async function PerfisPage() {
  const me = await getMe()
  if (!me) redirect('/login')
  if (!hasAuthority(me, Permissions.ROLE_LISTAR)) redirect('/configuracoes')

  return (
    <main className="p-4 md:p-8">
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">Perfis</h1>
          <p className="mt-1 text-sm text-text-secondary">Gerenciar perfis de acesso</p>
        </div>
        {hasAuthority(me, Permissions.ROLE_CRIAR) && (
          <Link
            href="/configuracoes/perfis/novo"
            className="hidden items-center gap-2 rounded-lg bg-brand-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-brand-primary/90 md:flex"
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
          className="fixed bottom-20 right-4 flex h-14 w-14 items-center justify-center rounded-full bg-brand-primary text-white shadow-lg md:hidden"
          aria-label="Novo perfil"
        >
          <AddOutlined />
        </Link>
      )}
    </main>
  )
}
