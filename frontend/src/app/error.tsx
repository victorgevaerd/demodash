'use client'

import ArrowBackIcon from '@mui/icons-material/ArrowBack'
import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline'
import RefreshIcon from '@mui/icons-material/Refresh'
import Link from 'next/link'

import { Logo } from '@/components/app/logo'

type RootErrorProps = {
  error: Error & { digest?: string }
  reset: () => void
}

export default function RootError({ error, reset }: Readonly<RootErrorProps>) {
  return (
    <div className="flex min-h-screen flex-col bg-background">
      <header className="flex h-16 w-full flex-shrink-0 items-center border-b border-surface bg-background px-4">
        <Logo />
      </header>

      <main className="flex flex-1 flex-col items-center justify-center p-4 text-center">
        <ErrorOutlineIcon
          className="text-error"
          sx={{ fontSize: '5rem' }}
        />
        <h1 className="mt-4 text-3xl font-bold text-text-primary">Algo deu errado</h1>
        <p className="mt-2 text-lg text-text-secondary">
          Houve um problema ao carregar a página. Por favor, tente novamente.
        </p>

        {process.env.NODE_ENV === 'development' && (error.message || error.digest) && (
          <pre className="mt-4 max-w-xl overflow-x-auto rounded-md bg-surface p-3 text-left text-sm text-error">
            {error.message || (error.digest != null ? `digest: ${error.digest}` : '')}
          </pre>
        )}

        <div className="mt-8 flex items-center gap-4">
          <button
            onClick={reset}
            className="flex items-center gap-2 rounded-md bg-action-primary px-5 py-2.5 text-sm font-semibold text-white transition-all duration-200 hover:bg-action-primary/80"
          >
            <RefreshIcon sx={{ fontSize: '1.1rem' }} />
            Tentar Novamente
          </button>
          <Link
            href="/"
            className="flex items-center gap-2 rounded-md border border-surface px-5 py-2.5 text-sm font-medium text-text-secondary transition-all duration-200 hover:border-text-secondary hover:text-text-primary"
          >
            <ArrowBackIcon sx={{ fontSize: '1.1rem' }} />
            Voltar para a Home
          </Link>
        </div>
      </main>
    </div>
  )
}
