'use client'

import { useRouter } from 'next/navigation'
import { useTransition } from 'react'

import { desativarUsuario, reativarUsuario } from '@/app/(app)/configuracoes/usuarios/_actions'
import { Modal } from '@/components/ui/modal'

type Props = {
  username: string
  acao: 'desativar' | 'reativar'
  onClose: () => void
}

export function DesativarConfirmModal({ username, acao, onClose }: Readonly<Props>) {
  const router = useRouter()
  const [isPending, startTransition] = useTransition()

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

  return (
    <Modal
      open
      onClose={onClose}
      title={acao === 'desativar' ? 'Desativar usuário' : 'Reativar usuário'}
      maxWidth="max-w-sm"
    >
      <p className="mt-2 text-sm text-text-secondary">
        {acao === 'desativar'
          ? `Tem certeza que deseja desativar o usuário "${username}"? Todas as sessões ativas serão encerradas.`
          : `Tem certeza que deseja reativar o usuário "${username}"?`}
      </p>
      <div className="mt-5 flex justify-end gap-3">
        <button
          type="button"
          onClick={onClose}
          disabled={isPending}
          className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-white/5 disabled:opacity-50"
        >
          Cancelar
        </button>
        <button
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
    </Modal>
  )
}
