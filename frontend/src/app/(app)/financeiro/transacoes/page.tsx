import AddOutlined from '@mui/icons-material/AddOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { listarTransacoes } from '../_actions'
import { FiltrosTransacoes } from '../_components/filtros-transacoes'
import { TransacoesLista } from '../_components/transacoes-lista'
import { TransacoesPagination } from '../_components/transacoes-pagination'

type SearchParams = Promise<{
  tipo?: string
  categoria?: string | string[]
  dataInicio?: string
  dataFim?: string
  page?: string
}>

export default async function TransacoesPage({ searchParams }: { searchParams: SearchParams }) {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FINANCEIRO_LER_TUDO)) redirect('/')

  const params = await searchParams
  const page = params.page ? parseInt(params.page) : 0
  const categorias = Array.isArray(params.categoria)
    ? params.categoria
    : params.categoria
      ? [params.categoria]
      : []
  const result = await listarTransacoes({
    tipo: params.tipo,
    categoria: categorias,
    dataInicio: params.dataInicio,
    dataFim: params.dataFim,
    page,
  })

  const canRegisterEntrada = hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_ENTRADA)
  const canRegisterSaida = hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_SAIDA)
  const canRegister = canRegisterEntrada || canRegisterSaida

  const transacoes = result.success ? result.data.content : []
  const totalPages = result.success ? result.data.total_pages : 0

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs
        items={[{ label: 'Gestão Financeira', href: '/financeiro' }, { label: 'Transações' }]}
      />
      <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">Transações</h1>
          <p className="mt-1 text-sm text-text-secondary">Histórico de entradas e saídas</p>
        </div>
        <div className="flex items-center gap-3">
          <FiltrosTransacoes
            tipo={params.tipo}
            categoria={categorias}
            dataInicio={params.dataInicio}
            dataFim={params.dataFim}
          />
          {canRegister && (
            <Link
              href="/financeiro/transacoes/nova"
              className="hidden items-center gap-2 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 md:flex"
            >
              <AddOutlined fontSize="small" />
              Nova transação
            </Link>
          )}
        </div>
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
        <TransacoesLista
          transacoes={transacoes}
          me={me}
        />
      </div>

      <div className="mt-4">
        <TransacoesPagination
          page={page}
          totalPages={totalPages}
        />
      </div>

      {canRegister && (
        <Link
          href="/financeiro/transacoes/nova"
          className="fixed bottom-20 right-4 flex h-14 w-14 items-center justify-center rounded-full bg-action-primary text-white shadow-lg md:hidden"
          aria-label="Nova transação"
        >
          <AddOutlined />
        </Link>
      )}
    </main>
  )
}
