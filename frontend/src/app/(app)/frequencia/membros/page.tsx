import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { FrequenciaMembrosList } from './_components/frequencia-membros-list'

export default async function FrequenciaMembrosPage() {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FREQUENCIA_LER_TODOS)) redirect('/frequencia')

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs items={[{ label: 'Frequência', href: '/frequencia' }, { label: 'Membros' }]} />
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-text-primary">Frequência dos Membros</h1>
        <p className="mt-1 text-sm text-text-secondary">Resumo de presença de todos os membros</p>
      </div>

      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <FrequenciaMembrosList />
      </div>
    </main>
  )
}
