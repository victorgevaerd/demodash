'use client'

import { useState } from 'react'

import { BottomNav } from './_components/bottom-nav'
import { Header } from './_components/header'
import { SideNav } from './_components/side-nav'

export default function AppLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  const [isMobileMenuOpen, setIsMobileMenuOpen] = useState(false)

  return (
    <div className="flex min-h-screen flex-col bg-background">
      <Header
        isMobileMenuOpen={isMobileMenuOpen}
        setIsMobileMenuOpen={setIsMobileMenuOpen}
      />

      <div className="flex flex-1 overflow-hidden">
        <SideNav
          isMobileMenuOpen={isMobileMenuOpen}
          setIsMobileMenuOpen={setIsMobileMenuOpen}
        />

        <main className="flex-1 overflow-y-auto p-4 pb-16 lg:p-6 lg:pb-6">{children}</main>
      </div>

      <div className="block lg:hidden">
        <BottomNav />
      </div>
    </div>
  )
}
