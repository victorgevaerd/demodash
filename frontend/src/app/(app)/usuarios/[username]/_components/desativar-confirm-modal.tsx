'use client'

import { useRouter } from 'next/navigation'
import { useEffect, useRef, useTransition } from 'react'

import { desativarUsuario, reativarUsuario } from '@/app/(app)/configuracoes/usuarios/_actions'

type Props = {
  username: string
  acao: 'desativar' | 'reativar'
  onClose: () => void
}

export function DesativarConfirmModal({ username, acao, onClose }: Readonly<Props>) {
  const router = useRouter()
  const [isPending, startTransition] = useTransition()
  const cancelarRef = useRef<HTMLButtonElement>(null)
  const confirmarRef = useRef<HTMLButtonElement>(null)

  // Foco inicial no botão Cancelar ao montar o modal
  useEffect(() => {
    cancelarRef.current?.focus()
  }, [])

  // Fecha o modal ao pressionar Escape
  useEffect(() => {
    const handler = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        onClose()
      }
    }
    document.addEventListener('keydown', handler)
    return () => {
      document.removeEventListener('keydown', handler)
    }
  }, [onClose])

  function handleConfirm() {
    startTransition(async () => {
      const result =
        acao === 'desativar' ? await desativarUsuario(username) : await reativarUsuario(username)
      if (result.success) {
        router.refresh()
      }
      onClose()
    })
  }

  // Focus-trap mínimo: Tab cicla entre Cancelar e o botão de ação
  function handleDialogKeyDown(e: React.KeyboardEvent) {
    if (e.key !== 'Tab') return
    e.preventDefault()
    if (document.activeElement === confirmarRef.current) {
      cancelarRef.current?.focus()
    } else {
      confirmarRef.current?.focus()
    }
  }

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-title"
      className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 p-4"
      onKeyDown={handleDialogKeyDown}
      onClick={e => {
        if (e.target === e.currentTarget) {
          onClose()
        }
      }}
    >
      <div className="w-full max-w-sm rounded-xl border border-white/10 bg-surface p-6 shadow-xl">
        <h2
          id="modal-title"
          className="text-base font-semibold text-text-primary"
        >
          {acao === 'desativar' ? 'Desativar usuário' : 'Reativar usuário'}
        </h2>
        <p className="mt-2 text-sm text-text-secondary">
          {acao === 'desativar'
            ? `Tem certeza que deseja desativar o usuário "${username}"? Todas as sessões ativas serão encerradas.`
            : `Tem certeza que deseja reativar o usuário "${username}"?`}
        </p>
        <div className="mt-5 flex justify-end gap-3">
          <button
            ref={cancelarRef}
            type="button"
            onClick={onClose}
            disabled={isPending}
            className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-white/5 disabled:opacity-50"
          >
            Cancelar
          </button>
          <button
            ref={confirmarRef}
            type="button"
            onClick={handleConfirm}
            disabled={isPending}
            className={`rounded-lg px-4 py-2 text-sm font-medium text-white transition-colors disabled:opacity-50 ${
              acao === 'desativar'
                ? 'bg-error hover:bg-error/90'
                : 'bg-action-primary hover:bg-action-primary/90'
            }`}
          >
            {isPending ? 'Aguarde...' : acao === 'desativar' ? 'Desativar' : 'Reativar'}
          </button>
        </div>
      </div>
    </div>
  )
}
