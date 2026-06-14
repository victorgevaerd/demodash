import { notFound, redirect } from 'next/navigation'

import { buscarUsuario } from '@/app/(app)/configuracoes/usuarios/_actions'
import { PageHeader } from '@/components/app/page-header'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { EditarUsuarioForm } from './_components/editar-usuario-form'

type Props = { params: Promise<{ username: string }> }

export default async function EditarUsuarioPage({ params }: Readonly<Props>) {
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
      <div className="mx-auto max-w-2xl">
        <PageHeader
          breadcrumbs={[
            { label: 'Configurações', href: '/configuracoes' },
            { label: 'Usuários', href: '/configuracoes/usuarios' },
            { label: `Editar ${usuario.username}` },
          ]}
          backHref={`/usuarios/${encodeURIComponent(username)}`}
          title={`Editar ${usuario.username}`}
        />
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
