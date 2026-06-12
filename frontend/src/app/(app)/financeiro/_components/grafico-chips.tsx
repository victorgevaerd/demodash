'use client'

type Opcao<T extends string> = { value: T; label: string }

type Props<T extends string> = {
  opcoes: Opcao<T>[]
  valor: T
  onChange: (valor: T) => void
  ariaLabel: string
}

/**
 * Grupo de chips para selecionar o dataset exibido em uma aba de gráfico
 * (ex.: "Despesas por categoria" / "Receitas por categoria"). Responsivo:
 * quebra para a linha de baixo quando não há espaço.
 */
export function GraficoChips<T extends string>({
  opcoes,
  valor,
  onChange,
  ariaLabel,
}: Readonly<Props<T>>) {
  return (
    <div
      role="radiogroup"
      aria-label={ariaLabel}
      className="flex flex-wrap gap-2"
    >
      {opcoes.map(opcao => (
        <button
          key={opcao.value}
          type="button"
          role="radio"
          aria-checked={valor === opcao.value}
          onClick={() => {
            onChange(opcao.value)
          }}
          className={`rounded-full px-3 py-1.5 text-sm font-medium transition-colors focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary ${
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
