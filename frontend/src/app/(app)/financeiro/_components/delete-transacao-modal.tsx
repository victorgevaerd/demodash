'use client'

import { useState } from 'react'

import { FormAlert } from '@/components/ui/alert'
import { Modal } from '@/components/ui/modal'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapFinanceiroError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'

import { excluirTransacao } from '../_actions'

type Props = {
  id: string
  descricao: string
  onClose: () => void
  onSuccess: () => void
}

export function DeleteTransacaoModal({ id, descricao, onClose, onSuccess }: Readonly<Props>) {
  const [pending, setPending] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleDelete = async () => {
    setPending(true)
    setError(null)

    const result = await excluirTransacao(id)
    setPending(false)

    applyActionResult(result, {
      mapper: mapFinanceiroError,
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
      title="Excluir transação"
    >
      <p className="mb-4 text-sm text-text-secondary">
        Tem certeza que deseja excluir a transação{' '}
        <span className="font-medium text-text-primary">&quot;{descricao}&quot;</span>? Esta ação
        não pode ser desfeita.
      </p>

      {error && <FormAlert className="mb-4">{error}</FormAlert>}

      <div className="flex gap-3">
        <button
          onClick={onClose}
          disabled={pending}
          className="flex-1 rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-background disabled:opacity-50"
        >
          Cancelar
        </button>
        <SubmitButton
          onClick={() => {
            void handleDelete()
          }}
          isPending={pending}
          pendingText="Excluindo..."
          className="flex-1 rounded-lg bg-error px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-error/90"
        >
          Excluir
        </SubmitButton>
      </div>
    </Modal>
  )
}
