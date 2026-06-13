'use client'

import { Modal } from '@/components/ui/modal'

type Props = {
  url: string
  onClose: () => void
}

/**
 * Confirma o redirecionamento para um link externo de comprovante antes de
 * abri-lo: como a URL é cadastrada livremente pelo usuário (não é gerada ou
 * controlada pelo sistema), um link mal-intencionado poderia ser usado para
 * phishing.
 */
export function ComprovanteLinkDialog({ url, onClose }: Readonly<Props>) {
  return (
    <Modal
      open
      onClose={onClose}
      title="Abrir link externo"
    >
      <p className="mb-3 text-sm text-text-secondary">
        Você será redirecionado para um link externo cadastrado por um usuário:
      </p>

      <p className="mb-4 break-all rounded-lg border border-white/10 bg-background/70 p-3 text-sm text-text-primary">
        {url}
      </p>

      <p className="mb-4 text-sm text-text-secondary">Deseja continuar?</p>

      <div className="flex gap-3">
        <button
          onClick={onClose}
          className="flex-1 rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-background"
        >
          Cancelar
        </button>
        <button
          onClick={() => {
            if (/^https:\/\//i.test(url)) window.open(url, '_blank', 'noopener,noreferrer')
            onClose()
          }}
          className="flex-1 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90"
        >
          Continuar
        </button>
      </div>
    </Modal>
  )
}
