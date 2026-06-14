'use client'

import Link from 'next/link'
import { usePathname } from 'next/navigation'

import { cn } from '@/lib/utils'
import type { MeData } from '@/utils/auth'
import { hasAuthority } from '@/utils/auth'

import { isRouteActive, NAV_LINKS_RECORD } from './nav-links'

type Props = { me: MeData }

export function BottomNav({ me }: Readonly<Props>) {
  const pathname = usePathname()

  const links = Object.values(NAV_LINKS_RECORD).filter(
    link =>
      link.showBottomNav &&
      (!link.requiredAnyOf ||
        link.requiredAnyOf.some(p => hasAuthority(me, p as Parameters<typeof hasAuthority>[1])))
  )

  return (
    <nav className="fixed bottom-0 z-30 w-full border-t border-surface bg-background">
      <div
        className="mx-auto grid max-w-lg"
        style={{
          gridTemplateColumns: `repeat(${links.length.toString()}, minmax(0, 1fr))`,
        }}
      >
        {links.map(link => {
          const isActive = isRouteActive(pathname, link.href)
          const Icon = link.Icon
          return (
            <Link
              key={link.name}
              href={link.href}
              className={cn(
                'group flex flex-col items-center justify-center p-2 text-xs font-medium text-text-secondary transition-all duration-200 hover:bg-surface hover:text-text-primary',
                isActive && 'text-brand-primary'
              )}
            >
              <Icon className="h-6 w-6" />
              <span className="mt-1 whitespace-nowrap">{link.shortName ?? link.name}</span>
            </Link>
          )
        })}
      </div>
    </nav>
  )
}
