'use client'

import ArrowBackIcon from '@mui/icons-material/ArrowBack'
import Link from 'next/link'

import { Logo } from '@/components/app/logo'

export default function NotFound() {
  return (
    <div className="flex min-h-screen flex-col bg-background">
      <header className="flex h-16 w-full flex-shrink-0 items-center border-b border-surface bg-background px-4">
        <Logo />
      </header>

      <main className="flex flex-1 flex-col items-center justify-center p-4 text-center">
        <h1 className="text-6xl font-bold text-action-primary">404</h1>
        <h2 className="mt-4 text-3xl font-semibold text-text-primary">Página Não Encontrada</h2>
        <p className="mt-2 text-lg text-text-secondary">
          Desculpe, a página que você está procurando não existe ou foi movida.
        </p>
        <Link
          href="/"
          className="group mt-8 flex items-center gap-2 rounded-md bg-action-primary px-4 py-2 text-sm font-medium text-white transition-all duration-200 hover:bg-action-primary/80"
        >
          <ArrowBackIcon className="h-5 w-5" />
          <span>Voltar para a Home</span>
        </Link>
      </main>
    </div>
  )
}
