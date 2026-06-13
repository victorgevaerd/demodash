import AddOutlined from '@mui/icons-material/AddOutlined'
import Link from 'next/link'
import { redirect } from 'next/navigation'

import { Breadcrumbs } from '@/components/app/breadcrumbs'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { CategoriaListClient } from './_components/categoria-list-client'
import { CategoriaTabs } from './_components/categoria-tabs'
import type { TipoTransacao } from './_types'

type Props = {
  searchParams: Promise<{ tipo?: string }>
}

export default async function CategoriasPage({ searchParams }: Readonly<Props>) {
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FINANCEIRO_LER_TUDO)) redirect('/configuracoes')

  const { tipo } = await searchParams
  const tipoAtivo: TipoTransacao = tipo === 'SAIDA' ? 'SAIDA' : 'ENTRADA'

  return (
    <main className="p-4 md:p-8">
      <Breadcrumbs
        items={[{ label: 'Configurações', href: '/configuracoes' }, { label: 'Categorias' }]}
      />
      <div className="mb-6 flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold text-text-primary">Categorias financeiras</h1>
          <p className="mt-1 text-sm text-text-secondary">
            Gerenciar categorias de receitas e despesas
          </p>
        </div>
        {hasAuthority(me, Permissions.FINANCEIRO_CATEGORIA_CRIAR) && (
          <Link
            href={`/configuracoes/categorias/novo?tipo=${tipoAtivo}`}
            className="hidden items-center gap-2 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 md:flex"
          >
            <AddOutlined fontSize="small" />
            Nova categoria
          </Link>
        )}
      </div>

      <CategoriaTabs tipoAtivo={tipoAtivo} />

      <div className="rounded-xl border border-white/10 bg-surface p-4 md:p-6">
        <CategoriaListClient
          tipo={tipoAtivo}
          me={me}
        />
      </div>

      {hasAuthority(me, Permissions.FINANCEIRO_CATEGORIA_CRIAR) && (
        <Link
          href={`/configuracoes/categorias/novo?tipo=${tipoAtivo}`}
          className="fixed bottom-20 right-4 flex h-14 w-14 items-center justify-center rounded-full bg-action-primary text-white shadow-lg md:hidden"
          aria-label="Nova categoria"
        >
          <AddOutlined />
        </Link>
      )}
    </main>
  )
}
