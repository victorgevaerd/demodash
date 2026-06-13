'use client'

import ArrowBackOutlined from '@mui/icons-material/ArrowBackOutlined'
import Autocomplete from '@mui/material/Autocomplete'
import Chip from '@mui/material/Chip'
import { createTheme, ThemeProvider } from '@mui/material/styles'
import TextField from '@mui/material/TextField'
import { DatePicker, DateTimePicker, LocalizationProvider } from '@mui/x-date-pickers'
import { AdapterDateFns } from '@mui/x-date-pickers/AdapterDateFns'
import { ptBR } from 'date-fns/locale'
import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
import type { z } from 'zod'

import { FormAlert } from '@/components/ui/alert'
import { FormInput } from '@/components/ui/form-input'
import { FormTextarea } from '@/components/ui/form-textarea'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapEventoError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'

import { criarEvento, editarEvento } from '../_actions'
import type { MembroResumo } from '../_types'
import { TIPO_EVENTO_OPCOES } from '../_types'
import { eventoSchema } from './evento-form.schema'

function primeiroErro(error: z.ZodError, campo: string): string | undefined {
  return error.issues.find(issue => issue.path[0] === campo)?.message
}

/** Converte Date para "YYYY-MM-DDTHH:mm" usado pelo schema Zod */
function dateParaLocal(date: Date): string {
  const yyyy = String(date.getFullYear())
  const mm = String(date.getMonth() + 1).padStart(2, '0')
  const dd = String(date.getDate()).padStart(2, '0')
  const hh = String(date.getHours()).padStart(2, '0')
  const mi = String(date.getMinutes()).padStart(2, '0')
  return `${yyyy}-${mm}-${dd}T${hh}:${mi}`
}

/** Normaliza Date para início do dia (00:00) — usado em eventos de dia inteiro */
function inicioDodia(date: Date): Date {
  return new Date(date.getFullYear(), date.getMonth(), date.getDate(), 0, 0, 0, 0)
}

type InitialData = {
  titulo: string
  descricao: string | null
  tipo: string
  dataInicio: string
  dataFim: string | null
  diaInteiro: boolean
  local: string | null
  participantesIds: string[]
}

type Props =
  | {
      mode: 'criar'
      eventoId?: never
      initialData?: InitialData
      membros: MembroResumo[]
      creatorMembroId: string | null
    }
  | {
      mode: 'editar'
      eventoId: string
      initialData: InitialData
      membros: MembroResumo[]
      creatorMembroId: string | null
    }

/**
 * Tema escuro local do MUI — aplicado nos campos de data/hora e no seletor de participantes.
 * Deixa os popups coerentes com o app escuro e a paleta da marca.
 */
const calendarioTheme = createTheme({
  palette: {
    mode: 'dark',
    primary: { main: '#3FA697' },
    background: { paper: '#2E3D4D', default: '#263240' },
    text: { primary: '#F2F2F2', secondary: '#B0B8C0' },
  },
})

/** Estilos dos pickers para igualar ao FormInput. */
const pickerTextFieldSx = {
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
  '& .MuiInputBase-input': {
    padding: '0.625rem 0.75rem',
    color: '#F2F2F2',
  },
  '& .MuiIconButton-root': {
    color: '#B0B8C0',
  },
}

/** Variante com anel vermelho de erro. */
const pickerTextFieldSxError = {
  ...pickerTextFieldSx,
  '& .MuiOutlinedInput-root': {
    ...(pickerTextFieldSx['& .MuiOutlinedInput-root'] as object),
    boxShadow: 'inset 0 0 0 2px #BF3F3F',
  },
  '& .MuiOutlinedInput-root.Mui-focused': {
    boxShadow: 'inset 0 0 0 2px #BF3F3F',
  },
}

/** Estilos do Autocomplete de participantes — seguem o mesmo padrão dos pickers. */
const autocompleteTextFieldSx = {
  ...pickerTextFieldSx,
  '& .MuiInputBase-input': {
    padding: '0.375rem 0.5rem',
    color: '#F2F2F2',
  },
}

