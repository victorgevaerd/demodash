import { notFound, redirect } from 'next/navigation'

import { PageHeader } from '@/components/app/page-header'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { getFrequenciaMembro } from '../../_actions'
import { HistoricoFrequenciaCard } from '../../_components/historico-frequencia'

export default async function FrequenciaMembroPage({
  params,
}: Readonly<{ params: Promise<{ membroId: string }> }>) {
  const { membroId } = await params
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FREQUENCIA_LER_TODOS)) redirect('/frequencia')

  const result = await getFrequenciaMembro(membroId)
  if (!result.success) {
    if (result.error.status_code === 404) notFound()
    redirect('/frequencia/membros')
  }

  const dados = result.data

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <PageHeader
          breadcrumbs={[
            { label: 'Frequência', href: '/frequencia' },
            { label: 'Membros', href: '/frequencia/membros' },
            { label: dados.membro_nome },
          ]}
          backHref="/frequencia/membros"
          title={dados.membro_nome}
          description="Histórico de presença em eventos e sessões"
        />
        <HistoricoFrequenciaCard dados={dados} />
      </div>
    </main>
  )
}
