import { notFound, redirect } from 'next/navigation'

import { PageHeader } from '@/components/app/page-header'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { buscarEvento, listarMembros } from '../../_actions'
import { EventoForm } from '../../_components/evento-form'

export default async function EditarEventoPage({
  params,
}: Readonly<{ params: Promise<{ id: string }> }>) {
  const { id } = await params
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.CALENDARIO_EDITAR)) redirect('/calendario')

  const [result, membrosResult] = await Promise.all([buscarEvento(id), listarMembros()])
  if (!result.success) notFound()

  const evento = result.data
  const membros = membrosResult.success ? membrosResult.data : []

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <PageHeader
          breadcrumbs={[{ label: 'Calendário', href: '/calendario' }, { label: 'Editar evento' }]}
          backHref="/calendario"
          title="Editar Evento"
        />
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <EventoForm
            mode="editar"
            eventoId={id}
            membros={membros}
            creatorMembroId={me.membroId}
            initialData={{
              titulo: evento.titulo,
              descricao: evento.descricao,
              tipo: evento.tipo,
              dataInicio: evento.data_inicio,
              dataFim: evento.data_fim,
              diaInteiro: evento.dia_inteiro,
              local: evento.local,
              participantesIds: evento.participantes_ids,
            }}
          />
        </div>
      </div>
    </main>
  )
}
