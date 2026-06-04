'use client'

import { useState } from 'react'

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
    if (!result.success) {
      setError(result.error.message)
      return
    }
    setOpen(false)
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

      {open && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/50">
          <div className="mx-4 w-full max-w-md rounded-xl border border-white/10 bg-surface p-6">
            <h2 className="text-lg font-semibold text-text-primary">Excluir transação</h2>
            <p className="mt-2 text-sm text-text-secondary">
              Tem certeza que deseja excluir a transação{' '}
              <span className="font-medium text-text-primary">&quot;{descricao}&quot;</span>? Esta
              ação não pode ser desfeita.
            </p>

            {error && (
              <div
                role="alert"
                className="mt-3 rounded-lg bg-error/10 p-3 text-sm text-error"
              >
                {error}
              </div>
            )}

            <div className="mt-6 flex gap-3">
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
          </div>
        </div>
      )}
    </>
  )
}
