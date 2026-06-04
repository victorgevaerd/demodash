import AddOutlined from '@mui/icons-material/AddOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { listarTransacoes } from './_actions'
import { TransacoesTable } from './_components/transacoes-table'

type SearchParams = Promise<{
  tipo?: string
  categoria?: string
  dataInicio?: string
  dataFim?: string
  page?: string
}>

export default async function FinanceiroPage({ searchParams }: { searchParams: SearchParams }) {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FINANCEIRO_LER_TUDO)) redirect('/')

  const params = await searchParams
  const result = await listarTransacoes({
    tipo: params.tipo,
    categoria: params.categoria,
    dataInicio: params.dataInicio,
    dataFim: params.dataFim,
    page: params.page ? parseInt(params.page) : 0,
  })

  const canRegisterEntrada = hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_ENTRADA)
  const canRegisterSaida = hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_SAIDA)
  const canRegister = canRegisterEntrada || canRegisterSaida

  const transacoes = result.success ? result.data.content : []

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs items={[{ label: 'Gestão Financeira' }]} />
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">Gestão Financeira</h1>
          <p className="mt-1 text-sm text-text-secondary">Registro e controle de transações</p>
        </div>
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

      {!result.success && (
        <div
          role="alert"
          className="mb-4 rounded-lg bg-error/10 p-3 text-sm text-error"
        >
          {result.error.message}
        </div>
      )}

      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <TransacoesTable
          transacoes={transacoes}
          me={me}
        />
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