export function EventoForm({
  mode,
  eventoId,
  initialData,
  membros,
  creatorMembroId,
}: Readonly<Props>) {
  const router = useRouter()

  const [titulo, setTitulo] = useState(initialData?.titulo ?? '')
  const [descricao, setDescricao] = useState(initialData?.descricao ?? '')
  const [tipo, setTipo] = useState(initialData?.tipo ?? 'SESSAO')
  const [dataInicio, setDataInicio] = useState<Date | null>(
    initialData?.dataInicio ? new Date(initialData.dataInicio) : null
  )
  const [dataFim, setDataFim] = useState<Date | null>(
    initialData?.dataFim ? new Date(initialData.dataFim) : null
  )
  const [diaInteiro, setDiaInteiro] = useState(initialData?.diaInteiro ?? false)
  const [local, setLocal] = useState(initialData?.local ?? '')

  // Participantes: inicia com o criador pré-selecionado + quaisquer participantes do initialData.
  const [participantes, setParticipantes] = useState<MembroResumo[]>(() => {
    const fromInitial = initialData?.participantesIds ?? []
    const fromCreator = creatorMembroId ? [creatorMembroId] : []
    const ids = new Set([...fromInitial, ...fromCreator])
    return membros.filter(m => ids.has(m.id))
  })

  const [touched, setTouched] = useState<
    Partial<Record<'titulo' | 'descricao' | 'dataInicio' | 'dataFim' | 'local', boolean>>
  >({})
  const [serverErrors, setServerErrors] = useState<Record<string, string | undefined>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  const dataInicioStr = dataInicio ? dateParaLocal(dataInicio) : ''
  const dataFimStr = dataFim ? dateParaLocal(dataFim) : ''

  const parsed = eventoSchema.safeParse({
    titulo: titulo.trim(),
    descricao: descricao.trim() || null,
    tipo,
    dataInicio: dataInicioStr,
    dataFim: diaInteiro ? null : dataFimStr || null,
    diaInteiro,
    local: local.trim() || null,
    participantesIds: participantes.map(p => p.id),
  })
  const clientError = !parsed.success ? parsed.error : null

  function clientErrorFor(
    field: 'titulo' | 'descricao' | 'dataInicio' | 'dataFim' | 'local'
  ): string | undefined {
    return touched[field] && clientError ? primeiroErro(clientError, field) : undefined
  }

  const handleSubmit = async (e: React.SyntheticEvent<HTMLFormElement>) => {
    e.preventDefault()

    const inicioFinal = diaInteiro && dataInicio ? inicioDodia(dataInicio) : dataInicio
    const fimFinal = diaInteiro ? null : dataFim

    const values = {
      titulo: titulo.trim(),
      descricao: descricao.trim() || null,
      tipo,
      dataInicio: inicioFinal ? dateParaLocal(inicioFinal) : '',
      dataFim: fimFinal ? dateParaLocal(fimFinal) : null,
      diaInteiro,
      local: local.trim() || null,
      participantesIds: participantes.map(p => p.id),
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
      dataInicio: inicioFinal ? inicioFinal.toISOString() : '',
      dataFim: fimFinal ? fimFinal.toISOString() : null,
      gestaoId: null,
    }

    const result =
      mode === 'criar' ? await criarEvento(payload) : await editarEvento(eventoId, payload)

    setPending(false)

    applyActionResult(result, {
      mapper: mapEventoError,
      onSuccess: () => {
        router.push('/calendario')
      },
      setServerErrors,
      setGlobalError,
    })
  }

  const erroInicio = serverErrors.dataInicio ?? clientErrorFor('dataInicio')
  const erroFim = serverErrors.dataFim ?? clientErrorFor('dataFim')

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-6"
    >
      {globalError && <FormAlert>{globalError}</FormAlert>}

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
          className="rounded-lg border border-white/10 bg-background px-3 py-2 text-sm text-text-primary focus:outline-none focus:ring-2 focus:ring-primary"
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

      {/* Campos de data/hora + seletor de participantes — tema escuro MUI isolado a este bloco */}
      <ThemeProvider theme={calendarioTheme}>
        <LocalizationProvider
          dateAdapter={AdapterDateFns}
          adapterLocale={ptBR}
        >
          <div className="grid gap-4 sm:grid-cols-2">
            <div className="flex flex-col gap-1.5">
              <label className="block text-sm font-medium text-text-secondary">
                {diaInteiro ? 'Data' : 'Data e hora de início'}{' '}
                <span className="text-error">*</span>
              </label>
              {diaInteiro ? (
                <DatePicker
                  value={dataInicio}
                  onChange={val => {
                    setDataInicio(val)
                    setTouched(prev => ({ ...prev, dataInicio: true }))
                  }}
                  format="dd/MM/yyyy"
                  slotProps={{
                    textField: { sx: erroInicio ? pickerTextFieldSxError : pickerTextFieldSx },
                  }}
                />
              ) : (
                <DateTimePicker
                  value={dataInicio}
                  onChange={val => {
                    setDataInicio(val)
                    setTouched(prev => ({ ...prev, dataInicio: true }))
                  }}
                  ampm={false}
                  format="dd/MM/yyyy HH:mm"
                  slotProps={{
                    textField: { sx: erroInicio ? pickerTextFieldSxError : pickerTextFieldSx },
                  }}
                />
              )}
              {erroInicio && <p className="text-xs text-error">{erroInicio}</p>}
            </div>

            {!diaInteiro && (
              <div className="flex flex-col gap-1.5">
                <label className="block text-sm font-medium text-text-secondary">
                  Data e hora de término (opcional)
                </label>
                <DateTimePicker
                  value={dataFim}
                  onChange={val => {
                    setDataFim(val)
                    setTouched(prev => ({ ...prev, dataFim: true }))
                  }}
                  ampm={false}
                  format="dd/MM/yyyy HH:mm"
                  slotProps={{
                    textField: { sx: erroFim ? pickerTextFieldSxError : pickerTextFieldSx },
                  }}
                />
                {erroFim && <p className="text-xs text-error">{erroFim}</p>}
              </div>
            )}
          </div>

          {/* Seletor de participantes */}
          <div className="flex flex-col gap-1.5">
            <label className="block text-sm font-medium text-text-secondary">
              Participantes{' '}
              {creatorMembroId && (
                <span className="text-xs font-normal text-text-primary/50">
                  (você é adicionado automaticamente)
                </span>
              )}
            </label>
            <Autocomplete
              multiple
              disableCloseOnSelect
              options={membros}
              value={participantes}
              getOptionLabel={option => option.nome}
              isOptionEqualToValue={(option, value) => option.id === value.id}
              onChange={(_event, newValue) => {
                // Garante que o criador nunca seja removido da seleção.
                const comCriador =
                  creatorMembroId && !newValue.some(m => m.id === creatorMembroId)
                    ? [...newValue, ...membros.filter(m => m.id === creatorMembroId)]
                    : newValue
                setParticipantes(comCriador)
              }}
              renderValue={(tagValue, getTagProps) =>
                tagValue.map((option, index) => {
                  const { key, ...tagProps } = getTagProps({ index })
                  const isCriador = option.id === creatorMembroId
                  return (
                    <Chip
                      key={key}
                      label={option.nome}
                      {...tagProps}
                      // Criador não pode ser removido — remove o onDelete para esconder o ×
                      onDelete={isCriador ? undefined : tagProps.onDelete}
                      size="small"
                      sx={{
                        backgroundColor: isCriador ? 'rgba(63,166,151,0.25)' : undefined,
                        color: '#F2F2F2',
                        '& .MuiChip-deleteIcon': { color: '#B0B8C0' },
                      }}
                    />
                  )
                })
              }
              renderInput={params => (
                <TextField
                  {...params}
                  placeholder={participantes.length === 0 ? 'Selecione os participantes...' : ''}
                  sx={autocompleteTextFieldSx}
                />
              )}
              noOptionsText="Nenhum membro encontrado"
              sx={{
                '& .MuiAutocomplete-tag': { margin: '2px' },
              }}
            />
            {serverErrors.participantesIds && (
              <p className="text-xs text-error">{serverErrors.participantesIds}</p>
            )}
          </div>
        </LocalizationProvider>
      </ThemeProvider>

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
