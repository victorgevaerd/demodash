import { redirect } from 'next/navigation'

import { PageHeader } from '@/components/app/page-header'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { listarMembros } from '../_actions'
import { EventoForm } from '../_components/evento-form'

export default async function NovoEventoPage() {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.CALENDARIO_CRIAR)) redirect('/calendario')

  const membrosResult = await listarMembros()
  const membros = membrosResult.success ? membrosResult.data : []

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <PageHeader
          breadcrumbs={[{ label: 'Calendário', href: '/calendario' }, { label: 'Novo evento' }]}
          backHref="/calendario"
          title="Novo Evento"
        />
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <EventoForm
            mode="criar"
            membros={membros}
            creatorMembroId={me.membroId}
          />
        </div>
      </div>
    </main>
  )
}
