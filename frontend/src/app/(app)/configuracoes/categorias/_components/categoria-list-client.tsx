'use client'

import { ListError } from '@/components/ui/list-error'
import { SkeletonList } from '@/components/ui/skeleton'
import type { MeData } from '@/utils/auth'

import { useCategorias } from '../_hooks/use-categorias'
import type { TipoTransacao } from '../_types'
import { CategoriaList } from './categoria-list'

type Props = { tipo: TipoTransacao; me: MeData }

export function CategoriaListClient({ tipo, me }: Readonly<Props>) {
  const { categorias, isLoading, error, mutate } = useCategorias(tipo)

  if (isLoading) {
    return <SkeletonList />
  }

  if (error) {
    return (
      <ListError
        message="Não foi possível carregar as categorias."
        onRetry={() => void mutate()}
      />
    )
  }

  return (
    <CategoriaList
      categorias={categorias}
      tipo={tipo}
      me={me}
      onMutate={() => {
        void mutate()
      }}
    />
  )
}
