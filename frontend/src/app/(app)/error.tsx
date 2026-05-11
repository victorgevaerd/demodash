'use client'

import ErrorOutlineIcon from '@mui/icons-material/ErrorOutline'

type AppErrorProps = {
  error: Error & { digest?: string }
  reset: () => void
}

export default function AppError({ error, reset }: Readonly<AppErrorProps>) {
  return (
    <div className="flex h-full flex-col items-center justify-center rounded-lg bg-surface p-8 text-center shadow-lg">
      <ErrorOutlineIcon
        className="text-error"
        sx={{ fontSize: '4.5rem' }}
      />
      <h1 className="mt-4 text-2xl font-bold text-text-primary">Algo deu errado...</h1>
      <p className="mt-2 text-text-secondary">Houve um problema ao carregar esta página.</p>

      {process.env.NODE_ENV === 'development' && error.message ? (
        <pre className="mt-4 w-full overflow-x-auto rounded-md bg-background p-2 text-left text-sm text-error">
          {error.message}
        </pre>
      ) : (
        <p className="mt-4 text-sm text-text-secondary">
          Por favor, tente novamente ou contate o suporte se o problema persistir.
        </p>
      )}

      <button
        onClick={() => {
          reset()
        }}
        className="mt-6 rounded-md bg-action-primary px-4 py-2 text-sm font-semibold text-white transition-all duration-200 hover:bg-action-primary/80"
      >
        Tentar Novamente
      </button>
    </div>
  )
}
