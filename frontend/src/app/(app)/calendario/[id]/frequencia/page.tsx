import { notFound, redirect } from 'next/navigation'

import { PageHeader } from '@/components/app/page-header'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { getChamadaEvento } from './_actions'
import { ChamadaForm } from './_components/chamada-form'

export default async function RegistrarPresencaPage({
  params,
}: Readonly<{ params: Promise<{ id: string }> }>) {
  const { id } = await params
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FREQUENCIA_REGISTRAR)) redirect(`/calendario`)

  const result = await getChamadaEvento(id)
  if (!result.success) {
    if (result.error.status_code === 404) notFound()
    redirect('/calendario')
  }

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <PageHeader
          breadcrumbs={[
            { label: 'Calendário', href: '/calendario' },
            { label: 'Registrar presença' },
          ]}
          backHref="/calendario"
          title="Registrar Presença"
          description="Marque os membros presentes e ausentes neste evento."
        />
        <ChamadaForm
          eventoId={id}
          chamadaInicial={result.data}
        />
      </div>
    </main>
  )
}
