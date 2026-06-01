'use client'

import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline'
import RefreshIcon from '@mui/icons-material/Refresh'

type AppErrorProps = {
  error: Error & { digest?: string }
  reset: () => void
}

export default function AppError({ error, reset }: Readonly<AppErrorProps>) {
  return (
    <div className="flex h-full flex-col items-center justify-center p-4 text-center">
      <div className="w-full max-w-md rounded-xl bg-surface p-10 shadow-lg">
        <ErrorOutlineIcon
          className="text-error"
          sx={{ fontSize: '4rem' }}
        />
        <h1 className="mt-4 text-2xl font-bold text-text-primary">Algo deu errado</h1>
        <p className="mt-2 text-text-secondary">Houve um problema ao carregar esta página.</p>

        {process.env.NODE_ENV === 'development' && (error.message || error.digest) ? (
          <pre className="mt-4 overflow-x-auto rounded-md bg-background p-3 text-left text-sm text-error">
            {error.message || (error.digest != null ? `digest: ${error.digest}` : '')}
          </pre>
        ) : (
          <p className="mt-4 text-sm text-text-secondary">
            Por favor, tente novamente ou contate o suporte se o problema persistir.
          </p>
        )}

        <button
          onClick={reset}
          className="mt-6 flex w-full items-center justify-center gap-2 rounded-md bg-action-primary px-4 py-2.5 text-sm font-semibold text-white transition-all duration-200 hover:bg-action-primary/80"
        >
          <RefreshIcon sx={{ fontSize: '1.1rem' }} />
          Tentar Novamente
        </button>
      </div>
    </div>
  )
}
