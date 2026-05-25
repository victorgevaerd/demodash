'use client'

import MoreVertOutlined from '@mui/icons-material/MoreVertOutlined'
import { createContext, useCallback, useContext, useEffect, useRef, useState } from 'react'

/* ─── Context ─────────────────────────────────────────────────────────── */

type MenuCtx = {
  close: () => void
}

const MenuContext = createContext<MenuCtx | null>(null)

/* ─── Menu ────────────────────────────────────────────────────────────── */

type MenuProps = {
  /** Texto do aria-label no botão trigger e no elemento role="menu". */
  ariaLabel: string
  children: React.ReactNode
}

/**
 * Menu de contexto genérico com a11y completa:
 * - Foco automático no primeiro item ao abrir
 * - Navegação ↑/↓ entre itens
 * - Escape fecha e devolve foco ao trigger
 * - Tab fecha o menu
 * - Click-out fecha
 */
export function Menu({ ariaLabel, children }: Readonly<MenuProps>) {
  const [open, setOpen] = useState(false)
  const menuRef = useRef<HTMLDivElement>(null)
  const triggerRef = useRef<HTMLButtonElement>(null)

  const close = useCallback(() => {
    setOpen(false)
  }, [])

  useEffect(() => {
    if (!open) return

    // Foco no primeiro item focalizável ao abrir
    const items = () =>
      Array.from(
        menuRef.current?.querySelectorAll<HTMLElement>('[role="menuitem"]:not(:disabled)') ?? []
      )
    items()[0]?.focus()

    const handler = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        e.preventDefault()
        close()
        triggerRef.current?.focus()
        return
      }
      if (e.key === 'Tab') {
        close()
        return
      }
      if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        e.preventDefault()
        const list = items()
        const idx = list.indexOf(document.activeElement as HTMLElement)
        const next =
          e.key === 'ArrowDown' ? (idx + 1) % list.length : (idx - 1 + list.length) % list.length
        list[next]?.focus()
      }
    }

    document.addEventListener('keydown', handler)
    return () => {
      document.removeEventListener('keydown', handler)
    }
  }, [open, close])

  return (
    <MenuContext.Provider value={{ close }}>
      <div className="relative">
        <button
          ref={triggerRef}
          type="button"
          aria-label={ariaLabel}
          aria-haspopup="menu"
          aria-expanded={open}
          onClick={() => {
            setOpen(v => !v)
          }}
          className="rounded-lg border border-white/10 p-1.5 text-text-secondary transition-colors hover:bg-white/5 hover:text-text-primary"
        >
          <MoreVertOutlined fontSize="small" />
        </button>
        {open && (
          <>
            {/* Overlay invisível para fechar ao clicar fora */}
            <div
              className="fixed inset-0 z-10"
              onClick={close}
            />
            <div
              ref={menuRef}
              role="menu"
              aria-label={ariaLabel}
              className="absolute right-0 z-20 mt-1 min-w-44 rounded-xl border border-white/10 bg-surface py-1 shadow-xl"
            >
              {children}
            </div>
          </>
        )}
      </div>
    </MenuContext.Provider>
  )
}

/* ─── MenuItem ────────────────────────────────────────────────────────── */

type MenuItemBaseProps = {
  divider?: boolean
  icon?: React.ReactNode
  onClick?: () => void
  variant?: 'normal' | 'danger' | 'action'
  children?: React.ReactNode
  disabled?: boolean
}

/**
 * Item de menu individual. Quando `divider={true}`, renderiza um separador
 * horizontal e ignora as demais propriedades.
 *
 * Fecha o menu automaticamente ao ser clicado (via MenuContext).
 */
export function MenuItem({
  divider = false,
  icon,
  onClick,
  variant = 'normal',
  children,
  disabled = false,
}: Readonly<MenuItemBaseProps>) {
  const ctx = useContext(MenuContext)

  if (divider) {
    return (
      <div
        role="separator"
        className="my-1 border-t border-white/10"
      />
    )
  }

  const variantCls =
    variant === 'danger'
      ? 'text-error hover:bg-error/10'
      : variant === 'action'
        ? 'text-action-primary hover:bg-action-primary/10'
        : 'text-text-primary hover:bg-white/5'

  return (
    <button
      type="button"
      role="menuitem"
      tabIndex={-1}
      disabled={disabled}
      onClick={() => {
        ctx?.close()
        onClick?.()
      }}
      className={`flex w-full items-center gap-2 px-3 py-2 text-sm transition-colors disabled:cursor-not-allowed disabled:opacity-50 ${variantCls}`}
    >
      {icon !== undefined && (
        <span className={variant === 'normal' ? 'text-text-secondary' : ''}>{icon}</span>
      )}
      {children}
    </button>
  )
}
