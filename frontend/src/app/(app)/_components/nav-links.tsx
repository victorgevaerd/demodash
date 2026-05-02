'use client'

import { AccountBalanceOutlined } from '@mui/icons-material'
import CalendarMonthOutlined from '@mui/icons-material/CalendarMonthOutlined'
import HomeOutlined from '@mui/icons-material/HomeOutlined'
import PersonOutlineOutlined from '@mui/icons-material/PersonOutlineOutlined'
import SettingsOutlined from '@mui/icons-material/SettingsOutlined'
import Link from 'next/link'
import { usePathname } from 'next/navigation'

import { cn } from '@/lib/utils'

export type NavLinkItem = {
  href: string
  name: string
  Icon: React.ElementType
  showSideNav: boolean
  showBottomNav: boolean
}

export const NAV_LINKS_RECORD: Record<
  'home' | 'calendario' | 'financeiro' | 'perfil' | 'config',
  NavLinkItem
> = {
  home: {
    name: 'Início',
    href: '/',
    Icon: HomeOutlined,
    showSideNav: true,
    showBottomNav: true,
  },
  calendario: {
    name: 'Calendário',
    href: '/calendario',
    Icon: CalendarMonthOutlined,
    showSideNav: true,
    showBottomNav: true,
  },
  financeiro: {
    name: 'Financeiro',
    href: '/financeiro',
    Icon: AccountBalanceOutlined,
    showSideNav: true,
    showBottomNav: true,
  },
  perfil: {
    name: 'Perfil',
    href: '/profile',
    Icon: PersonOutlineOutlined,
    showSideNav: false,
    showBottomNav: false,
  },
  config: {
    name: 'Configurações',
    href: '/configuracoes',
    Icon: SettingsOutlined,
    showSideNav: true,
    showBottomNav: true,
  },
}

type NavLinkItemProps = {
  href: string
  name: string
  icon: React.ElementType
  onLinkClick?: () => void
}

export function NavLinkItem({ href, name, icon: Icon, onLinkClick }: Readonly<NavLinkItemProps>) {
  const pathname = usePathname()
  const isActive = pathname === href

  return (
    <Link
      href={href}
      onClick={onLinkClick}
      className={cn(
        'group flex items-center gap-3 rounded-md px-3 py-2 text-sm font-medium text-text-secondary transition-all duration-200 hover:bg-surface hover:text-text-primary',
        isActive && 'bg-brand-primary/10 text-brand-primary'
      )}
    >
      <Icon className="h-5 w-5" />
      <span>{name}</span>
    </Link>
  )
}

type NavLinksProps = {
  onLinkClick?: () => void
}

export function NavLinks({ onLinkClick }: Readonly<NavLinksProps>) {
  return (
    <nav className="flex flex-col gap-1">
      {Object.values(NAV_LINKS_RECORD)
        .filter(link => link.showSideNav)
        .map(link => (
          <NavLinkItem
            key={link.name}
            href={link.href}
            name={link.name}
            icon={link.Icon}
            onLinkClick={onLinkClick}
          />
        ))}
    </nav>
  )
}
