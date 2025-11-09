'use client'

import { LogoutOutlined } from '@mui/icons-material'
import Image from 'next/image'
import React from 'react'

import { logout } from '@/app/login/_actions'
import { cn } from '@/lib/utils'

import { NavLinks } from './nav-links'

type SideNavProps = {
  isMobileMenuOpen: boolean
  setIsMobileMenuOpen: (isOpen: boolean) => void
}

export function SideNav({ isMobileMenuOpen, setIsMobileMenuOpen }: Readonly<SideNavProps>) {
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
        <div className="flex flex-shrink-0 items-center gap-3 border-b border-surface p-4 lg:hidden">
          <Image
            src="/demodash-logo.svg"
            alt="Logo DemoDash"
            width={30}
            height={30}
            className="lb:h-10 rounded-full lg:w-10"
          />
          <span className="text-md font-bold text-text-primary lg:text-xl">DEMODASH</span>
        </div>

        <div className="flex-1 overflow-y-auto p-4">
          <NavLinks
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
