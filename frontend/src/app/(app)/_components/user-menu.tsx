'use client'

import LogoutOutlined from '@mui/icons-material/LogoutOutlined'
import { useRef } from 'react'

import { logout } from '@/app/login/_actions'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import { NAV_LINKS_RECORD } from './nav-links'

type Props = { me: MeData }

export function UserMenu({ me }: Readonly<Props>) {
  const detailsRef = useRef<HTMLDetailsElement>(null)

  const closeMenu = () => {
    if (detailsRef.current) {
      detailsRef.current.open = false
    }
  }

  const { href: perfilNavHref, Icon: PerfilNavIcon, name: perfilNavName } = NAV_LINKS_RECORD.perfil
  const config = NAV_LINKS_RECORD.config
  const canShowConfig =
    !config.requiredAnyOf ||
    config.requiredAnyOf.some(p => hasAuthority(me, p as Parameters<typeof hasAuthority>[1]))

  return (
    <details
      ref={detailsRef}
      className="relative"
    >
      <summary
        className="flex h-10 w-10 cursor-pointer list-none items-center justify-center rounded-full bg-surface text-text-secondary transition-all duration-200 hover:bg-action-primary/20 hover:text-text-primary focus:outline-none focus:ring-2 focus:ring-action-primary focus:ring-offset-2 focus:ring-offset-background"
        aria-label="Abrir menu do usuário"
      >
        <span className="font-semibold">N</span>
      </summary>

      <fieldset
        onMouseLeave={closeMenu}
        className="absolute right-0 z-10 mt-2 w-48 origin-top-right rounded-md bg-surface shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none"
      >
        <div className="py-1">
          <a
            href={perfilNavHref}
            onClick={closeMenu}
            className="flex w-full items-center gap-3 px-4 py-2 text-sm text-text-secondary transition-all duration-150 hover:bg-background hover:text-text-primary"
          >
            <PerfilNavIcon />
            <span>{perfilNavName}</span>
          </a>
          {canShowConfig && (
            <a
              href={config.href}
              onClick={closeMenu}
              className="flex w-full items-center gap-3 px-4 py-2 text-sm text-text-secondary transition-all duration-150 hover:bg-background hover:text-text-primary"
            >
              <config.Icon />
              <span>{config.name}</span>
            </a>
          )}

          <form
            action={logout}
            className="w-full"
          >
            <button
              type="submit"
              className="flex w-full items-center gap-3 px-4 py-2 text-sm text-error transition-all duration-150 hover:bg-background"
            >
              <LogoutOutlined className="h-5 w-5" />
              <span>Sair</span>
            </button>
          </form>
        </div>
      </fieldset>
    </details>
  )
}
