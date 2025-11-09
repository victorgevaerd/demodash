'use client'

import MenuOutlined from '@mui/icons-material/MenuOutlined'
import NotificationsOutlined from '@mui/icons-material/NotificationsOutlined'
import Image from 'next/image'

import { UserMenu } from './user-menu'

type HeaderProps = {
  isMobileMenuOpen: boolean
  setIsMobileMenuOpen: (isOpen: boolean) => void
}

export function Header({ isMobileMenuOpen, setIsMobileMenuOpen }: Readonly<HeaderProps>) {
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

      <div className="flex flex-shrink-0 items-center gap-3">
        <Image
          src="/demodash-logo.svg"
          alt="Logo DemoDash"
          width={30}
          height={30}
          className="lb:h-10 rounded-full lg:w-10"
        />
        <span className="text-md font-bold text-text-primary lg:text-xl">DEMODASH</span>
      </div>

      <div className="ml-auto flex items-center gap-4 lg:pr-2">
        <button
          className="flex h-10 w-10 items-center justify-center rounded-full text-text-secondary transition-all duration-200 hover:bg-surface hover:text-text-primary"
          aria-label="Ver notificações"
        >
          <NotificationsOutlined className="h-6 w-6" />
        </button>
        <UserMenu />
      </div>
    </header>
  )
}
