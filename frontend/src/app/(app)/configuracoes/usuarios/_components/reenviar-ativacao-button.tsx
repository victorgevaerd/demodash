'use client'

import { useState } from 'react'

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
    if (result.success) {
      setMsg('Email de ativação reenviado.')
    } else if (result.error.error_code === 'USUARIO_JA_ATIVO') {
      setMsg('Usuário já está ativo.')
    } else if (result.error.status_code === 429) {
      setMsg('Muitas tentativas. Aguarde alguns minutos.')
    } else {
      setMsg(result.error.message)
    }
  }

  return (
    <div>
      <button
        type="button"
        onClick={() => {
          void handleClick()
        }}
        disabled={loading}
        className="text-xs text-brand-primary hover:underline disabled:opacity-50"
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
