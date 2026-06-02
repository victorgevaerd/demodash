'use client'

import { useRouter } from 'next/navigation'
import { useState } from 'react'

import { SubmitButton } from '@/components/ui/submit-button'

import { atualizarUsuariosDoRole } from '../_actions'
import type { UsuarioResumo } from '../_types'

type Props = {
  roleId: string
  usuariosAtuais: UsuarioResumo[]
  usuariosDisponiveis: UsuarioResumo[]
}

export function RoleUsuariosEditor({
  roleId,
  usuariosAtuais,
  usuariosDisponiveis,
}: Readonly<Props>) {
  const router = useRouter()
  const [selectedIds, setSelectedIds] = useState<Set<string>>(
    new Set(usuariosAtuais.map(u => u.id))
  )
  const [pending, setPending] = useState(false)
  const [serverError, setServerError] = useState<string | null>(null)
  const [saved, setSaved] = useState(false)

  function toggleUsuario(id: string) {
    setSelectedIds(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
    setSaved(false)
  }

  async function handleSave() {
    setServerError(null)
    setSaved(false)
    setPending(true)

    const result = await atualizarUsuariosDoRole(roleId, Array.from(selectedIds))

    setPending(false)

    if (result.success) {
      setSaved(true)
      router.refresh()
    } else {
      setServerError(result.error.message)
    }
  }

  return (
    <div className="space-y-3">
      {usuariosDisponiveis.length === 0 ? (
        <p className="text-sm text-text-secondary">Nenhum usuário disponível.</p>
      ) : (
        <div className="grid grid-cols-2 gap-2 md:grid-cols-3">
          {usuariosDisponiveis.map(usuario => (
            <label
              key={usuario.id}
              className="flex cursor-pointer items-center gap-2 rounded-lg border border-white/10 p-3 text-sm transition-colors hover:border-white/20 has-[:checked]:border-brand-primary/50 has-[:checked]:bg-brand-primary/5"
            >
              <input
                type="checkbox"
                checked={selectedIds.has(usuario.id)}
                onChange={() => {
                  toggleUsuario(usuario.id)
                }}
                className="rounded"
              />
              <span className="truncate text-text-primary">{usuario.username}</span>
            </label>
          ))}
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

      {saved && <p className="text-xs text-brand-primary">Usuários atualizados com sucesso.</p>}

      <SubmitButton
        isPending={pending}
        pendingText="Salvando..."
        type="button"
        onClick={() => {
          void handleSave()
        }}
        className="rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
      >
        Salvar usuários
      </SubmitButton>
    </div>
  )
}
