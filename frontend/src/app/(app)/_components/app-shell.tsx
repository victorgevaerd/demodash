'use client'

import { useState } from 'react'

import type { MeData } from '@/utils/auth'

import { BottomNav } from './bottom-nav'
import { Header } from './header'
import { SideNav } from './side-nav'

type Props = { me: MeData; children: React.ReactNode }

export function AppShell({ me, children }: Readonly<Props>) {
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false)

  return (
    <div className="flex min-h-screen flex-col bg-background">
      <Header
        me={me}
        isMobileMenuOpen={isMobileMenuOpen}
        setIsMobileMenuOpen={setIsMobileMenuOpen}
      />

      <div className="flex flex-1 overflow-hidden">
        <SideNav
          me={me}
          isMobileMenuOpen={isMobileMenuOpen}
          setIsMobileMenuOpen={setIsMobileMenuOpen}
        />

        <main className="flex-1 overflow-y-auto p-4 pb-16 lg:p-6 lg:pb-6">{children}</main>
      </div>

      <div className="block lg:hidden">
        <BottomNav me={me} />
      </div>
    </div>
  )
}
