type ListErrorProps = {
  /** Mensagem de erro exibida ao usuário. */
  message: string
  /** Callback para recarregar os dados. Se fornecido, exibe botão "Tentar novamente". */
  onRetry?: () => void
}

/**
 * Estado de erro para listagens SWR.
 * Unifica o padrão de feedback de erro em role-list e usuario-list.
 */
export function ListError({ message, onRetry }: Readonly<ListErrorProps>) {
  return (
    <div
      role="alert"
      className="py-8 text-center text-sm text-error"
    >
      {message}
      {onRetry && (
        <>
          {' '}
          <button
            type="button"
            onClick={onRetry}
            className="underline"
          >
            Tentar novamente
          </button>
        </>
      )}
    </div>
  )
}
