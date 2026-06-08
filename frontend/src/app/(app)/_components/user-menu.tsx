'use client'

import LogoutOutlined from '@mui/icons-material/LogoutOutlined'
import * as DropdownMenu from '@radix-ui/react-dropdown-menu'

import { logout } from '@/app/login/_actions'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import { NAV_LINKS_RECORD } from './nav-links'

type Props = { me: MeData }

function inicialDoMembro(me: MeData): string {
  const fromNome = me.nome?.trim().charAt(0)
  const fromUsername = me.username.trim().charAt(0)
  return (fromNome ?? fromUsername).toUpperCase() || '?'
}

const itemClassName =
  'flex w-full items-center gap-3 px-4 py-2 text-sm text-text-secondary outline-none transition-all duration-150 data-[highlighted]:bg-background data-[highlighted]:text-text-primary'

export function UserMenu({ me }: Readonly<Props>) {
  const { href: perfilNavHref, Icon: PerfilNavIcon, name: perfilNavName } = NAV_LINKS_RECORD.perfil
  const config = NAV_LINKS_RECORD.config
  const canShowConfig =
    !config.requiredAnyOf ||
    config.requiredAnyOf.some(p => hasAuthority(me, p as Parameters<typeof hasAuthority>[1]))

  return (
    <DropdownMenu.Root>
      <DropdownMenu.Trigger asChild>
        <button
          className="flex h-10 w-10 cursor-pointer items-center justify-center rounded-full bg-surface text-text-secondary transition-all duration-200 hover:bg-action-primary/20 hover:text-text-primary focus:outline-none focus:ring-2 focus:ring-action-primary focus:ring-offset-2 focus:ring-offset-background data-[state=open]:bg-action-primary/20 data-[state=open]:text-text-primary"
          aria-label="Abrir menu do usuário"
        >
          <span className="font-semibold">{inicialDoMembro(me)}</span>
        </button>
      </DropdownMenu.Trigger>

      <DropdownMenu.Portal>
        <DropdownMenu.Content
          align="end"
          sideOffset={8}
          className="z-50 w-48 rounded-md bg-surface shadow-lg ring-1 ring-black ring-opacity-5 focus:outline-none"
        >
          <DropdownMenu.Item asChild>
            <a
              href={perfilNavHref}
              className={itemClassName}
            >
              <PerfilNavIcon />
              <span>{perfilNavName}</span>
            </a>
          </DropdownMenu.Item>
          {canShowConfig && (
            <DropdownMenu.Item asChild>
              <a
                href={config.href}
                className={itemClassName}
              >
                <config.Icon />
                <span>{config.name}</span>
              </a>
            </DropdownMenu.Item>
          )}

          <DropdownMenu.Item
            onSelect={() => {
              void logout()
            }}
            className="flex w-full items-center gap-3 px-4 py-2 text-sm text-error outline-none transition-all duration-150 data-[highlighted]:bg-background"
          >
            <LogoutOutlined className="h-5 w-5" />
            <span>Sair</span>
          </DropdownMenu.Item>
        </DropdownMenu.Content>
      </DropdownMenu.Portal>
    </DropdownMenu.Root>
  )
}
