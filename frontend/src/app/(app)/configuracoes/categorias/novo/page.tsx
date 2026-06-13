import { redirect } from 'next/navigation'

import { PageHeader } from '@/components/app/page-header'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { CategoriaForm } from '../_components/categoria-form'
import type { TipoTransacao } from '../_types'

type Props = {
  searchParams: Promise<{ tipo?: string }>
}

export default async function NovaCategoriaPage({ searchParams }: Readonly<Props>) {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FINANCEIRO_CATEGORIA_CRIAR))
    redirect('/configuracoes/categorias')

  const { tipo } = await searchParams
  const tipoAtivo: TipoTransacao = tipo === 'SAIDA' ? 'SAIDA' : 'ENTRADA'

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <PageHeader
          breadcrumbs={[
            { label: 'Configurações', href: '/configuracoes' },
            { label: 'Categorias', href: '/configuracoes/categorias' },
            { label: 'Nova categoria' },
          ]}
          backHref={`/configuracoes/categorias?tipo=${tipoAtivo}`}
          title="Nova Categoria"
        />
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <CategoriaForm
            mode="criar"
            tipo={tipoAtivo}
          />
        </div>
      </div>
    </main>
  )
}
