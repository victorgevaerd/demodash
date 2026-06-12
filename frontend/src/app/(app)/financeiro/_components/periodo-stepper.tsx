'use client'

import ChevronLeftOutlined from '@mui/icons-material/ChevronLeftOutlined'
import ChevronRightOutlined from '@mui/icons-material/ChevronRightOutlined'

type Props = {
  rotulo: string
  onAnterior: () => void
  onProximo: () => void
  ariaLabelAnterior?: string
  ariaLabelProximo?: string
}

/**
 * Stepper de navegação de período (‹ rótulo ›), usado dentro das abas de
 * gráfico. O significado do "período" depende da aba/dataset (semana, mês
 * ou ano) — quem chama decide o passo e formata o rótulo.
 */
export function PeriodoStepper({
  rotulo,
  onAnterior,
  onProximo,
  ariaLabelAnterior = 'Período anterior',
  ariaLabelProximo = 'Próximo período',
}: Readonly<Props>) {
  return (
    <div className="flex items-center gap-1 rounded-lg border border-white/10 bg-surface p-1 focus-within:border-primary">
      <button
        type="button"
        aria-label={ariaLabelAnterior}
        onClick={onAnterior}
        className="rounded-md p-1.5 text-text-secondary transition-colors hover:bg-background hover:text-text-primary"
      >
        <ChevronLeftOutlined fontSize="small" />
      </button>
      <span className="min-w-[7rem] px-2 py-1 text-center text-sm font-medium text-text-primary">
        {rotulo}
      </span>
      <button
        type="button"
        aria-label={ariaLabelProximo}
        onClick={onProximo}
        className="rounded-md p-1.5 text-text-secondary transition-colors hover:bg-background hover:text-text-primary"
      >
        <ChevronRightOutlined fontSize="small" />
      </button>
    </div>
  )
}
