import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { consultarResumo } from './_actions'
import { FiltrosBar } from './_components/filtros-bar'
import { GraficoCategoria } from './_components/grafico-categoria'
import { GraficoMensal } from './_components/grafico-mensal'
import { ImprimirButton } from './_components/imprimir-button'
import { KpiCards } from './_components/kpi-cards'

type SearchParams = Promise<{
  dataInicio?: string
  dataFim?: string
  tipo?: string
  categoria?: string
}>

export default async function TransparenciaPage({ searchParams }: { searchParams: SearchParams }) {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.TRANSPARENCIA_LER)) redirect('/')

  const params = await searchParams
  const result = await consultarResumo({
    dataInicio: params.dataInicio,
    dataFim: params.dataFim,
    tipo: params.tipo,
    categoria: params.categoria,
  })

  const resumo = result.success
    ? result.data
    : { totalEntradas: 0, totalSaidas: 0, saldo: 0, porCategoria: [], serieMensal: [] }

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs items={[{ label: 'Transparência' }]} />

      <div className="mb-6 flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">Transparência</h1>
          <p className="mt-1 text-sm text-text-secondary">
            Dashboard financeiro do Capítulo — somente leitura
          </p>
        </div>
        <ImprimirButton />
      </div>

      <div className="mb-6 print:hidden">
        <FiltrosBar
          dataInicio={params.dataInicio}
          dataFim={params.dataFim}
          tipo={params.tipo}
          categoria={params.categoria}
        />
      </div>

      {!result.success && (
        <div
          role="alert"
          className="mb-4 rounded-lg bg-error/10 p-3 text-sm text-error"
        >
          {result.error.message}
        </div>
      )}

      <div className="space-y-6">
        <KpiCards
          totalEntradas={resumo.totalEntradas}
          totalSaidas={resumo.totalSaidas}
          saldo={resumo.saldo}
        />

        <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
          <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
            <h2 className="mb-4 text-base font-semibold text-text-primary">Por Categoria</h2>
            <GraficoCategoria porCategoria={resumo.porCategoria} />
          </div>

          <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
            <h2 className="mb-4 text-base font-semibold text-text-primary">Evolução Mensal</h2>
            <GraficoMensal serieMensal={resumo.serieMensal} />
          </div>
        </div>
      </div>
    </main>
  )
}
