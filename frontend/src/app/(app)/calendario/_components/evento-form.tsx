'use client'

import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
import type { z } from 'zod'

import { FormInput } from '@/components/ui/form-input'
import { FormTextarea } from '@/components/ui/form-textarea'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapEventoError } from '@/lib/api/error-mapper'

import { criarEvento, editarEvento } from '../_actions'
import { TIPO_EVENTO_OPCOES } from '../_types'
import { eventoSchema } from './evento-form.schema'

function primeiroErro(error: z.ZodError, campo: string): string | undefined {
  return error.issues.find(issue => issue.path[0] === campo)?.message
}

type InitialData = {
  titulo: string
  descricao: string | null
  tipo: string
  dataInicio: string
  dataFim: string | null
  diaInteiro: boolean
  local: string | null
}

type Props =
  | { mode: 'criar'; eventoId?: never; initialData?: InitialData }
  | { mode: 'editar'; eventoId: string; initialData: InitialData }

/** Converte "YYYY-MM-DDTHH:mm" (datetime-local) para ISO 8601 UTC (Instant) */
function localParaInstant(local: string): string {
  return new Date(local).toISOString()
}

/** Converte ISO 8601 UTC (Instant) para "YYYY-MM-DDTHH:mm" (input datetime-local) */
function instantParaLocal(iso: string): string {
  const d = new Date(iso)
  const yyyy = String(d.getFullYear())
  const mm = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  const hh = String(d.getHours()).padStart(2, '0')
  const mi = String(d.getMinutes()).padStart(2, '0')
  return `${yyyy}-${mm}-${dd}T${hh}:${mi}`
}

