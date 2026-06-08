'use client'

import { LocalizationProvider } from '@mui/x-date-pickers'
import { AdapterDateFns } from '@mui/x-date-pickers/AdapterDateFns'
import { DatePicker } from '@mui/x-date-pickers/DatePicker'
import { format, parseISO } from 'date-fns'
import { ptBR } from 'date-fns/locale'
import { useRouter } from 'next/navigation'
import { useCallback, useState } from 'react'

const TIPOS_TRANSACAO = [
  { value: '', label: 'Todos os tipos' },
  { value: 'ENTRADA', label: 'Entradas' },
  { value: 'SAIDA', label: 'Saídas' },
]

const CATEGORIAS_TRANSACAO = [
  { value: '', label: 'Todas as categorias' },
  { value: 'MENSALIDADE', label: 'Mensalidade' },
  { value: 'DOACAO', label: 'Doação' },
  { value: 'EVENTO', label: 'Evento' },
  { value: 'MATERIAL', label: 'Material' },
  { value: 'TAXA', label: 'Taxa' },
  { value: 'OUTROS', label: 'Outros' },
]

type FiltrosBarProps = {
  dataInicio?: string
  dataFim?: string
  tipo?: string
  categoria?: string
}

export function FiltrosBar({ dataInicio, dataFim, tipo, categoria }: Readonly<FiltrosBarProps>) {
  const router = useRouter()

  const [inicio, setInicio] = useState<Date | null>(dataInicio ? parseISO(dataInicio) : null)
  const [fim, setFim] = useState<Date | null>(dataFim ? parseISO(dataFim) : null)
  const [tipoSelecionado, setTipoSelecionado] = useState(tipo ?? '')
  const [categoriaSelecionada, setCategoriaSelecionada] = useState(categoria ?? '')

  const aplicarFiltros = useCallback(
    (novoInicio: Date | null, novoFim: Date | null, novoTipo: string, novaCategoria: string) => {
      const params = new URLSearchParams()
      if (novoInicio) params.set('dataInicio', format(novoInicio, 'yyyy-MM-dd'))
      if (novoFim) params.set('dataFim', format(novoFim, 'yyyy-MM-dd'))
      if (novoTipo) params.set('tipo', novoTipo)
      if (novaCategoria) params.set('categoria', novaCategoria)
      const qs = params.toString()
      router.push(`/transparencia${qs ? `?${qs}` : ''}`)
    },
    [router]
  )

  return (
    <div className="flex flex-wrap items-center gap-3 print:hidden">
      <LocalizationProvider
        dateAdapter={AdapterDateFns}
        adapterLocale={ptBR}
      >
        <DatePicker
          label="Data início"
          value={inicio}
          format="dd/MM/yyyy"
          onChange={date => {
            setInicio(date)
            aplicarFiltros(date, fim, tipoSelecionado, categoriaSelecionada)
          }}
          slotProps={{ textField: { size: 'small', sx: { minWidth: 150 } } }}
        />
        <DatePicker
          label="Data fim"
          value={fim}
          format="dd/MM/yyyy"
          onChange={date => {
            setFim(date)
            aplicarFiltros(inicio, date, tipoSelecionado, categoriaSelecionada)
          }}
          slotProps={{ textField: { size: 'small', sx: { minWidth: 150 } } }}
        />
      </LocalizationProvider>

      <select
        value={tipoSelecionado}
        onChange={e => {
          setTipoSelecionado(e.target.value)
          aplicarFiltros(inicio, fim, e.target.value, categoriaSelecionada)
        }}
        className="rounded-md border border-white/20 bg-surface px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-brand-primary"
      >
        {TIPOS_TRANSACAO.map(({ value, label }) => (
          <option
            key={value}
            value={value}
          >
            {label}
          </option>
        ))}
      </select>

      <select
        value={categoriaSelecionada}
        onChange={e => {
          setCategoriaSelecionada(e.target.value)
          aplicarFiltros(inicio, fim, tipoSelecionado, e.target.value)
        }}
        className="rounded-md border border-white/20 bg-surface px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-brand-primary"
      >
        {CATEGORIAS_TRANSACAO.map(({ value, label }) => (
          <option
            key={value}
            value={value}
          >
            {label}
          </option>
        ))}
      </select>
    </div>
  )
}
