import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { buscarUsuario } from '@/app/(app)/configuracoes/usuarios/_actions'
import { getMeFromSession } from '@/utils/auth-server'

import { PerfilForm } from './_components/perfil-form'

export default async function EditarPerfilPage() {
  const me = await getMeFromSession()
  if (!me) redirect('/login')

  const result = await buscarUsuario(me.username)
  if (!result.success) redirect('/perfil')
  const usuario = result.data

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-lg">
        <div className="mb-6">
          <Link
            href="/perfil"
            className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
          >
            <ArrowBackOutlined fontSize="small" /> Voltar
          </Link>
          <h1 className="text-2xl font-bold text-text-primary">Editar Perfil</h1>
        </div>
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <PerfilForm
            currentUsername={usuario.username}
            currentEmail={usuario.email}
            currentNome={usuario.nome ?? ''}
            currentDataNascimento={usuario.data_nascimento ?? ''}
          />
        </div>
      </div>
    </main>
  )
}
