'use client'

import { useState } from 'react'

import { solicitarResetSenhaUsuario } from '../_actions'

type Props = { username: string }

export function ResetarSenhaButton({ username }: Readonly<Props>) {
  const [loading, setLoading] = useState(false)
  const [msg, setMsg] = useState<string | null>(null)

  async function handleClick() {
    setLoading(true)
    setMsg(null)
    await solicitarResetSenhaUsuario(username)
    setLoading(false)
    setMsg('Email de reset de senha enviado.')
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
        {loading ? 'Enviando...' : 'Resetar senha'}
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
