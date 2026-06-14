'use client'

import CalendarMonthOutlined from '@mui/icons-material/CalendarMonthOutlined'
import Popover from '@mui/material/Popover'
import { ThemeProvider } from '@mui/material/styles'
import { LocalizationProvider } from '@mui/x-date-pickers'
import { AdapterDateFns } from '@mui/x-date-pickers/AdapterDateFns'
import { DateCalendar } from '@mui/x-date-pickers/DateCalendar'
import { ptBR } from 'date-fns/locale'
import type { ReactNode } from 'react'
import { useRef, useState } from 'react'

import { muiDarkTheme } from '@/lib/mui-theme'
import { inputBaseClass } from '@/lib/ui-classes'
import { cn } from '@/lib/utils'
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

/**
 * Limites de data bem amplos para o `DatePicker`, evitando o `minDate`
 * padrão do MUI (1900). Com o padrão, o primeiro dígito do ano (ex.: "1" de
 * "1990") forma uma data temporária de ano 1, que cai fora do range padrão e
 * faz o MUI resetar as seções de dia/mês já digitadas.
 *
 * `new Date(0, 0, 1)` seguido de `setFullYear(0)` evita o ajuste automático
 * do construtor `Date`, que soma 1900 a anos de 0-99.
 */
const minDate = new Date(0, 0, 1)
minDate.setFullYear(0)
const maxDate = new Date(9999, 11, 31)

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

type DateSegments = { day: string; month: string; year: string }

const emptySegments: DateSegments = { day: '', month: '', year: '' }

/** Converte "YYYY-MM-DD" (ou "") nos segmentos exibidos pelos 3 campos. */
function segmentsFromValue(value: string): DateSegments {
  const date = parseDataLocal(value)
  if (!date) return emptySegments
  return {
    day: String(date.getDate()).padStart(2, '0'),
    month: String(date.getMonth() + 1).padStart(2, '0'),
    year: String(date.getFullYear()).padStart(4, '0'),
  }
}

/**
 * Monta a `Date` a partir dos segmentos, validando dia/mês/ano completos e
 * coerentes (ex.: rejeita "31/02/2024", que o `Date` normalizaria para
 * março). Usa `setFullYear` em vez do construtor `Date(ano, ...)` para evitar
 * o ajuste automático que soma 1900 a anos de 0-99.
 */
function buildDate({ day, month, year }: DateSegments): Date | null {
  if (day.length !== 2 || month.length !== 2 || year.length !== 4) return null
  const dia = Number(day)
  const mes = Number(month)
  const ano = Number(year)
  if (mes < 1 || mes > 12 || dia < 1) return null
  const date = new Date(0, 0, 1)
  date.setFullYear(ano, mes - 1, dia)
  if (date.getFullYear() !== ano || date.getMonth() !== mes - 1 || date.getDate() !== dia) {
    return null
  }
  return date
}

