'use client'

import { ThemeProvider } from '@mui/material/styles'
import { DatePicker, LocalizationProvider } from '@mui/x-date-pickers'
import { AdapterDateFns } from '@mui/x-date-pickers/AdapterDateFns'
import { ptBR } from 'date-fns/locale'
import type { ReactNode } from 'react'
import { useState } from 'react'

import { muiDarkTheme } from '@/lib/mui-theme'
import { formatarDataLocal, parseDataLocal } from '@/utils/formatters'

/**
 * Sobrescreve os placeholders padrão (`DD/MM/AAAA`) do locale `ptBR` por
 * versões minúsculas, para igualar ao placeholder dos demais `FormInput`.
 */
export const pickerLocaleText = {
  fieldDayPlaceholder: () => 'dd',
  fieldMonthPlaceholder: () => 'mm',
  fieldYearPlaceholder: () => 'aaaa',
  fieldHoursPlaceholder: () => 'hh',
  fieldMinutesPlaceholder: () => 'mm',
}

/**
 * Estilos para `TextField`/`Autocomplete` padrão do MUI (classes `MuiOutlinedInput-*`)
 * para igualar ao `FormInput` (fundo, borda, anel de foco). Os date pickers usam classes
 * próprias (`MuiPickersOutlinedInput-*`) — ver `pickerTextFieldSx`.
 */
export const outlinedInputSx = {
  width: '100%',
  '& .MuiOutlinedInput-root': {
    backgroundColor: 'rgba(38,50,64,0.7)',
    borderRadius: '0.375rem',
    fontSize: '0.875rem',
    color: '#F2F2F2',
  },
  '& .MuiOutlinedInput-notchedOutline': {
    border: 'none',
  },
  '& .MuiOutlinedInput-root:hover .MuiOutlinedInput-notchedOutline': {
    border: 'none',
  },
  '& .MuiOutlinedInput-root.Mui-focused': {
    boxShadow: 'inset 0 0 0 2px #3FA697',
  },
  '& .MuiOutlinedInput-root.Mui-focused .MuiOutlinedInput-notchedOutline': {
    border: 'none',
  },
  '& .MuiIconButton-root': {
    color: '#B0B8C0',
  },
}

/** Estilos dos pickers MUI para igualar ao `FormInput` (fundo, borda, anel de foco). */
export const pickerTextFieldSx = {
  width: '100%',
  '& .MuiPickersOutlinedInput-root': {
    backgroundColor: 'rgba(38,50,64,0.7)',
    borderRadius: '0.375rem',
    fontSize: '0.875rem',
    color: '#F2F2F2',
    paddingLeft: '0.75rem',
    paddingRight: '0.75rem',
  },
  '& .MuiPickersOutlinedInput-notchedOutline': {
    border: 'none',
  },
  '& .MuiPickersOutlinedInput-root:hover .MuiPickersOutlinedInput-notchedOutline': {
    border: 'none',
  },
  '& .MuiPickersOutlinedInput-root.Mui-focused': {
    boxShadow: 'inset 0 0 0 2px #3FA697',
  },
  '& .MuiPickersOutlinedInput-root.Mui-focused .MuiPickersOutlinedInput-notchedOutline': {
    border: 'none',
  },
  '& .MuiPickersInputBase-sectionsContainer': {
    padding: '0.625rem 0',
    color: '#F2F2F2',
  },
  '& .MuiIconButton-root': {
    color: '#B0B8C0',
  },
}

/** Variante com anel vermelho de erro. */
export const pickerTextFieldSxError = {
  ...pickerTextFieldSx,
  '& .MuiPickersOutlinedInput-root': {
    ...(pickerTextFieldSx['& .MuiPickersOutlinedInput-root'] as object),
    boxShadow: 'inset 0 0 0 2px #BF3F3F',
  },
  '& .MuiPickersOutlinedInput-root.Mui-focused': {
    boxShadow: 'inset 0 0 0 2px #BF3F3F',
  },
}

