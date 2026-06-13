'use client'

import DeleteOutlined from '@mui/icons-material/DeleteOutlined'
import EditOutlined from '@mui/icons-material/EditOutlined'
import Link from 'next/link'
import { useState } from 'react'

import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import type { CategoriaItem, TipoTransacao } from '../_types'
import { DeleteCategoriaModal } from './delete-categoria-modal'

type Props = {
  categorias: CategoriaItem[]
  tipo: TipoTransacao
  me: MeData
  onMutate: () => void
}

export function CategoriaList({ categorias, tipo, me, onMutate }: Readonly<Props>) {
  const [deletingCategoria, setDeletingCategoria] = useState<CategoriaItem | null>(null)

  const canEdit = hasAuthority(me, Permissions.FINANCEIRO_CATEGORIA_EDITAR)
  const canDelete = hasAuthority(me, Permissions.FINANCEIRO_CATEGORIA_DELETAR)

  if (categorias.length === 0) {
    return (
      <div className="py-12 text-center text-text-secondary">
        <p className="text-sm">Nenhuma categoria cadastrada ainda.</p>
        {hasAuthority(me, Permissions.FINANCEIRO_CATEGORIA_CRIAR) && (
          <Link
            href={`/configuracoes/categorias/novo?tipo=${tipo}`}
            className="mt-3 inline-block rounded-lg bg-action-primary px-4 py-2 text-sm text-white"
          >
            Nova categoria
          </Link>
        )}
      </div>
    )
  }

  return (
    <>
      {/* Desktop table */}
      <div className="hidden overflow-x-auto md:block">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b border-white/10 text-left text-text-secondary">
              <th className="px-4 pb-3 font-medium">Nome</th>
              <th className="pb-3 pr-4 font-medium">Descrição</th>
              {(canEdit || canDelete) && <th className="pb-3 font-medium">Ações</th>}
            </tr>
          </thead>
          <tbody>
            {categorias.map(categoria => (
              <tr
                key={categoria.id}
                className="border-b border-white/5 hover:bg-white/5"
              >
                <td className="px-4 py-3 font-medium text-text-primary">{categoria.nome}</td>
                <td className="py-3 pr-4 text-text-secondary">{categoria.descricao ?? '—'}</td>
                {(canEdit || canDelete) && (
                  <td className="py-3">
                    <div className="flex gap-3">
                      {canEdit && (
                        <Link
                          href={`/configuracoes/categorias/${categoria.id}/editar`}
                          className="rounded p-1.5 text-text-secondary transition-colors hover:bg-white/10 hover:text-text-primary"
                          title="Editar"
                        >
                          <EditOutlined fontSize="small" />
                        </Link>
                      )}
                      {canDelete && (
                        <button
                          onClick={() => {
                            setDeletingCategoria(categoria)
                          }}
                          className="rounded p-1.5 text-error transition-colors hover:bg-error/10"
                          title="Excluir"
                        >
                          <DeleteOutlined fontSize="small" />
                        </button>
                      )}
                    </div>
                  </td>
                )}
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Mobile cards */}
      <div className="space-y-3 md:hidden">
        {categorias.map(categoria => (
          <div
            key={categoria.id}
            className="rounded-lg border border-white/10 bg-surface p-4"
          >
            <p className="font-medium text-text-primary">{categoria.nome}</p>
            {categoria.descricao && (
              <p className="mt-1 text-sm text-text-secondary">{categoria.descricao}</p>
            )}
            {(canEdit || canDelete) && (
              <div className="mt-3 flex gap-2">
                {canEdit && (
                  <Link
                    href={`/configuracoes/categorias/${categoria.id}/editar`}
                    className="flex-1 rounded border border-white/10 py-1.5 text-center text-xs text-text-secondary hover:bg-white/5"
                  >
                    Editar
                  </Link>
                )}
                {canDelete && (
                  <button
                    onClick={() => {
                      setDeletingCategoria(categoria)
                    }}
                    className="flex-1 rounded border border-error/30 py-1.5 text-xs text-error hover:bg-error/5"
                  >
                    Excluir
                  </button>
                )}
              </div>
            )}
          </div>
        ))}
      </div>

      {deletingCategoria && (
        <DeleteCategoriaModal
          categoriaId={deletingCategoria.id}
          categoriaNome={deletingCategoria.nome}
          onClose={() => {
            setDeletingCategoria(null)
          }}
          onSuccess={() => {
            setDeletingCategoria(null)
            onMutate()
          }}
        />
      )}
    </>
  )
}
