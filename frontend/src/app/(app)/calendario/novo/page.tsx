import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { EventoForm } from '../_components/evento-form'

export default async function NovoEventoPage() {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.CALENDARIO_CRIAR)) redirect('/calendario')

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <div className="mb-6">
          <Breadcrumbs
            items={[{ label: 'Calendário', href: '/calendario' }, { label: 'Novo evento' }]}
          />
          <Link
            href="/calendario"
            className="mb-4 inline-flex items-center gap-1 text-sm text-text-secondary hover:text-text-primary"
          >
            <ArrowBackOutlined fontSize="small" /> Voltar
          </Link>
          <h1 className="text-2xl font-bold text-text-primary">Novo Evento</h1>
        </div>
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <EventoForm mode="criar" />
        </div>
      </div>
    </main>
  )
}
