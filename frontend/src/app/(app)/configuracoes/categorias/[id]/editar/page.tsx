import { redirect } from 'next/navigation'

import { PageHeader } from '@/components/app/page-header'
import { Permissions } from '@/lib/auth/permissions.generated'
import { hasAuthority } from '@/utils/auth'
import { requireMe } from '@/utils/auth-server'

import { buscarCategoria } from '../../_actions'
import { CategoriaForm } from '../../_components/categoria-form'

export default async function EditarCategoriaPage({
  params,
}: Readonly<{ params: Promise<{ id: string }> }>) {
  const { id } = await params
  const me = await requireMe()
  if (!hasAuthority(me, Permissions.FINANCEIRO_CATEGORIA_EDITAR))
    redirect('/configuracoes/categorias')

  const categoriaResult = await buscarCategoria(id)
  if (!categoriaResult.success) redirect('/configuracoes/categorias')

  const categoria = categoriaResult.data

  return (
    <main className="p-4 md:p-8">
      <div className="mx-auto max-w-2xl">
        <PageHeader
          breadcrumbs={[
            { label: 'Configurações', href: '/configuracoes' },
            { label: 'Categorias', href: '/configuracoes/categorias' },
            { label: 'Editar categoria' },
          ]}
          backHref={`/configuracoes/categorias?tipo=${categoria.tipo}`}
          title="Editar Categoria"
        />
        <div className="rounded-xl border border-white/10 bg-surface p-6">
          <CategoriaForm
            mode="editar"
            categoriaId={id}
            tipo={categoria.tipo}
            initialData={{ nome: categoria.nome, descricao: categoria.descricao }}
          />
        </div>
      </div>
    </main>
  )
}
