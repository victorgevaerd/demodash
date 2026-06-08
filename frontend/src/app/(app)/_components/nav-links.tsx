'use client'

import { AccountBalanceOutlined } from '@mui/icons-material'
import BarChartOutlined from '@mui/icons-material/BarChartOutlined'
import CalendarMonthOutlined from '@mui/icons-material/CalendarMonthOutlined'
import HomeOutlined from '@mui/icons-material/HomeOutlined'
import PersonOutlineOutlined from '@mui/icons-material/PersonOutlineOutlined'
import SettingsOutlined from '@mui/icons-material/SettingsOutlined'
import Link from 'next/link'
import { usePathname } from 'next/navigation'

import { Permissions } from '@/lib/auth/permissions.generated'
import { cn } from '@/lib/utils'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

export type NavLinkItem = {
  href: string
  name: string
  Icon: React.ElementType
  showSideNav: boolean
  showBottomNav: boolean
  utility?: boolean
  requiredAnyOf?: readonly string[]
}

export const NAV_LINKS_RECORD: Record<
  'home' | 'calendario' | 'financeiro' | 'transparencia' | 'perfil' | 'config',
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
    requiredAnyOf: [Permissions.CALENDARIO_LER],
  },
  financeiro: {
    name: 'Financeiro',
    href: '/financeiro',
    Icon: AccountBalanceOutlined,
    showSideNav: true,
    showBottomNav: true,
    requiredAnyOf: [Permissions.FINANCEIRO_LER_TUDO] as const,
  },
  transparencia: {
    name: 'Transparência',
    href: '/transparencia',
    Icon: BarChartOutlined,
    showSideNav: true,
    showBottomNav: true,
    requiredAnyOf: [Permissions.TRANSPARENCIA_LER] as const,
  },
  perfil: {
    name: 'Perfil',
    href: '/perfil',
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
    utility: true,
    requiredAnyOf: [Permissions.ROLE_LISTAR, Permissions.USUARIO_LISTAR],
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
  me: MeData
  onLinkClick?: () => void
}

function isAllowed(link: NavLinkItem, me: MeData): boolean {
  if (!link.requiredAnyOf) return true
  return link.requiredAnyOf.some(p => hasAuthority(me, p as Parameters<typeof hasAuthority>[1]))
}

export function NavLinks({ me, onLinkClick }: Readonly<NavLinksProps>) {
  const mainLinks = Object.values(NAV_LINKS_RECORD).filter(
    link => link.showSideNav && !link.utility && isAllowed(link, me)
  )
  const utilityLinks = Object.values(NAV_LINKS_RECORD).filter(
    link => link.showSideNav && link.utility && isAllowed(link, me)
  )
  return (
    <nav className="flex h-full flex-col gap-1">
      <div className="flex flex-col gap-1">
        {mainLinks.map(link => (
          <NavLinkItem
            key={link.name}
            href={link.href}
            name={link.name}
            icon={link.Icon}
            onLinkClick={onLinkClick}
          />
        ))}
      </div>
      <div className="mt-auto flex flex-col gap-1">
        {utilityLinks.map(link => (
          <NavLinkItem
            key={link.name}
            href={link.href}
            name={link.name}
            icon={link.Icon}
            onLinkClick={onLinkClick}
          />
        ))}
      </div>
    </nav>
  )
}
