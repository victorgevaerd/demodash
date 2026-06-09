type PaginationProps = {
  page: number
  totalPages: number
  onPrev: () => void
  onNext: () => void
}

/**
 * Controles de paginação reutilizáveis (anterior / indicador / próxima).
 *
 * Não renderiza nada quando há somente uma página, mantendo o layout
 * limpo em listagens pequenas.
 */
export function Pagination({ page, totalPages, onPrev, onNext }: Readonly<PaginationProps>) {
  if (totalPages <= 1) return null

  return (
    <div className="flex items-center justify-center gap-2 pt-2">
      <button
        type="button"
        onClick={onPrev}
        disabled={page === 0}
        className="rounded px-3 py-1 text-sm text-text-secondary transition-colors hover:text-text-primary disabled:opacity-40"
      >
        Anterior
      </button>
      <span className="text-sm text-text-secondary">
        {page + 1} / {totalPages}
      </span>
      <button
        type="button"
        onClick={onNext}
        disabled={page + 1 >= totalPages}
        className="rounded px-3 py-1 text-sm text-text-secondary transition-colors hover:text-text-primary disabled:opacity-40"
      >
        Próxima
      </button>
    </div>
  )
}
