'use client'

import type { KeyboardEvent } from 'react'
import { useRef } from 'react'

type Opcao<T extends string> = { value: T; label: string }

type Props<T extends string> = {
  opcoes: Opcao<T>[]
  valor: T
  onChange: (valor: T) => void
  ariaLabel: string
}

/**
 * Grupo de chips para selecionar o dataset exibido em uma aba de gráfico
 * (ex.: "Despesas por categoria" / "Receitas por categoria"). Em telas
 * estreitas, mantém os chips em uma única linha com rolagem horizontal.
 *
 * Navegação por teclado segue o padrão de `radiogroup`: apenas o chip
 * selecionado é focável (tabindex roving) e as setas movem a seleção entre
 * as opções.
 */
export function GraficoChips<T extends string>({
  opcoes,
  valor,
  onChange,
  ariaLabel,
}: Readonly<Props<T>>) {
  const botaoRefs = useRef<(HTMLButtonElement | null)[]>([])

  const selecionar = (index: number) => {
    onChange(opcoes[index].value)
    botaoRefs.current[index]?.focus()
  }

  const onKeyDown = (e: KeyboardEvent<HTMLButtonElement>, index: number) => {
    switch (e.key) {
      case 'ArrowRight':
      case 'ArrowDown':
        e.preventDefault()
        selecionar((index + 1) % opcoes.length)
        break
      case 'ArrowLeft':
      case 'ArrowUp':
        e.preventDefault()
        selecionar((index - 1 + opcoes.length) % opcoes.length)
        break
      case 'Home':
        e.preventDefault()
        selecionar(0)
        break
      case 'End':
        e.preventDefault()
        selecionar(opcoes.length - 1)
        break
    }
  }

  return (
    <div
      role="radiogroup"
      aria-label={ariaLabel}
      className="flex flex-nowrap gap-2 overflow-x-auto [scrollbar-width:none] hover:[scrollbar-width:thin] [&::-webkit-scrollbar]:h-0 hover:[&::-webkit-scrollbar]:h-1.5"
    >
      {opcoes.map((opcao, index) => (
        <button
          key={opcao.value}
          ref={el => {
            botaoRefs.current[index] = el
          }}
          type="button"
          role="radio"
          aria-checked={valor === opcao.value}
          tabIndex={valor === opcao.value ? 0 : -1}
          onClick={() => {
            onChange(opcao.value)
          }}
          onKeyDown={e => {
            onKeyDown(e, index)
          }}
          className={`shrink-0 rounded-full px-3 py-1.5 text-sm font-medium transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary ${
            valor === opcao.value
              ? 'bg-action-primary text-white'
              : 'bg-white/5 text-text-secondary hover:bg-white/10 hover:text-text-primary'
          }`}
        >
          {opcao.label}
        </button>
      ))}
    </div>
  )
}
