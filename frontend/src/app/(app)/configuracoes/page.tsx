import SecurityOutlined from '@mui/icons-material/SecurityOutlined'
import { env } from 'env.mts'
import { cookies } from 'next/headers'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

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

export default async function ConfiguracoesPage() {
  const me = await getMe()
  if (!me) redirect('/login')

  if (!hasAuthority(me, Permissions.ROLE_LISTAR)) redirect('/')

  return (
    <main className="p-4 md:p-8">
      <h1 className="mb-1 text-2xl font-bold text-text-primary">Configurações</h1>
      <p className="mb-8 text-sm text-text-secondary">Administração do sistema</p>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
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
      </div>
    </main>
  )
}
