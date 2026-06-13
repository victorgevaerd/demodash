'use client'

import Link from 'next/link'

import { cn } from '@/lib/utils'

import type { TipoTransacao } from '../_types'

const ABAS: { value: TipoTransacao; label: string }[] = [
  { value: 'ENTRADA', label: 'Receitas' },
  { value: 'SAIDA', label: 'Despesas' },
]

type Props = {
  tipoAtivo: TipoTransacao
}

export function CategoriaTabs({ tipoAtivo }: Readonly<Props>) {
  return (
    <div className="mb-4 flex gap-1 border-b border-white/10">
      {ABAS.map(aba => (
        <Link
          key={aba.value}
          href={`/configuracoes/categorias?tipo=${aba.value}`}
          className={cn(
            'border-b-2 px-4 py-2 text-sm font-medium transition-colors',
            aba.value === tipoAtivo
              ? 'border-action-primary text-text-primary'
              : 'border-transparent text-text-secondary hover:text-text-primary'
          )}
        >
          {aba.label}
        </Link>
      ))}
    </div>
  )
}
