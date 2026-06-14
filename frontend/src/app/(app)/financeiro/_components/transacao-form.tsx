'use client'

import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useCallback, useEffect, useState } from 'react'
import { z } from 'zod'

import { FormAlert } from '@/components/ui/alert'
import { CurrencyInput } from '@/components/ui/currency-input'
import { FormDatePicker } from '@/components/ui/date-picker'
import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapFinanceiroError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'
import { inputBaseClass } from '@/lib/ui-classes'
import { cn } from '@/lib/utils'
import { formatarDataLocal } from '@/utils/formatters'

import { editarTransacao, listarCategorias, registrarTransacao } from '../_actions'
import type { CategoriaFinanceira, TipoTransacao, TransacaoItem } from '../_types'

const TIPOS: { value: TipoTransacao; label: string }[] = [
  { value: 'ENTRADA', label: 'Entrada' },
  { value: 'SAIDA', label: 'Saída' },
]

const schema = z.object({
  tipo: z.enum(['ENTRADA', 'SAIDA']),
  categoria: z.string().min(1, 'Obrigatório.'),
  valor: z
    .string()
    .min(1, 'Obrigatório.')
    .refine(v => !isNaN(parseFloat(v)) && parseFloat(v) > 0, 'O valor deve ser maior que zero.')
    .refine(v => parseFloat(v) <= 1_000_000, 'O valor máximo é R$ 1.000.000,00.'),
  descricao: z.string().min(1, 'Obrigatório.').max(255, 'Máximo 255 caracteres.'),
  data: z.string().regex(/^\d{4}-\d{2}-\d{2}$/, 'Data inválida.'),
  comprovante_url: z
    .url('URL inválida.')
    .refine(v => /^https:\/\//i.test(v), 'A URL deve começar com https://.')
    .or(z.literal(''))
    .optional(),
})

type Props = {
  transacao?: TransacaoItem
  canRegisterEntrada: boolean
  canRegisterSaida: boolean
}

export function TransacaoForm({
  transacao,
  canRegisterEntrada,
  canRegisterSaida,
}: Readonly<Props>) {
  const router = useRouter()

  const defaultTipo: TipoTransacao = transacao?.tipo ?? (canRegisterEntrada ? 'ENTRADA' : 'SAIDA')

  const [values, setValues] = useState({
    tipo: defaultTipo,
    categoria: transacao?.categoria_id ?? '',
    valor: transacao ? String(transacao.valor) : '',
    descricao: transacao?.descricao ?? '',
    data: transacao?.data ?? formatarDataLocal(new Date()),
    comprovante_url: transacao?.comprovante_url ?? '',
  })
  const [categorias, setCategorias] = useState<CategoriaFinanceira[]>([])
  const [categoriasError, setCategoriasError] = useState(false)
  const [touched, setTouched] = useState<Record<string, boolean>>({})
  const [serverErrors, setServerErrors] = useState<Record<string, string | undefined>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  const carregarCategorias = useCallback(() => {
    let ativo = true
    void listarCategorias(values.tipo).then(result => {
      if (!ativo) return
      if (!result.success) {
        setCategoriasError(true)
        return
      }
      setCategoriasError(false)
      setCategorias(result.data)
      setValues(prev => {
        if (prev.categoria && result.data.some(c => c.id === prev.categoria)) return prev
        return { ...prev, categoria: result.data[0]?.id ?? '' }
      })
    })
    return () => {
      ativo = false
    }
  }, [values.tipo])

  useEffect(() => carregarCategorias(), [carregarCategorias])

  const validation = schema.safeParse(values)
  const clientError = !validation.success ? validation.error : null

  function clientErrorFor(field: string) {
    if (!touched[field] || !clientError) return undefined
    return clientError.issues.find(i => i.path[0] === field)?.message
  }

  function handleField(field: string) {
    return (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) => {
      setValues(prev => ({ ...prev, [field]: e.target.value }))
      setTouched(prev => ({ ...prev, [field]: true }))
    }
  }

  const handleSubmit = async (e: React.SyntheticEvent<HTMLFormElement>) => {
    e.preventDefault()

    const parsed = schema.safeParse(values)
    if (!parsed.success) {
      const allFields = Object.fromEntries(Object.keys(values).map(k => [k, true]))
      setTouched(allFields)
      return
    }

    setServerErrors({})
    setGlobalError(null)
    setPending(true)

    const result = transacao
      ? await editarTransacao(transacao.id, {
          categoria_id: parsed.data.categoria,
          valor: parsed.data.valor,
          descricao: parsed.data.descricao,
          data: parsed.data.data,
          comprovante_url: parsed.data.comprovante_url ?? '',
        })
      : await registrarTransacao({
          tipo: parsed.data.tipo,
          categoria_id: parsed.data.categoria,
          valor: parsed.data.valor,
          descricao: parsed.data.descricao,
          data: parsed.data.data,
          comprovante_url: parsed.data.comprovante_url,
        })

    setPending(false)

    applyActionResult(result, {
      mapper: mapFinanceiroError,
      onSuccess: () => {
        router.push('/financeiro/transacoes')
      },
      setServerErrors,
      setGlobalError,
    })
  }

  const tiposPermitidos = TIPOS.filter(
    t => (t.value === 'ENTRADA' && canRegisterEntrada) || (t.value === 'SAIDA' && canRegisterSaida)
  )

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-5"
    >
      {globalError && <FormAlert>{globalError}</FormAlert>}

      <div className="w-full">
        <label
          htmlFor="tipo"
          className="block text-sm font-medium text-text-secondary"
        >
          Tipo <span className="text-error">*</span>
        </label>
        <select
          id="tipo"
          name="tipo"
          value={values.tipo}
          onChange={handleField('tipo')}
          disabled={!!transacao}
          className={cn(
            inputBaseClass,
            'mt-2 block w-full py-2.5 pl-3 pr-3 text-text-primary sm:text-sm'
          )}
        >
          {tiposPermitidos.map(t => (
            <option
              key={t.value}
              value={t.value}
            >
              {t.label}
            </option>
          ))}
        </select>
        {clientErrorFor('tipo') && (
          <p className="mt-1 text-xs text-error">{clientErrorFor('tipo')}</p>
        )}
      </div>

      <div className="w-full">
        <label
          htmlFor="categoria"
          className="block text-sm font-medium text-text-secondary"
        >
          Categoria <span className="text-error">*</span>
        </label>
        <select
          id="categoria"
          name="categoria"
          value={values.categoria}
          onChange={handleField('categoria')}
          className={cn(
            inputBaseClass,
            'mt-2 block w-full py-2.5 pl-3 pr-3 text-text-primary sm:text-sm'
          )}
        >
          {categorias.map(c => (
            <option
              key={c.id}
              value={c.id}
            >
              {c.nome}
            </option>
          ))}
        </select>
        {categoriasError && (
          <p className="mt-1 text-xs text-error">
            Não foi possível carregar as categorias.{' '}
            <button
              type="button"
              onClick={carregarCategorias}
              className="underline"
            >
              Tentar novamente
            </button>
          </p>
        )}
      </div>

      <CurrencyInput
        label="Valor"
        name="valor"
        isRequired
        value={values.valor}
        onChange={value => {
          setValues(prev => ({ ...prev, valor: value }))
          setTouched(prev => ({ ...prev, valor: true }))
        }}
        errorMessage={serverErrors.valor ?? clientErrorFor('valor')}
        aria-invalid={!!(serverErrors.valor ?? clientErrorFor('valor'))}
      />

      <FormInput
        label="Descrição"
        name="descricao"
        isRequired
        placeholder="Ex.: Mensalidade de junho"
        value={values.descricao}
        onChange={handleField('descricao')}
        errorMessage={serverErrors.descricao ?? clientErrorFor('descricao')}
        aria-invalid={!!(serverErrors.descricao ?? clientErrorFor('descricao'))}
      />

      <FormDatePicker
        label="Data de competência"
        name="data"
        isRequired
        value={values.data}
        onChange={value => {
          setValues(prev => ({ ...prev, data: value }))
          setTouched(prev => ({ ...prev, data: true }))
        }}
        errorMessage={serverErrors.data ?? clientErrorFor('data')}
      />

      <FormInput
        label="URL do comprovante"
        name="comprovante_url"
        type="url"
        placeholder="https://..."
        value={values.comprovante_url}
        onChange={handleField('comprovante_url')}
        errorMessage={serverErrors.comprovante_url ?? clientErrorFor('comprovante_url')}
        aria-invalid={!!(serverErrors.comprovante_url ?? clientErrorFor('comprovante_url'))}
      />

      <div className="flex gap-3 pt-2">
        <Link
          href="/financeiro/transacoes"
          className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-surface"
        >
          Cancelar
        </Link>
        <SubmitButton
          isPending={pending}
          pendingText="Salvando..."
          className="flex-1 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
        >
          {transacao ? 'Salvar alterações' : 'Registrar transação'}
        </SubmitButton>
      </div>
    </form>
  )
}
