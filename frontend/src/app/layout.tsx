import './globals.css'

import type { Metadata } from 'next'
import { Inter } from 'next/font/google'

import { cn } from '@/lib/utils'

const inter = Inter({ subsets: ['latin'] })

export const metadata: Metadata = {
  title: {
    template: '%s | DeMoDash',
    default: 'DeMoDash',
  },
  description: 'Plataforma de gerenciamento para Capítulos DeMolay.',
}

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  return (
    <html lang="pt-BR">
      <body className={cn(inter.className, 'bg-background text-text-primary antialiased')}>
        {children}
      </body>
    </html>
  )
}
