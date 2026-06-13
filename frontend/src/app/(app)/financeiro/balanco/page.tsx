import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { consultarResumo, listarTotaisPorCategoria } from '../_actions'
import { BalancoCategoriaCard } from '../_components/balanco-categoria-card'
import { ResumoCard } from '../_components/resumo-card'
import { mesValidoOuAtual } from '../_utils'

type SearchParams = Promise<{
  mes?: string
}>

export default async function BalancoPage({ searchParams }: { searchParams: SearchParams }) {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FINANCEIRO_LER_TUDO)) redirect('/')

  const params = await searchParams
  const mes = mesValidoOuAtual(params.mes)

  const [resumoResult, receitasResult, despesasResult] = await Promise.all([
    consultarResumo(mes),
    listarTotaisPorCategoria('ENTRADA', mes),
    listarTotaisPorCategoria('SAIDA', mes),
  ])

  const erro = !resumoResult.success
    ? resumoResult.error
    : !receitasResult.success
      ? receitasResult.error
      : !despesasResult.success
        ? despesasResult.error
        : null

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs
        items={[{ label: 'Gestão Financeira', href: '/financeiro' }, { label: 'Balanço mensal' }]}
      />
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-text-primary">Balanço mensal</h1>
        <p className="mt-1 text-sm text-text-secondary">Receitas e despesas do mês por categoria</p>
      </div>

      {erro && (
        <div
          role="alert"
          className="mb-4 rounded-lg bg-error/10 p-3 text-sm text-error"
        >
          {erro.message}
        </div>
      )}

      <div className="space-y-4 md:space-y-6">
        {resumoResult.success && (
          <ResumoCard
            resumo={resumoResult.data}
            mes={mes}
            basePath="/financeiro/balanco"
            variant="mes"
          />
        )}

        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 md:gap-6">
          {receitasResult.success && (
            <BalancoCategoriaCard
              titulo="Receitas por categoria"
              tipo="ENTRADA"
              totais={receitasResult.data}
              mes={mes}
              cor="success"
            />
          )}
          {despesasResult.success && (
            <BalancoCategoriaCard
              titulo="Despesas por categoria"
              tipo="SAIDA"
              totais={despesasResult.data}
              mes={mes}
              cor="error"
            />
          )}
        </div>
      </div>
    </main>
  )
}
