'use client'

import { LogoutOutlined } from '@mui/icons-material'
import React from 'react'

import { logout } from '@/app/login/_actions'
import { Logo } from '@/components/app/logo'
import { cn } from '@/lib/utils'
import type { MeData } from '@/utils/auth'

import { NavLinks } from './nav-links'

type SideNavProps = {
  me: MeData
  isMobileMenuOpen: boolean
  setIsMobileMenuOpen: (isOpen: boolean) => void
}

export function SideNav({ me, isMobileMenuOpen, setIsMobileMenuOpen }: Readonly<SideNavProps>) {
  return (
    <React.Fragment>
      {/* Backdrop (Fundo escuro no mobile) */}
      <div
        onClick={() => {
          setIsMobileMenuOpen(false)
        }}
        className={cn(
          'fixed inset-0 z-40 bg-black/50 backdrop-blur-sm transition-opacity duration-300 ease-in-out lg:hidden',
          isMobileMenuOpen ? 'pointer-events-auto opacity-100' : 'pointer-events-none opacity-0'
        )}
      />

      <div
        className={cn(
          'flex w-64 flex-col bg-background transition-transform duration-300 ease-in-out',
          // Mobile (Gaveta)
          'fixed inset-y-0 left-0 z-50 border-r border-surface lg:hidden',
          isMobileMenuOpen ? 'translate-x-0' : '-translate-x-full',
          // Desktop (Fixo)
          'lg:static lg:flex lg:translate-x-0'
        )}
      >
        <div className="border-b border-surface p-4 lg:hidden">
          <Logo />
        </div>

        <div className="flex flex-1 flex-col overflow-y-auto p-4">
          <NavLinks
            me={me}
            onLinkClick={() => {
              setIsMobileMenuOpen(false)
            }}
          />
        </div>

        <div className="border-t border-surface p-4">
          <form action={logout}>
            <button className="group flex w-full items-center gap-3 rounded-md px-3 py-2 text-sm font-medium text-text-secondary transition-all duration-200 hover:bg-surface hover:text-error">
              <LogoutOutlined className="h-5 w-5" />
              <span>Sair</span>
            </button>
          </form>
        </div>
      </div>
    </React.Fragment>
  )
}
