'use client'

import { useState } from 'react'

import { SubmitButton } from '@/components/ui/submit-button'
import { mapRoleError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'

import { deletarRole } from '../_actions'

type Props = {
  roleId: string
  roleName: string
  onClose: () => void
  onSuccess: () => void
}

export function DeleteRoleModal({ roleId, roleName, onClose, onSuccess }: Readonly<Props>) {
  const [confirmed, setConfirmed] = useState(false)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleDelete = async () => {
    if (!confirmed) return
    setPending(true)
    setError(null)

    const result = await deletarRole(roleId)
    setPending(false)

    applyActionResult(result, {
      mapper: mapRoleError,
      onSuccess: () => {
        onSuccess()
      },
      setGlobalError: setError,
    })
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="delete-modal-title"
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
    >
      <div className="w-full max-w-md rounded-xl bg-surface p-6 shadow-xl">
        <h2
          id="delete-modal-title"
          className="mb-2 text-lg font-semibold text-text-primary"
        >
          Excluir perfil
        </h2>
        <p className="mb-4 text-sm text-text-secondary">
          Tem certeza que deseja excluir o perfil{' '}
          <strong className="text-text-primary">&quot;{roleName}&quot;</strong>?
        </p>

        {error && (
          <div
            role="alert"
            className="mb-4 rounded-lg bg-error/10 p-3 text-sm text-error"
          >
            {error}
          </div>
        )}

        <label className="mb-4 flex cursor-pointer items-center gap-3 text-sm text-text-secondary">
          <input
            type="checkbox"
            checked={confirmed}
            onChange={e => {
              setConfirmed(e.target.checked)
            }}
            className="accent-error"
          />
          Entendo que esta ação não pode ser desfeita.
        </label>

        <div className="flex gap-3">
          <button
            onClick={onClose}
            className="flex-1 rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-background"
          >
            Cancelar
          </button>
          <SubmitButton
            onClick={() => {
              void handleDelete()
            }}
            isPending={pending}
            pendingText="Excluindo..."
            disabled={!confirmed}
            className="flex-1 rounded-lg bg-error px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-error/90 disabled:scale-100 disabled:opacity-40"
          >
            Excluir
          </SubmitButton>
        </div>
      </div>
    </div>
  )
}
