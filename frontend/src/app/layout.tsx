import './globals.css'

import type { Metadata, Viewport } from 'next'
import { Inter } from 'next/font/google'

import { ServiceWorkerRegister } from '@/components/app/service-worker-register'
import { cn } from '@/lib/utils'

const inter = Inter({ subsets: ['latin'] })

export const metadata: Metadata = {
  title: {
    template: '%s | DeMoDash',
    default: 'DeMoDash',
  },
  description: 'Plataforma de gerenciamento para Capítulos DeMolay.',
  manifest: '/manifest.webmanifest',
  appleWebApp: {
    capable: true,
    title: 'DeMoDash',
    statusBarStyle: 'black-translucent',
  },
}

export const viewport: Viewport = {
  themeColor: '#263240',
}

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  return (
    <html lang="pt-BR">
      <body className={cn(inter.className, 'bg-background text-text-primary antialiased')}>
        <ServiceWorkerRegister />
        {children}
      </body>
    </html>
  )
}
