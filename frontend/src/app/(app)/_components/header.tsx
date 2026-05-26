'use client'

import MenuOutlined from '@mui/icons-material/MenuOutlined'
import NotificationsOutlined from '@mui/icons-material/NotificationsOutlined'

import { Logo } from '@/components/app/logo'
import type { MeData } from '@/utils/auth'

import { UserMenu } from './user-menu'

type HeaderProps = {
  me: MeData
  isMobileMenuOpen: boolean
  setIsMobileMenuOpen: (isOpen: boolean) => void
}

export function Header({ me, isMobileMenuOpen, setIsMobileMenuOpen }: Readonly<HeaderProps>) {
  return (
    <header className="flex h-16 w-full flex-shrink-0 items-center border-b border-surface bg-background px-4">
      <button
        className="mr-2 flex h-10 w-10 items-center justify-center rounded-full text-text-secondary transition-all duration-200 hover:bg-surface hover:text-text-primary lg:hidden"
        onClick={() => {
          setIsMobileMenuOpen(!isMobileMenuOpen)
        }}
        aria-label="Abrir menu de navegação"
      >
        <MenuOutlined className="h-6 w-6" />
      </button>

      <Logo />

      <div className="ml-auto flex items-center gap-4 lg:pr-2">
        <button
          className="flex h-10 w-10 items-center justify-center rounded-full text-text-secondary transition-all duration-200 hover:bg-surface hover:text-text-primary"
          aria-label="Ver notificações"
        >
          <NotificationsOutlined className="h-6 w-6" />
        </button>
        <UserMenu me={me} />
      </div>
    </header>
  )
}
