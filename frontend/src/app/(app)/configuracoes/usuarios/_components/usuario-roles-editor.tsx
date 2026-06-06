'use client'

import EditOutlined from '@mui/icons-material/EditOutlined'
import { useRouter } from 'next/navigation'
import { useState } from 'react'

import { SubmitButton } from '@/components/ui/submit-button'
import { SystemPermissions } from '@/lib/auth/permissions.generated'

import type { RoleItem } from '../../perfis/_types'
import { atualizarRolesDoUsuario } from '../_actions'
import type { RoleResumo } from '../_types'

function roleTemPermissaoSistema(role: RoleItem): boolean {
  return role.permissions?.some(p => SystemPermissions.has(p.nome as never)) ?? true
}

type Props = {
  titulo: string
  username: string
  rolesAtuais: RoleResumo[]
  rolesDisponiveis: RoleItem[]
  isSuperuser: boolean
}

export function UsuarioRolesEditor({
  titulo,
  username,
  rolesAtuais,
  rolesDisponiveis,
  isSuperuser,
}: Readonly<Props>) {
  const router = useRouter()
  const [editing, setEditing] = useState(false)
  const [selectedIds, setSelectedIds] = useState<Set<string>>(new Set(rolesAtuais.map(r => r.id)))
  const [pending, setPending] = useState(false)
  const [serverError, setServerError] = useState<string | null>(null)

  function startEditing() {
    setSelectedIds(new Set(rolesAtuais.map(r => r.id)))
    setServerError(null)
    setEditing(true)
  }

  function cancelEditing() {
    setSelectedIds(new Set(rolesAtuais.map(r => r.id)))
    setServerError(null)
    setEditing(false)
  }

  function toggleRole(id: string) {
    setSelectedIds(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
  }

  async function handleSave() {
    setServerError(null)
    setPending(true)

    const result = await atualizarRolesDoUsuario(username, Array.from(selectedIds))

    setPending(false)

    if (result.success) {
      setEditing(false)
      router.refresh()
    } else {
      setServerError(result.error.message)
    }
  }

  if (!editing) {
    return (
      <div className="space-y-3">
        <div className="flex items-center justify-between">
          <h2 className="text-sm font-semibold uppercase tracking-wide text-text-secondary">
            {titulo}
          </h2>
          <button
            type="button"
            onClick={startEditing}
            className="inline-flex items-center gap-1.5 rounded-lg border border-white/10 px-3 py-1.5 text-sm text-text-secondary transition-colors hover:bg-white/5 hover:text-text-primary"
          >
            <EditOutlined fontSize="small" />
            Editar
          </button>
        </div>
        <div className="flex flex-wrap gap-2">
          {rolesAtuais.length > 0 ? (
            rolesAtuais.map(role => (
              <span
                key={role.id}
                className="rounded-full bg-brand-primary/10 px-3 py-1 text-xs font-medium text-brand-primary"
              >
                {role.nome}
              </span>
            ))
          ) : (
            <p className="text-sm text-text-secondary">Nenhum perfil atribuído.</p>
          )}
        </div>
      </div>
    )
  }

  return (
    <div className="space-y-3">
      {rolesDisponiveis.length === 0 ? (
        <p className="text-sm text-text-secondary">Nenhum perfil disponível.</p>
      ) : (
        <div className="grid grid-cols-2 gap-2 md:grid-cols-3">
          {rolesDisponiveis.map(role => {
            const restricted = !isSuperuser && roleTemPermissaoSistema(role)
            return (
              <label
                key={role.id}
                title={restricted ? 'Requer superusuário para atribuir este perfil' : undefined}
                className={`flex items-center gap-2 rounded-lg border p-3 text-sm transition-colors ${
                  restricted
                    ? 'cursor-not-allowed border-white/5 opacity-40'
                    : 'cursor-pointer border-white/10 hover:border-white/20 has-[:checked]:border-brand-primary/50 has-[:checked]:bg-brand-primary/5'
                }`}
              >
                <input
                  type="checkbox"
                  checked={selectedIds.has(role.id)}
                  onChange={() => {
                    if (!restricted) toggleRole(role.id)
                  }}
                  disabled={restricted}
                  className="rounded"
                />
                <span className="text-text-primary">{role.nome}</span>
              </label>
            )
          })}
        </div>
      )}

      {serverError && (
        <p
          role="alert"
          className="text-xs text-error"
        >
          {serverError}
        </p>
      )}

      <div className="flex gap-2">
        <SubmitButton
          isPending={pending}
          pendingText="Salvando..."
          type="button"
          onClick={() => {
            void handleSave()
          }}
          className="rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
        >
          Salvar perfis
        </SubmitButton>
        <button
          type="button"
          onClick={cancelEditing}
          disabled={pending}
          className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-surface disabled:opacity-50"
        >
          Cancelar
        </button>
      </div>
    </div>
  )
}
