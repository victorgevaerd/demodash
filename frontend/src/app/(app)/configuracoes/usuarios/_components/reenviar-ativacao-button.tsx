'use client'

import { useState } from 'react'

import { mapUsuarioError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'

import { reenviarAtivacao } from '../_actions'

type Props = { username: string }

export function ReenviarAtivacaoButton({ username }: Readonly<Props>) {
  const [loading, setLoading] = useState(false)
  const [msg, setMsg] = useState<string | null>(null)

  async function handleClick() {
    setLoading(true)
    setMsg(null)
    const result = await reenviarAtivacao(username)
    setLoading(false)
    applyActionResult(result, {
      mapper: mapUsuarioError,
      onSuccess: () => {
        setMsg('Email de ativação reenviado.')
      },
      setGlobalError: err => {
        setMsg(err ?? 'Erro ao reenviar ativação.')
      },
    })
  }

  return (
    <div>
      <button
        type="button"
        onClick={() => {
          void handleClick()
        }}
        disabled={loading}
        className="text-xs text-action-primary hover:underline disabled:opacity-50"
      >
        {loading ? 'Enviando...' : 'Reenviar ativação'}
      </button>
      {msg && (
        <p
          role="status"
          aria-live="polite"
          className="mt-1 text-xs text-text-secondary"
        >
          {msg}
        </p>
      )}
    </div>
  )
}