/**
 * Campo de data com 3 inputs nativos (dia/mês/ano), com a mesma aparência do
 * `FormInput` (fundo, borda, anel de foco), e um botão de calendário (MUI
 * `DateCalendar`, em popover) para seleção visual.
 *
 * Não usa o `DatePicker` de seção única da MUI: na versão 9.4.0, digitar o
 * primeiro dígito do ano após dia/mês já preenchidos faz a MUI resetar
 * visualmente as seções de dia/mês (bug conhecido, ver mui/mui-x#17752).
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

  const [segments, setSegments] = useState<DateSegments>(() => segmentsFromValue(value))

  // Sincroniza com a prop `value` quando ela muda externamente (ex.: dados
  // carregados de forma assíncrona no form de edição, ou reset do form).
  // Padrão "ajustar estado durante a renderização" do React, sem `useEffect`.
  const [prevValue, setPrevValue] = useState(value)
  if (value !== prevValue) {
    setPrevValue(value)
    setSegments(segmentsFromValue(value))
  }

  const dayRef = useRef<HTMLInputElement>(null)
  const monthRef = useRef<HTMLInputElement>(null)
  const yearRef = useRef<HTMLInputElement>(null)

  const [anchorEl, setAnchorEl] = useState<HTMLElement | null>(null)

  function emit(next: DateSegments) {
    setSegments(next)
    if (next.day === '' && next.month === '' && next.year === '') {
      onChange('')
      return
    }
    const date = buildDate(next)
    onChange(date ? formatarDataLocal(date) : '')
  }

  const segmentClass =
    'bg-transparent border-0 p-0 text-center text-text-primary [color-scheme:dark] placeholder:text-text-secondary focus:outline-none'

  return (
    <div className="w-full">
      <label
        htmlFor={name}
        className="block text-sm font-medium text-text-secondary"
      >
        {label} {isRequired && <span className="text-error">*</span>}
      </label>
      <div className="mt-2">
        <div
          className={cn(
            inputBaseClass,
            'flex items-center gap-1 py-2.5 pl-3 pr-2 text-sm focus-within:ring-2 focus-within:ring-inset focus-within:ring-primary',
            errorMessage && 'ring-2 ring-inset ring-error focus-within:ring-error'
          )}
          aria-invalid={!!errorMessage}
        >
          <input
            id={name}
            name={name}
            aria-label="Dia"
            inputMode="numeric"
            autoComplete="off"
            placeholder="dd"
            maxLength={2}
            className={cn(segmentClass, 'w-6')}
            ref={dayRef}
            value={segments.day}
            onChange={e => {
              const digits = e.target.value.replace(/\D/g, '').slice(0, 2)
              emit({ ...segments, day: digits })
              if (digits.length === 2) setTimeout(() => monthRef.current?.focus())
            }}
            onBlur={() => {
              if (segments.day.length === 1)
                emit({ ...segments, day: segments.day.padStart(2, '0') })
            }}
          />
          <span
            aria-hidden
            className="text-text-secondary"
          >
            /
          </span>
          <input
            aria-label="Mês"
            inputMode="numeric"
            autoComplete="off"
            placeholder="mm"
            maxLength={2}
            className={cn(segmentClass, 'w-6')}
            ref={monthRef}
            value={segments.month}
            onChange={e => {
              const digits = e.target.value.replace(/\D/g, '').slice(0, 2)
              emit({ ...segments, month: digits })
              if (digits.length === 2) setTimeout(() => yearRef.current?.focus())
            }}
            onKeyDown={e => {
              if (e.key === 'Backspace' && e.currentTarget.value === '')
                setTimeout(() => dayRef.current?.focus())
            }}
            onBlur={() => {
              if (segments.month.length === 1) {
                emit({ ...segments, month: segments.month.padStart(2, '0') })
              }
            }}
          />
          <span
            aria-hidden
            className="text-text-secondary"
          >
            /
          </span>
          <input
            aria-label="Ano"
            inputMode="numeric"
            autoComplete="off"
            placeholder="aaaa"
            maxLength={4}
            className={cn(segmentClass, 'w-10')}
            ref={yearRef}
            value={segments.year}
            onChange={e => {
              const digits = e.target.value.replace(/\D/g, '').slice(0, 4)
              emit({ ...segments, year: digits })
            }}
            onKeyDown={e => {
              if (e.key === 'Backspace' && e.currentTarget.value === '')
                setTimeout(() => monthRef.current?.focus())
            }}
          />
          <button
            type="button"
            aria-label={`Abrir calendário: ${label}`}
            className="ml-auto flex items-center text-text-secondary hover:text-text-primary"
            onClick={e => {
              setAnchorEl(e.currentTarget)
            }}
          >
            <CalendarMonthOutlined fontSize="small" />
          </button>
        </div>

        <PickerProvider>
          <Popover
            open={!!anchorEl}
            anchorEl={anchorEl}
            onClose={() => {
              setAnchorEl(null)
            }}
            anchorOrigin={{ vertical: 'bottom', horizontal: 'right' }}
            transformOrigin={{ vertical: 'top', horizontal: 'right' }}
          >
            <DateCalendar
              value={buildDate(segments)}
              minDate={minDate}
              maxDate={maxDate}
              onChange={date => {
                if (!date) return
                emit({
                  day: String(date.getDate()).padStart(2, '0'),
                  month: String(date.getMonth() + 1).padStart(2, '0'),
                  year: String(date.getFullYear()).padStart(4, '0'),
                })
                setAnchorEl(null)
              }}
            />
          </Popover>
        </PickerProvider>
      </div>

      {!hideHint && <div className="mt-1 min-h-[1.25rem] text-xs">{message}</div>}
    </div>
  )
}
