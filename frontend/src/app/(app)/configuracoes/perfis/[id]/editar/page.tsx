import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import { env } from 'env.mts'
import { cookies } from 'next/headers'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import { RoleForm } from '../../_components/role-form'
import type { PermissionItem, RoleItem } from '../../_types'

async function getToken(): Promise<string | undefined> {
  const cookieStore = await cookies()
  return cookieStore.get('session')?.value
}

async function getMe(token: string): Promise<MeData | null> {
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

export default async function EditarPerfilPage({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params
  const token = await getToken()
  if (!token) redirect('/login')

  const me = await getMe(token)
  if (!me) redirect('/login')
  if (!hasAuthority(me, Permissions.ROLE_EDITAR)) redirect('/configuracoes/perfis')

  const [roleRes, permissionsRes] = await Promise.all([
    fetch(`${env.SERVER_API_URL}/v1/roles/${id}`, {
      headers: { Cookie: `SESSION=${token}` },
      cache: 'no-store',
    }),
    fetch(`${env.SERVER_API_URL}/v1/permissions`, {
      headers: { Cookie: `SESSION=${token}` },
      cache: 'no-store',
    }),
  ])

  if (!roleRes.ok) redirect('/configuracoes/perfis')

  const role = (await roleRes.json()) as RoleItem
  const permissions: PermissionItem[] = permissionsRes.ok
    ? ((await permissionsRes.json()) as PermissionItem[])
    : []

  return (
    <main className="p-4 md:p-8">
      <div className="mb-6">
        <Link
          href="/configuracoes/perfis"
          className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
        >
          <ArrowBackOutlined fontSize="small" /> Voltar
        </Link>
        <h1 className="text-2xl font-bold text-text-primary">Editar Perfil</h1>
      </div>
      <div className="mx-auto max-w-2xl rounded-xl border border-white/10 bg-surface p-6">
        {role.sistema ? (
          <div
            role="alert"
            className="rounded-lg bg-blue-500/10 p-4 text-sm text-blue-400"
          >
            Este perfil é do sistema e não pode ser editado via interface.
          </div>
        ) : (
          <RoleForm
            mode="editar"
            roleId={id}
            initialData={{
              nome: role.nome,
              descricao: role.descricao,
              permissionIds: role.permissions.map(p => p.id),
            }}
            permissions={permissions}
            isSuperuser={me.superuser}
          />
        )}
      </div>
    </main>
  )
}
