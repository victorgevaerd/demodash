'use client'

import ChevronLeftOutlined from '@mui/icons-material/ChevronLeftOutlined'
import ChevronRightOutlined from '@mui/icons-material/ChevronRightOutlined'
import { useRef } from 'react'

type Props = {
  rotulo: string
  onAnterior: () => void
  onProximo: () => void
  ariaLabelAnterior?: string
  ariaLabelProximo?: string
  mes?: string
  onSelecionarMes?: (mes: string) => void
}

/**
 * Stepper de navegação de período (‹ rótulo ›), usado dentro das abas de
 * gráfico. O significado do "período" depende da aba/dataset (semana, mês
 * ou ano) — quem chama decide o passo e formata o rótulo. Quando `mes` e
 * `onSelecionarMes` são informados, o rótulo também é clicável e abre um
 * seletor nativo de mês (igual ao `MesSelector` do dashboard).
 */
export function PeriodoStepper({
  rotulo,
  onAnterior,
  onProximo,
  ariaLabelAnterior = 'Período anterior',
  ariaLabelProximo = 'Próximo período',
  mes,
  onSelecionarMes,
}: Readonly<Props>) {
  const inputRef = useRef<HTMLInputElement>(null)

  return (
    <div className="flex items-center gap-0 rounded-lg border-0 bg-transparent p-0 focus-within:border-primary md:gap-1 md:border md:border-white/10 md:bg-surface md:p-1">
      <button
        type="button"
        aria-label={ariaLabelAnterior}
        onClick={onAnterior}
        className="rounded-md p-1 text-text-secondary transition-colors hover:bg-background hover:text-text-primary md:p-1.5"
      >
        <ChevronLeftOutlined fontSize="small" />
      </button>
      {mes !== undefined && onSelecionarMes ? (
        <>
          <button
            type="button"
            onClick={() => inputRef.current?.showPicker()}
            className="min-w-[4.5rem] rounded-md px-1 py-1 text-center text-sm font-medium text-text-primary transition-colors hover:bg-background md:min-w-[7rem] md:px-2"
          >
            {rotulo}
          </button>
          <input
            ref={inputRef}
            type="month"
            aria-label="Selecionar mês"
            value={mes}
            onChange={e => {
              if (e.target.value) onSelecionarMes(e.target.value)
            }}
            className="sr-only"
          />
        </>
      ) : (
        <span className="min-w-[4.5rem] px-1 py-1 text-center text-sm font-medium text-text-primary md:min-w-[7rem] md:px-2">
          {rotulo}
        </span>
      )}
      <button
        type="button"
        aria-label={ariaLabelProximo}
        onClick={onProximo}
        className="rounded-md p-1 text-text-secondary transition-colors hover:bg-background hover:text-text-primary md:p-1.5"
      >
        <ChevronRightOutlined fontSize="small" />
      </button>
    </div>
  )
}
