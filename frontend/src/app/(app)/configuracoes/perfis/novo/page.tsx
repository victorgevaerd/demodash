import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import { env } from 'env.mts'
import { cookies } from 'next/headers'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import { RoleForm } from '../_components/role-form'
import type { PermissionItem } from '../_types'

async function getSessionData(): Promise<{ me: MeData | null; token: string | undefined }> {
  const cookieStore = await cookies()
  const token = cookieStore.get('session')?.value
  if (!token) return { me: null, token: undefined }
  try {
    const res = await fetch(`${env.SERVER_API_URL}/v1/me`, {
      headers: { Cookie: `SESSION=${token}` },
      cache: 'no-store',
    })
    if (!res.ok) return { me: null, token }
    const me = (await res.json()) as MeData
    return { me, token }
  } catch {
    return { me: null, token }
  }
}

async function getPermissions(token: string): Promise<PermissionItem[]> {
  try {
    const res = await fetch(`${env.SERVER_API_URL}/v1/permissions`, {
      headers: { Cookie: `SESSION=${token}` },
      cache: 'no-store',
    })
    if (!res.ok) return []
    return (await res.json()) as PermissionItem[]
  } catch {
    return []
  }
}

export default async function NovoPerfilPage() {
  const { me, token } = await getSessionData()
  if (!me || !token) redirect('/login')
  if (!hasAuthority(me, Permissions.ROLE_CRIAR)) redirect('/configuracoes/perfis')

  const permissions = await getPermissions(token)

  return (
    <main className="p-4 md:p-8">
      <div className="mb-6">
        <Link
          href="/configuracoes/perfis"
          className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
        >
          <ArrowBackOutlined fontSize="small" /> Voltar
        </Link>
        <h1 className="text-2xl font-bold text-text-primary">Novo Perfil</h1>
      </div>
      <div className="mx-auto max-w-2xl rounded-xl border border-white/10 bg-surface p-6">
        <RoleForm
          mode="criar"
          permissions={permissions}
          isSuperuser={me.superuser}
        />
      </div>
    </main>
  )
}