export function EventoForm({ mode, eventoId, initialData }: Readonly<Props>) {
  const router = useRouter()

  const [titulo, setTitulo] = useState(initialData?.titulo ?? '')
  const [descricao, setDescricao] = useState(initialData?.descricao ?? '')
  const [tipo, setTipo] = useState(initialData?.tipo ?? 'SESSAO')
  const [dataInicio, setDataInicio] = useState(
    initialData?.dataInicio ? instantParaLocal(initialData.dataInicio) : ''
  )
  const [dataFim, setDataFim] = useState(
    initialData?.dataFim ? instantParaLocal(initialData.dataFim) : ''
  )
  const [diaInteiro, setDiaInteiro] = useState(initialData?.diaInteiro ?? false)
  const [local, setLocal] = useState(initialData?.local ?? '')

  const [touched, setTouched] = useState<
    Partial<Record<'titulo' | 'descricao' | 'dataInicio' | 'dataFim' | 'local', boolean>>
  >({})
  const [serverErrors, setServerErrors] = useState<Record<string, string | undefined>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  const parsed = eventoSchema.safeParse({
    titulo: titulo.trim(),
    descricao: descricao.trim() || null,
    tipo,
    dataInicio,
    dataFim: diaInteiro ? null : dataFim || null,
    diaInteiro,
    local: local.trim() || null,
  })
  const clientError = !parsed.success ? parsed.error : null

  function clientErrorFor(
    field: 'titulo' | 'descricao' | 'dataInicio' | 'dataFim' | 'local'
  ): string | undefined {
    return touched[field] && clientError ? primeiroErro(clientError, field) : undefined
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    const values = {
      titulo: titulo.trim(),
      descricao: descricao.trim() || null,
      tipo,
      dataInicio,
      dataFim: diaInteiro ? null : dataFim || null,
      diaInteiro,
      local: local.trim() || null,
    }

    const validation = eventoSchema.safeParse(values)
    if (!validation.success) {
      setTouched({ titulo: true, descricao: true, dataInicio: true, dataFim: true, local: true })
      return
    }

    setServerErrors({})
    setGlobalError(null)
    setPending(true)

    const payload = {
      ...values,
      tipo: values.tipo as (typeof TIPO_EVENTO_OPCOES)[number]['value'],
      dataInicio: localParaInstant(values.dataInicio),
      dataFim: values.dataFim ? localParaInstant(values.dataFim) : null,
      gestaoId: null,
    }

    const result =
      mode === 'criar' ? await criarEvento(payload) : await editarEvento(eventoId, payload)

    setPending(false)

    if (result.success) {
      router.push('/calendario')
    } else {
      const { fieldErrors, globalError: gErr } = mapEventoError(result.error)
      setServerErrors(fieldErrors)
      setGlobalError(gErr)
    }
  }

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-6"
    >
      {globalError && (
        <div
          role="alert"
          className="rounded-lg bg-error/10 p-3 text-sm text-error"
        >
          {globalError}
        </div>
      )}

      <FormInput
        label="Título"
        name="titulo"
        isRequired
        value={titulo}
        onChange={e => {
          setTitulo(e.target.value)
          setTouched(prev => ({ ...prev, titulo: true }))
        }}
        errorMessage={serverErrors.titulo ?? clientErrorFor('titulo')}
        aria-invalid={!!(serverErrors.titulo ?? clientErrorFor('titulo'))}
        placeholder="Ex.: Sessão Ordinária de Junho"
      />

      <FormTextarea
        label="Descrição (opcional)"
        name="descricao"
        rows={3}
        value={descricao}
        onChange={e => {
          setDescricao(e.target.value)
          setTouched(prev => ({ ...prev, descricao: true }))
        }}
        errorMessage={serverErrors.descricao ?? clientErrorFor('descricao')}
        placeholder="Descreva o evento..."
      />

      <div className="flex flex-col gap-1.5">
        <label
          htmlFor="tipo"
          className="text-sm font-medium text-text-primary"
        >
          Tipo <span className="text-error">*</span>
        </label>
        <select
          id="tipo"
          name="tipo"
          value={tipo}
          onChange={e => {
            setTipo(e.target.value)
          }}
          className="rounded-lg border border-white/10 bg-background px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-brand-primary"
        >
          {TIPO_EVENTO_OPCOES.map(op => (
            <option
              key={op.value}
              value={op.value}
            >
              {op.label}
            </option>
          ))}
        </select>
        {serverErrors.tipo && <p className="text-xs text-error">{serverErrors.tipo}</p>}
      </div>

      <label className="flex cursor-pointer items-center gap-3 text-sm text-text-secondary">
        <input
          type="checkbox"
          checked={diaInteiro}
          onChange={e => {
            setDiaInteiro(e.target.checked)
          }}
          className="h-4 w-4 rounded border-white/20 bg-surface accent-action-primary"
        />
        Evento de dia inteiro
      </label>

      <div className="grid gap-4 sm:grid-cols-2">
        <div className="flex flex-col gap-1.5">
          <label
            htmlFor="dataInicio"
            className="text-sm font-medium text-text-primary"
          >
            Data e hora de início <span className="text-error">*</span>
          </label>
          <input
            id="dataInicio"
            type="datetime-local"
            name="dataInicio"
            required
            aria-required="true"
            value={dataInicio}
            onChange={e => {
              setDataInicio(e.target.value)
              setTouched(prev => ({ ...prev, dataInicio: true }))
            }}
            className="rounded-lg border border-white/10 bg-background px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-brand-primary"
          />
          {(serverErrors.dataInicio ?? clientErrorFor('dataInicio')) && (
            <p className="text-xs text-error">
              {serverErrors.dataInicio ?? clientErrorFor('dataInicio')}
            </p>
          )}
        </div>

        {!diaInteiro && (
          <div className="flex flex-col gap-1.5">
            <label
              htmlFor="dataFim"
              className="text-sm font-medium text-text-primary"
            >
              Data e hora de término (opcional)
            </label>
            <input
              id="dataFim"
              type="datetime-local"
              name="dataFim"
              value={dataFim}
              onChange={e => {
                setDataFim(e.target.value)
                setTouched(prev => ({ ...prev, dataFim: true }))
              }}
              className="rounded-lg border border-white/10 bg-background px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-brand-primary"
            />
            {(serverErrors.dataFim ?? clientErrorFor('dataFim')) && (
              <p className="text-xs text-error">
                {serverErrors.dataFim ?? clientErrorFor('dataFim')}
              </p>
            )}
          </div>
        )}
      </div>

      <FormInput
        label="Local (opcional)"
        name="local"
        value={local}
        onChange={e => {
          setLocal(e.target.value)
          setTouched(prev => ({ ...prev, local: true }))
        }}
        errorMessage={serverErrors.local ?? clientErrorFor('local')}
        placeholder="Ex.: Salão do Capítulo"
      />

      <div className="flex gap-3 pt-2">
        <Link
          href="/calendario"
          className="inline-flex items-center gap-1 rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-surface"
        >
          <ArrowBackOutlined fontSize="small" />
          Cancelar
        </Link>
        <SubmitButton
          isPending={pending}
          pendingText="Salvando..."
          className="flex-1 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
        >
          {mode === 'criar' ? 'Criar Evento' : 'Salvar Alterações'}
        </SubmitButton>
      </div>
    </form>
  )
}
