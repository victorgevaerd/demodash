'use client'

import PersonAddOutlined from '@mui/icons-material/PersonAddOutlined'
import Link from 'next/link'
import { useState } from 'react'

import { SkeletonList } from '@/components/ui/skeleton'
import { Permissions } from '@/lib/auth/permissions.generated'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import { useUsuarios } from '../_hooks/use-usuarios'
import type { UsuarioItem } from '../_types'
import { ReenviarAtivacaoButton } from './reenviar-ativacao-button'
import { SituacaoBadge } from './situacao-badge'
import { StatusMembroBadge } from './status-membro-badge'

type Props = { me: MeData }

function UsuarioRow({ usuario, canReenviar }: { usuario: UsuarioItem; canReenviar: boolean }) {
  return (
    <tr className="border-b border-white/5 transition-colors hover:bg-white/[0.02]">
      <td className="px-4 py-3">
        <Link
          href={`/usuarios/${usuario.username}`}
          className="group block"
        >
          <p className="font-medium text-text-primary group-hover:underline">{usuario.username}</p>
          {usuario.email && <p className="text-xs text-text-secondary">{usuario.email}</p>}
        </Link>
      </td>
      <td className="hidden px-4 py-3 md:table-cell">
        <StatusMembroBadge status={usuario.status_membro} />
      </td>
      <td className="px-4 py-3">
        <SituacaoBadge
          bloqueado={usuario.bloqueado}
          pendente_ativacao={usuario.pendente_ativacao}
        />
      </td>
      <td className="px-4 py-3 text-right">
        {usuario.pendente_ativacao && !usuario.bloqueado && canReenviar && (
          <ReenviarAtivacaoButton username={usuario.username} />
        )}
      </td>
    </tr>
  )
}

function UsuarioCard({ usuario, canReenviar }: { usuario: UsuarioItem; canReenviar: boolean }) {
  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4">
      <div className="flex items-start justify-between">
        <Link
          href={`/usuarios/${usuario.username}`}
          className="group block"
        >
          <p className="font-medium text-text-primary group-hover:underline">{usuario.username}</p>
          {usuario.email && <p className="text-xs text-text-secondary">{usuario.email}</p>}
        </Link>
        <SituacaoBadge
          bloqueado={usuario.bloqueado}
          pendente_ativacao={usuario.pendente_ativacao}
        />
      </div>
      <div className="mt-2 flex items-center gap-2">
        <StatusMembroBadge status={usuario.status_membro} />
      </div>
      {usuario.pendente_ativacao && !usuario.bloqueado && canReenviar && (
        <div className="mt-3">
          <ReenviarAtivacaoButton username={usuario.username} />
        </div>
      )}
    </div>
  )
}

export function UsuarioListClient({ me }: Readonly<Props>) {
  const [page, setPage] = useState(0)
  const [incluirInativos, setIncluirInativos] = useState(false)
  const { usuarios, totalPages, isLoading, error } = useUsuarios(page, 20, incluirInativos)
  const canReenviar = hasAuthority(me, Permissions.USUARIO_CRIAR)

  if (error) {
    return (
      <p className="text-sm text-error">Erro ao carregar usuários. Tente recarregar a página.</p>
    )
  }

  return (
    <div className="space-y-4">
      <div className="flex items-center gap-3">
        <label className="flex items-center gap-2 text-sm text-text-secondary">
          <input
            type="checkbox"
            checked={incluirInativos}
            onChange={e => {
              setIncluirInativos(e.target.checked)
              setPage(0)
            }}
            className="rounded border-white/20 bg-surface"
          />
          Mostrar inativos
        </label>
      </div>

      {isLoading ? (
        <SkeletonList />
      ) : usuarios.length === 0 ? (
        <p className="py-8 text-center text-sm text-text-secondary">
          {incluirInativos ? 'Nenhum usuário encontrado.' : 'Nenhum usuário ativo encontrado.'}
        </p>
      ) : (
        <>
          <div className="hidden md:block">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-white/10 text-left text-xs text-text-secondary">
                  <th className="px-4 py-2 font-medium">Usuário</th>
                  <th className="px-4 py-2 font-medium">Status</th>
                  <th className="px-4 py-2 font-medium">Situação</th>
                  <th className="px-4 py-2 font-medium" />
                </tr>
              </thead>
              <tbody>
                {usuarios.map(u => (
                  <UsuarioRow
                    key={u.id}
                    usuario={u}
                    canReenviar={canReenviar}
                  />
                ))}
              </tbody>
            </table>
          </div>

          <div className="grid gap-3 md:hidden">
            {usuarios.map(u => (
              <UsuarioCard
                key={u.id}
                usuario={u}
                canReenviar={canReenviar}
              />
            ))}
          </div>
        </>
      )}

      {totalPages > 1 && (
        <div className="flex items-center justify-center gap-2 pt-2">
          <button
            type="button"
            onClick={() => {
              setPage(p => p - 1)
            }}
            disabled={page === 0}
            className="rounded px-3 py-1 text-sm text-text-secondary hover:text-text-primary disabled:opacity-40"
          >
            Anterior
          </button>
          <span className="text-sm text-text-secondary">
            {page + 1} / {totalPages}
          </span>
          <button
            type="button"
            onClick={() => {
              setPage(p => p + 1)
            }}
            disabled={page + 1 >= totalPages}
            className="rounded px-3 py-1 text-sm text-text-secondary hover:text-text-primary disabled:opacity-40"
          >
            Próxima
          </button>
        </div>
      )}
    </div>
  )
}

type StaticProps = { me: MeData }

export function UsuarioListActions({ me }: Readonly<StaticProps>) {
  if (!hasAuthority(me, Permissions.USUARIO_CRIAR)) return null
  return (
    <Link
      href="/configuracoes/usuarios/novo"
      className="hidden items-center gap-2 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 md:flex"
    >
      <PersonAddOutlined fontSize="small" />
      Novo Usuário
    </Link>
  )
}

export function UsuarioFab({ me }: Readonly<StaticProps>) {
  if (!hasAuthority(me, Permissions.USUARIO_CRIAR)) return null
  return (
    <Link
      href="/configuracoes/usuarios/novo"
      className="fixed bottom-20 right-4 flex h-14 w-14 items-center justify-center rounded-full bg-action-primary text-white shadow-lg md:hidden"
      aria-label="Novo usuário"
    >
      <PersonAddOutlined />
    </Link>
  )
}
