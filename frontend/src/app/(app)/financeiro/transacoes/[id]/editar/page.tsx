import { notFound, redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { buscarTransacao } from '../../../_actions'
import { TransacaoForm } from '../../../_components/transacao-form'

type Params = Promise<{ id: string }>

export default async function EditarTransacaoPage({ params }: { params: Params }) {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FINANCEIRO_EDITAR)) redirect('/financeiro/transacoes')

  const { id } = await params
  const result = await buscarTransacao(id)
  if (!result.success) notFound()

  const transacao = result.data

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs
        items={[
          { label: 'Gestão Financeira', href: '/financeiro' },
          { label: 'Transações', href: '/financeiro/transacoes' },
          { label: 'Editar transação' },
        ]}
      />
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-text-primary">Editar transação</h1>
        <p className="mt-1 text-sm text-text-secondary">{transacao.descricao}</p>
      </div>

      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <div className="mx-auto max-w-lg">
          <TransacaoForm
            transacao={transacao}
            canRegisterEntrada={hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_ENTRADA)}
            canRegisterSaida={hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_SAIDA)}
          />
        </div>
      </div>
    </main>
  )
}
