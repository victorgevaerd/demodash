'use client'

import { AccountBalanceOutlined } from '@mui/icons-material'
import CalendarMonthOutlined from '@mui/icons-material/CalendarMonthOutlined'
import ChecklistOutlined from '@mui/icons-material/ChecklistOutlined'
import HomeOutlined from '@mui/icons-material/HomeOutlined'
import PersonOutlineOutlined from '@mui/icons-material/PersonOutlineOutlined'
import SettingsOutlined from '@mui/icons-material/SettingsOutlined'
import Link from 'next/link'
import { usePathname } from 'next/navigation'

import { Permissions } from '@/lib/auth/permissions.generated'
import { cn } from '@/lib/utils'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

/**
 * Determina se uma rota está ativa para fins de destaque no nav.
 *
 * Regras:
 * - href='/' → match exato (evita que '/' case todos os caminhos via startsWith).
 * - demais hrefs → exact match OU pathname começa com href + '/' (sub-rotas).
 *
 * Exemplos:
 *   isRouteActive('/configuracoes/perfis', '/configuracoes') === true
 *   isRouteActive('/configuracoes', '/')                     === false
 *   isRouteActive('/', '/')                                  === true
 */
export function isRouteActive(pathname: string, href: string): boolean {
  if (href === '/') return pathname === '/'
  return pathname === href || pathname.startsWith(href + '/')
}

export type NavLinkItem = {
  href: string
  name: string
  /** Rótulo alternativo, mais curto, usado no bottom-nav (mobile). */
  shortName?: string
  Icon: React.ElementType
  showSideNav: boolean
  showBottomNav: boolean
  utility?: boolean
  requiredAnyOf?: readonly string[]
}

export const NAV_LINKS_RECORD: Record<
  'home' | 'calendario' | 'financeiro' | 'frequencia' | 'perfil' | 'config',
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
  frequencia: {
    name: 'Frequência',
    href: '/frequencia',
    Icon: ChecklistOutlined,
    showSideNav: true,
    showBottomNav: true,
  },
  financeiro: {
    name: 'Financeiro',
    href: '/financeiro',
    Icon: AccountBalanceOutlined,
    showSideNav: true,
    showBottomNav: true,
    requiredAnyOf: [Permissions.FINANCEIRO_LER_TUDO] as const,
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
    shortName: 'Config.',
    href: '/configuracoes',
    Icon: SettingsOutlined,
    showSideNav: true,
    showBottomNav: true,
    utility: true,
    requiredAnyOf: [
      Permissions.ROLE_LISTAR,
      Permissions.USUARIO_LISTAR,
      Permissions.FINANCEIRO_LER_TUDO,
      Permissions.FINANCEIRO_CATEGORIA_CRIAR,
      Permissions.FINANCEIRO_CATEGORIA_EDITAR,
      Permissions.FINANCEIRO_CATEGORIA_DELETAR,
    ],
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
  const isActive = isRouteActive(pathname, href)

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
