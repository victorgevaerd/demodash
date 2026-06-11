import AddOutlined from '@mui/icons-material/AddOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { consultarResumo, listarTotaisPorCategoria, listarTransacoes } from './_actions'
import { BalancoMensalCard } from './_components/balanco-mensal-card'
import { DespesasPorCategoriaCard } from './_components/despesas-por-categoria-card'
import { MesSelector } from './_components/mes-selector'
import { ResumoCard } from './_components/resumo-card'
import { UltimasTransacoesCard } from './_components/ultimas-transacoes-card'
import { intervaloDoMes, mesValidoOuAtual } from './_utils'

type SearchParams = Promise<{
  mes?: string
}>

export default async function FinanceiroPage({ searchParams }: { searchParams: SearchParams }) {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FINANCEIRO_LER_TUDO)) redirect('/')

  const params = await searchParams
  const mes = mesValidoOuAtual(params.mes)
  const { inicio, fim } = intervaloDoMes(mes)

  const [resumoResult, despesasResult, transacoesResult] = await Promise.all([
    consultarResumo(mes),
    listarTotaisPorCategoria('SAIDA', mes),
    listarTransacoes({ dataInicio: inicio, dataFim: fim, size: 5 }),
  ])

  const canRegisterEntrada = hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_ENTRADA)
  const canRegisterSaida = hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_SAIDA)
  const canRegister = canRegisterEntrada || canRegisterSaida

  const erro = !resumoResult.success
    ? resumoResult.error
    : !despesasResult.success
      ? despesasResult.error
      : !transacoesResult.success
        ? transacoesResult.error
        : null

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs items={[{ label: 'Gestão Financeira' }]} />
      <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">Gestão Financeira</h1>
          <p className="mt-1 text-sm text-text-secondary">Resumo financeiro do mês</p>
        </div>
        <div className="flex items-center gap-3">
          <MesSelector mes={mes} />
          {canRegister && (
            <Link
              href="/financeiro/nova"
              className="hidden items-center gap-2 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 md:flex"
            >
              <AddOutlined fontSize="small" />
              Nova transação
            </Link>
          )}
        </div>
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
        {resumoResult.success && <ResumoCard resumo={resumoResult.data} />}

        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 md:gap-6">
          {despesasResult.success && (
            <DespesasPorCategoriaCard
              totais={despesasResult.data}
              mes={mes}
            />
          )}
          {resumoResult.success && (
            <BalancoMensalCard
              resumo={resumoResult.data}
              mes={mes}
            />
          )}
        </div>

        {transacoesResult.success && (
          <UltimasTransacoesCard transacoes={transacoesResult.data.content} />
        )}
      </div>

      {canRegister && (
        <Link
          href="/financeiro/nova"
          className="fixed bottom-20 right-4 flex h-14 w-14 items-center justify-center rounded-full bg-action-primary text-white shadow-lg md:hidden"
          aria-label="Nova transação"
        >
          <AddOutlined />
        </Link>
      )}
    </main>
  )
}
