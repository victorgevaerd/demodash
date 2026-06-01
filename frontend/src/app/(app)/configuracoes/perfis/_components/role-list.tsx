'use client'

import DeleteOutlined from '@mui/icons-material/DeleteOutlined'
import EditOutlined from '@mui/icons-material/EditOutlined'
import Link from 'next/link'
import { useState } from 'react'

import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import type { RoleItem } from '../_types'
import { DeleteRoleModal } from './delete-role-modal'

type Props = {
  roles: RoleItem[]
  me: MeData
  onMutate: () => void
}

export function RoleList({ roles, me, onMutate }: Readonly<Props>) {
  const [deletingRole, setDeletingRole] = useState<RoleItem | null>(null)

  const canEdit = hasAuthority(me, Permissions.ROLE_EDITAR)
  const canDelete = hasAuthority(me, Permissions.ROLE_DELETAR)

  if (roles.length === 0) {
    return (
      <div className="py-12 text-center text-text-secondary">
        <p className="text-sm">Nenhum perfil cadastrado ainda.</p>
        {hasAuthority(me, Permissions.ROLE_CRIAR) && (
          <Link
            href="/configuracoes/perfis/novo"
            className="mt-3 inline-block rounded-lg bg-action-primary px-4 py-2 text-sm text-white"
          >
            Novo Perfil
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
              <th className="pb-3 pr-4 font-medium">Nome</th>
              <th className="pb-3 pr-4 font-medium">Descrição</th>
              <th className="pb-3 pr-4 font-medium">Permissões</th>
              {(canEdit || canDelete) && <th className="pb-3 font-medium">Ações</th>}
            </tr>
          </thead>
          <tbody>
            {roles.map(role => (
              <tr
                key={role.id}
                className="border-b border-white/5 hover:bg-white/5"
              >
                <td className="py-3 pr-4 font-medium text-text-primary">
                  <Link
                    href={`/configuracoes/perfis/${role.id}`}
                    className="hover:underline"
                  >
                    {role.nome}
                  </Link>
                  {role.sistema && (
                    <span
                      className="ml-2 rounded bg-yellow-500/20 px-1.5 py-0.5 text-xs text-yellow-400"
                      aria-label="Perfil de sistema"
                    >
                      Sistema
                    </span>
                  )}
                </td>
                <td className="py-3 pr-4 text-text-secondary">{role.descricao ?? '—'}</td>
                <td className="py-3 pr-4 text-text-secondary">{role.permissions?.length ?? '—'}</td>
                {(canEdit || canDelete) && (
                  <td className="py-3">
                    <div className="flex gap-3">
                      {canEdit && (me.superuser || !role.sistema) && (
                        <Link
                          href={`/configuracoes/perfis/${role.id}/editar`}
                          className="rounded p-1.5 text-text-secondary transition-colors hover:bg-white/10 hover:text-text-primary"
                          title="Editar"
                        >
                          <EditOutlined fontSize="small" />
                        </Link>
                      )}
                      {canDelete && (me.superuser || !role.sistema) && (
                        <button
                          onClick={() => {
                            setDeletingRole(role)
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
        {roles.map(role => (
          <div
            key={role.id}
            className="rounded-lg border border-white/10 bg-surface p-4"
          >
            <div className="mb-1 flex items-center gap-2">
              <Link
                href={`/configuracoes/perfis/${role.id}`}
                className="font-medium text-text-primary hover:underline"
              >
                {role.nome}
              </Link>
              {role.sistema && (
                <span className="rounded bg-yellow-500/20 px-1.5 py-0.5 text-xs text-yellow-400">
                  Sistema
                </span>
              )}
            </div>
            {role.descricao && <p className="mb-2 text-sm text-text-secondary">{role.descricao}</p>}
            <p className="text-xs text-text-secondary">
              {role.permissions?.length ?? '—'} permissão(ões)
            </p>
            {(canEdit || canDelete) && (me.superuser || !role.sistema) && (
              <div className="mt-3 flex gap-2">
                {canEdit && (
                  <Link
                    href={`/configuracoes/perfis/${role.id}/editar`}
                    className="flex-1 rounded border border-white/10 py-1.5 text-center text-xs text-text-secondary hover:bg-white/5"
                  >
                    Editar
                  </Link>
                )}
                {canDelete && (
                  <button
                    onClick={() => {
                      setDeletingRole(role)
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

      {deletingRole && (
        <DeleteRoleModal
          roleId={deletingRole.id}
          roleName={deletingRole.nome}
          onClose={() => {
            setDeletingRole(null)
          }}
          onSuccess={() => {
            setDeletingRole(null)
            onMutate()
          }}
        />
      )}
    </>
  )
}
