import EditOutlined from '@mui/icons-material/EditOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { buscarUsuario } from '@/app/(app)/configuracoes/usuarios/_actions'
import { getMeFromSession } from '@/utils/auth-server'
import { formatDate } from '@/utils/formatters'

export default async function PerfilPage() {
  const me = await getMeFromSession()
  if (!me) redirect('/login')

  const result = await buscarUsuario(me.username)
  if (!result.success) redirect('/login')
  const usuario = result.data

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <div className="mb-6 flex flex-wrap items-start justify-between gap-3">
          <div>
            <h1 className="text-2xl font-bold text-text-primary">Meu Perfil</h1>
            <p className="mt-1 text-sm text-text-secondary">Visualize e edite suas informações</p>
          </div>
          <Link
            href="/perfil/editar"
            className="inline-flex items-center gap-2 rounded-lg bg-brand-primary px-4 py-2 text-sm font-medium text-white hover:bg-brand-primary/90"
          >
            <EditOutlined fontSize="small" />
            Editar perfil
          </Link>
        </div>

        <div className="space-y-4">
          <div className="rounded-xl border border-white/10 bg-surface p-6">
            <h2 className="mb-4 text-sm font-semibold uppercase tracking-wide text-text-secondary">
              Informações da conta
            </h2>
            <dl className="space-y-4">
              <div>
                <dt className="text-xs text-text-secondary">Nome de usuário</dt>
                <dd className="mt-0.5 text-sm text-text-primary">{usuario.username}</dd>
              </div>
              <div>
                <dt className="text-xs text-text-secondary">Email</dt>
                <dd className="mt-0.5 text-sm text-text-primary">{usuario.email}</dd>
              </div>
            </dl>
          </div>

          <div className="rounded-xl border border-white/10 bg-surface p-6">
            <h2 className="mb-4 text-sm font-semibold uppercase tracking-wide text-text-secondary">
              Dados pessoais
            </h2>
            <dl className="grid gap-4 sm:grid-cols-2">
              <div className="sm:col-span-2">
                <dt className="text-xs text-text-secondary">Nome completo</dt>
                <dd className="mt-0.5 text-sm text-text-primary">{usuario.nome ?? '—'}</dd>
              </div>
              <div>
                <dt className="text-xs text-text-secondary">Data de nascimento</dt>
                <dd className="mt-0.5 text-sm text-text-primary">
                  {formatDate(usuario.data_nascimento)}
                </dd>
              </div>
              <div>
                <dt className="text-xs text-text-secondary">ID DeMolay</dt>
                <dd className="mt-0.5 text-sm text-text-primary">{usuario.id_de_molay ?? '—'}</dd>
              </div>
              <div>
                <dt className="text-xs text-text-secondary">Data de iniciação</dt>
                <dd className="mt-0.5 text-sm text-text-primary">
                  {formatDate(usuario.data_iniciacao)}
                </dd>
              </div>
              {usuario.data_elevacao && (
                <div>
                  <dt className="text-xs text-text-secondary">Data de elevação</dt>
                  <dd className="mt-0.5 text-sm text-text-primary">
                    {formatDate(usuario.data_elevacao)}
                  </dd>
                </div>
              )}
            </dl>
          </div>
        </div>
      </div>
    </main>
  )
}
