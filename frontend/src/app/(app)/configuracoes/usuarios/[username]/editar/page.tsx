import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Link from 'next/link'
import { notFound, redirect } from 'next/navigation'

import { buscarUsuario } from '@/app/(app)/configuracoes/usuarios/_actions'
import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { EditarUsuarioForm } from './_components/editar-usuario-form'

type Props = { params: Promise<{ username: string }> }

export default async function EditarUsuarioPage({ params }: Props) {
  const me = await requireMe()

  const { username } = await params

  const result = await buscarUsuario(username)
  if (!result.success) notFound()
  const usuario = result.data

  const isSelf = me.id === usuario.id
  if (!isSelf && !hasAuthority(me, Permissions.USUARIO_EDITAR)) {
    redirect(`/usuarios/${encodeURIComponent(username)}`)
  }
  if (!me.superuser && usuario.superuser) {
    redirect(`/usuarios/${encodeURIComponent(username)}`)
  }

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-lg">
        <div className="mb-6">
          <Breadcrumbs
            items={[
              { label: 'Configurações', href: '/configuracoes' },
              { label: 'Usuários', href: '/configuracoes/usuarios' },
              { label: `Editar ${usuario.username}` },
            ]}
          />
          <Link
            href={`/usuarios/${encodeURIComponent(username)}`}
            className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
          >
            <ArrowBackOutlined fontSize="small" /> Voltar
          </Link>
          <h1 className="text-2xl font-bold text-text-primary">Editar {usuario.username}</h1>
        </div>
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <EditarUsuarioForm
            currentUsername={usuario.username}
            currentEmail={usuario.email ?? undefined}
            currentNome={usuario.nome ?? undefined}
            currentIdDeMolay={usuario.id_de_molay ?? undefined}
            currentDataNascimento={usuario.data_nascimento ?? undefined}
            currentDataIniciacao={usuario.data_iniciacao ?? undefined}
            currentDataElevacao={usuario.data_elevacao ?? undefined}
          />
        </div>
      </div>
    </main>
  )
}
