'use client'

import { useState } from 'react'

import { FormAlert } from '@/components/ui/alert'
import { Modal } from '@/components/ui/modal'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapCategoriaError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'

import { deletarCategoria } from '../_actions'

type Props = {
  categoriaId: string
  categoriaNome: string
  onClose: () => void
  onSuccess: () => void
}

export function DeleteCategoriaModal({
  categoriaId,
  categoriaNome,
  onClose,
  onSuccess,
}: Readonly<Props>) {
  const [confirmed, setConfirmed] = useState(false)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleDelete = async () => {
    if (!confirmed) return
    setPending(true)
    setError(null)

    const result = await deletarCategoria(categoriaId)
    setPending(false)

    applyActionResult(result, {
      mapper: mapCategoriaError,
      onSuccess: () => {
        onSuccess()
      },
      setGlobalError: setError,
    })
  }

  return (
    <Modal
      open
      onClose={onClose}
      title="Excluir categoria"
    >
      <p className="mb-4 text-sm text-text-secondary">
        Tem certeza que deseja excluir a categoria{' '}
        <strong className="text-text-primary">&quot;{categoriaNome}&quot;</strong>?
      </p>

      {error && <FormAlert className="mb-4">{error}</FormAlert>}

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
    </Modal>
  )
}