/**
 * Tema escuro + locale pt-BR (com placeholders minúsculos) compartilhados por
 * todos os date/datetime pickers da aplicação.
 */
export function PickerProvider({ children }: Readonly<{ children: ReactNode }>) {
  return (
    <ThemeProvider theme={muiDarkTheme}>
      <LocalizationProvider
        dateAdapter={AdapterDateFns}
        adapterLocale={ptBR}
        localeText={pickerLocaleText}
      >
        {children}
      </LocalizationProvider>
    </ThemeProvider>
  )
}

type FormDatePickerProps = {
  label: string
  name: string
  /** Valor em "YYYY-MM-DD", ou "" quando vazio. */
  value: string
  /** Emite o novo valor em "YYYY-MM-DD", ou "" quando inválido/vazio. */
  onChange: (value: string) => void
  isRequired?: boolean
  errorMessage?: string
  /** Esconde a área de mensagem (erro/"Obrigatório") — uso em filtros compactos. */
  hideHint?: boolean
}

/**
 * Campo de data único, com a mesma aparência do `FormInput` (fundo, borda,
 * anel de foco) e o popper estilizado do MUI. Espelha o layout de label e
 * mensagem de erro/obrigatório do `FormInput`.
 */
export function FormDatePicker({
  label,
  name,
  value,
  onChange,
  isRequired,
  errorMessage,
  hideHint,
}: Readonly<FormDatePickerProps>) {
  let message: ReactNode = null
  if (errorMessage) {
    message = <p className="text-error">{errorMessage}</p>
  } else if (isRequired) {
    message = <p className="text-text-secondary">Obrigatório</p>
  }

  // Estado interno em `Date | null`, controlado pelo MUI. Evita que edições
  // parciais (ex.: só o ano preenchido, que o MUI reporta como `null`) sejam
  // convertidas para `''` -> `value={null}`, o que reseta as seções de
  // dia/mês já digitadas. O valor "YYYY-MM-DD" só é propagado ao pai quando
  // a data fica completa/válida ou totalmente vazia.
  const [internalValue, setInternalValue] = useState<Date | null>(() => parseDataLocal(value))

  // Sincroniza com a prop `value` quando ela muda externamente (ex.: dados
  // carregados de forma assíncrona no form de edição, ou reset do form).
  // Padrão "ajustar estado durante a renderização" do React, sem `useEffect`.
  const [prevValue, setPrevValue] = useState(value)
  if (value !== prevValue) {
    setPrevValue(value)
    setInternalValue(parseDataLocal(value))
  }

  function emit(date: Date | null) {
    setInternalValue(date)
    const next = !date || Number.isNaN(date.getTime()) ? '' : formatarDataLocal(date)
    // Pré-sincroniza `prevValue` com o valor que estamos emitindo: o "eco" da
    // própria emissão (prop `value` atualizada pelo pai) não deve disparar o
    // resync acima, que reconstruiria `internalValue` a partir da string e
    // resetaria as seções (ex.: ao editar uma data já completa).
    setPrevValue(next)
    onChange(next)
  }

  return (
    <div className="w-full">
      <label
        htmlFor={name}
        className="block text-sm font-medium text-text-secondary"
      >
        {label} {isRequired && <span className="text-error">*</span>}
      </label>
      <div className="mt-2">
        <PickerProvider>
          <DatePicker
            value={internalValue}
            onChange={emit}
            format="dd/MM/yyyy"
            slotProps={{
              textField: {
                id: name,
                name,
                'aria-invalid': !!errorMessage,
                sx: errorMessage ? pickerTextFieldSxError : pickerTextFieldSx,
              },
            }}
          />
        </PickerProvider>
      </div>

      {!hideHint && <div className="mt-1 min-h-[1.25rem] text-xs">{message}</div>}
    </div>
  )
}
