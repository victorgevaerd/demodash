import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { abaValidaOuPadrao, GraficosTabs } from '../_components/graficos-tabs'
import { datasetRoscaValidoOuPadrao } from '../_components/tab-rosca'
import { mesValidoOuAtual } from '../_utils'

type SearchParams = Promise<{
  tab?: string
  dataset?: string
  mes?: string
}>

export default async function GraficosPage({ searchParams }: { searchParams: SearchParams }) {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FINANCEIRO_LER_TUDO)) redirect('/')

  const params = await searchParams

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs
        items={[{ label: 'Gestão Financeira', href: '/financeiro' }, { label: 'Gráficos' }]}
      />
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-text-primary">Gráficos</h1>
        <p className="mt-1 text-sm text-text-secondary">Visão gráfica das finanças</p>
      </div>

      <GraficosTabs
        abaInicial={abaValidaOuPadrao(params.tab)}
        datasetRoscaInicial={datasetRoscaValidoOuPadrao(params.dataset)}
        mes={mesValidoOuAtual(params.mes)}
      />
    </main>
  )
}
