'use client'

import FilterListOutlined from '@mui/icons-material/FilterListOutlined'
import { useRouter } from 'next/navigation'
import { useState } from 'react'

import type { CategoriaTransacao } from '../_types'
import { CATEGORIA_LABELS } from '../_utils'

const CATEGORIAS: CategoriaTransacao[] = [
  'MENSALIDADE',
  'DOACAO',
  'EVENTO',
  'MATERIAL',
  'TAXA',
  'OUTROS',
]

type Props = {
  tipo?: string
  categoria?: string
  dataInicio?: string
  dataFim?: string
}

const inputClassName =
  'mt-1 block w-full rounded-md border-0 bg-background/70 py-2 pl-3 pr-3 text-sm text-text-primary focus:ring-2 focus:ring-inset focus:ring-primary'

export function FiltrosTransacoes({
  tipo = '',
  categoria = '',
  dataInicio = '',
  dataFim = '',
}: Readonly<Props>) {
  const router = useRouter()
  const [open, setOpen] = useState(false)
  const [values, setValues] = useState({ tipo, categoria, dataInicio, dataFim })

  const filtrosAtivos = [tipo, categoria, dataInicio, dataFim].filter(Boolean).length

  const aplicar = (e: React.SyntheticEvent<HTMLFormElement>) => {
    e.preventDefault()
    const params = new URLSearchParams()
    if (values.tipo) params.set('tipo', values.tipo)
    if (values.categoria) params.set('categoria', values.categoria)
    if (values.dataInicio) params.set('dataInicio', values.dataInicio)
    if (values.dataFim) params.set('dataFim', values.dataFim)
    const query = params.toString()
    router.push(query ? `/financeiro/transacoes?${query}` : '/financeiro/transacoes')
    setOpen(false)
  }

  const limpar = () => {
    setValues({ tipo: '', categoria: '', dataInicio: '', dataFim: '' })
    router.push('/financeiro/transacoes')
    setOpen(false)
  }

  return (
    <div className="relative">
      <button
        type="button"
        onClick={() => {
          setOpen(o => !o)
        }}
        aria-expanded={open}
        className="flex items-center gap-2 rounded-lg border border-white/10 bg-surface px-4 py-2 text-sm text-text-primary transition-colors hover:bg-background"
      >
        <FilterListOutlined fontSize="small" />
        Filtros
        {filtrosAtivos > 0 && (
          <span className="flex h-5 w-5 items-center justify-center rounded-full bg-action-primary text-xs font-medium text-white">
            {filtrosAtivos}
          </span>
        )}
      </button>

      {open && (
        <form
          onSubmit={aplicar}
          className="absolute right-0 z-10 mt-2 w-72 space-y-4 rounded-lg border border-white/10 bg-surface p-4 shadow-lg"
        >
          <div>
            <label
              htmlFor="filtro-tipo"
              className="block text-sm font-medium text-text-secondary"
            >
              Tipo
            </label>
            <select
              id="filtro-tipo"
              value={values.tipo}
              onChange={e => {
                setValues(v => ({ ...v, tipo: e.target.value }))
              }}
              className={inputClassName}
            >
              <option value="">Todos</option>
              <option value="ENTRADA">Entrada</option>
              <option value="SAIDA">Saída</option>
            </select>
          </div>

          <div>
            <label
              htmlFor="filtro-categoria"
              className="block text-sm font-medium text-text-secondary"
            >
              Categoria
            </label>
            <select
              id="filtro-categoria"
              value={values.categoria}
              onChange={e => {
                setValues(v => ({ ...v, categoria: e.target.value }))
              }}
              className={inputClassName}
            >
              <option value="">Todas</option>
              {CATEGORIAS.map(c => (
                <option
                  key={c}
                  value={c}
                >
                  {CATEGORIA_LABELS[c]}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="filtro-data-inicio"
              className="block text-sm font-medium text-text-secondary"
            >
              De
            </label>
            <input
              id="filtro-data-inicio"
              type="date"
              value={values.dataInicio}
              onChange={e => {
                setValues(v => ({ ...v, dataInicio: e.target.value }))
              }}
              className={`${inputClassName} [color-scheme:dark]`}
            />
          </div>

          <div>
            <label
              htmlFor="filtro-data-fim"
              className="block text-sm font-medium text-text-secondary"
            >
              Até
            </label>
            <input
              id="filtro-data-fim"
              type="date"
              value={values.dataFim}
              onChange={e => {
                setValues(v => ({ ...v, dataFim: e.target.value }))
              }}
              className={`${inputClassName} [color-scheme:dark]`}
            />
          </div>

          <div className="flex gap-2 pt-1">
            <button
              type="button"
              onClick={limpar}
              className="flex-1 rounded-lg border border-white/10 px-3 py-2 text-sm text-text-secondary transition-colors hover:bg-background"
            >
              Limpar
            </button>
            <button
              type="submit"
              className="flex-1 rounded-lg bg-action-primary px-3 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90"
            >
              Aplicar
            </button>
          </div>
        </form>
      )}
    </div>
  )
}
