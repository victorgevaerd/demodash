import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { TransacaoForm } from '../../_components/transacao-form'

export default async function NovaTransacaoPage() {
  const me = await requireMe()

  const canRegisterEntrada = hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_ENTRADA)
  const canRegisterSaida = hasAuthority(me, Permissions.FINANCEIRO_REGISTRAR_SAIDA)

  if (!canRegisterEntrada && !canRegisterSaida) redirect('/financeiro/transacoes')

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs
        items={[
          { label: 'Gestão Financeira', href: '/financeiro' },
          { label: 'Transações', href: '/financeiro/transacoes' },
          { label: 'Nova transação' },
        ]}
      />
      <div className="mb-6">
        <h1 className="text-2xl font-bold text-text-primary">Nova transação</h1>
        <p className="mt-1 text-sm text-text-secondary">Registrar uma nova entrada ou saída</p>
      </div>

      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <div className="mx-auto max-w-lg">
          <TransacaoForm
            canRegisterEntrada={canRegisterEntrada}
            canRegisterSaida={canRegisterSaida}
          />
        </div>
      </div>
    </main>
  )
}
