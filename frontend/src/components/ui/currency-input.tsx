'use client'

import { useRef } from 'react'

import { inputBaseClass } from '@/lib/ui-classes'
import { cn } from '@/lib/utils'
import { aplicarMascaraMonetaria, formatarMoeda } from '@/utils/formatters'

type CurrencyInputProps = {
  label: string
  name: string
  isRequired?: boolean
  errorMessage?: string
  /** Valor decimal em string (ex.: "1234.56") ou "" quando vazio. */
  value: string
  /** Emite o novo valor decimal em string (ex.: "1234.56") ou "" quando vazio. */
  onChange: (value: string) => void
  id?: string
  'aria-invalid'?: boolean
}

/**
 * Input de valor monetário (BRL) com máscara "preenche da direita":
 * cada dígito digitado entra como centavo, deslocando os demais para a
 * esquerda (ex.: digitar "1234" exibe "R$ 12,34"); backspace remove o
 * último dígito (centavo).
 *
 * O valor externo (`value`/`onChange`) permanece uma string decimal
 * (ex.: "1234.56"), compatível com o schema Zod e o envio à API.
 */
export function CurrencyInput({
  label,
  name,
  isRequired,
  errorMessage,
  value,
  onChange,
  id,
  ...props
}: Readonly<CurrencyInputProps>) {
  const inputId = id ?? name
  const inputRef = useRef<HTMLInputElement>(null)

  const centavos = value && !isNaN(parseFloat(value)) ? Math.round(parseFloat(value) * 100) : 0
  const display = value === '' ? '' : formatarMoeda(centavos / 100)

  function handleChange(e: React.ChangeEvent<HTMLInputElement>) {
    onChange(aplicarMascaraMonetaria(e.target.value))

    // O re-render controlado reposiciona o cursor; mantém sempre no fim,
    // já que a máscara só preenche da direita para a esquerda.
    requestAnimationFrame(() => {
      const input = inputRef.current
      if (input) input.setSelectionRange(input.value.length, input.value.length)
    })
  }

  let message: React.ReactNode = null
  if (errorMessage) {
    message = <p className="text-error">{errorMessage}</p>
  } else if (isRequired) {
    message = <p className="text-text-secondary">Obrigatório</p>
  }

  return (
    <div className="w-full">
      <label
        htmlFor={inputId}
        className="block text-sm font-medium text-text-secondary"
      >
        {label}
      </label>
      <div className="relative mt-2">
        <input
          ref={inputRef}
          id={inputId}
          name={name}
          inputMode="numeric"
          autoComplete="off"
          placeholder="R$ 0,00"
          value={display}
          onChange={handleChange}
          className={cn(
            inputBaseClass,
            'block w-full py-2.5 pl-3 pr-3 text-text-primary [color-scheme:dark] placeholder:text-text-secondary sm:text-sm',
            errorMessage && 'ring-2 ring-inset ring-error focus:ring-error'
          )}
          {...props}
        />
      </div>

      {/* Mensagem de Erro ou Obrigatório */}
      <div className="mt-1 min-h-[1.25rem] text-xs">{message}</div>
    </div>
  )
}
