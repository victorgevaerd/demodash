'use client'

import { useState } from 'react'

import { FormAlert } from '@/components/ui/alert'
import { Modal } from '@/components/ui/modal'
import { mapFinanceiroError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'

import { excluirTransacao } from '../_actions'

type Props = {
  id: string
  descricao: string
}

export function ExcluirTransacaoDialog({ id, descricao }: Readonly<Props>) {
  const [open, setOpen] = useState(false)
  const [pending, setPending] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleExcluir = async () => {
    setPending(true)
    setError(null)
    const result = await excluirTransacao(id)
    setPending(false)

    applyActionResult(result, {
      mapper: mapFinanceiroError,
      onSuccess: () => {
        setOpen(false)
      },
      setGlobalError: setError,
    })
  }

  return (
    <>
      <button
        onClick={() => {
          setOpen(true)
        }}
        className="text-sm text-error hover:underline"
      >
        Excluir
      </button>

      <Modal
        open={open}
        onClose={() => {
          setOpen(false)
        }}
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
            onClick={() => {
              setOpen(false)
            }}
            disabled={pending}
            className="flex-1 rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-background disabled:opacity-50"
          >
            Cancelar
          </button>
          <button
            onClick={() => void handleExcluir()}
            disabled={pending}
            className="flex-1 rounded-lg bg-error px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-error/90 disabled:opacity-50"
          >
            {pending ? 'Excluindo...' : 'Excluir'}
          </button>
        </div>
      </Modal>
    </>
  )
}
