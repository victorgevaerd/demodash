'use client'

import * as Dialog from '@radix-ui/react-dialog'
import type { ReactNode } from 'react'

type ModalProps = {
  /** Controla se o modal está aberto. */
  open: boolean
  /** Chamado ao fechar via Esc, clique no backdrop ou botão de fechar. */
  onClose: () => void
  /** Título acessível do modal (renderizado como Dialog.Title). */
  title: string
  /** Conteúdo do painel — botões, formulário, etc. */
  children: ReactNode
  /**
   * Classe Tailwind de largura máxima para o painel.
   * @default 'max-w-md'
   */
  maxWidth?: string
}

/**
 * Modal acessível baseado em @radix-ui/react-dialog.
 *
 * Fornece automaticamente: focus-trap, Esc, clique no backdrop,
 * Portal, scroll-lock e retorno de foco ao elemento de origem.
 */
export function Modal({
  open,
  onClose,
  title,
  children,
  maxWidth = 'max-w-md',
}: Readonly<ModalProps>) {
  return (
    <Dialog.Root
      open={open}
      onOpenChange={isOpen => {
        if (!isOpen) onClose()
      }}
    >
      <Dialog.Portal>
        <Dialog.Overlay className="fixed inset-0 z-50 bg-black/60" />
        <Dialog.Content
          className={`fixed left-1/2 top-1/2 z-50 w-[calc(100%-2rem)] -translate-x-1/2 -translate-y-1/2 rounded-xl bg-surface p-6 shadow-xl ${maxWidth}`}
        >
          <Dialog.Title className="mb-2 text-lg font-semibold text-text-primary">
            {title}
          </Dialog.Title>
          {children}
        </Dialog.Content>
      </Dialog.Portal>
    </Dialog.Root>
  )
}
