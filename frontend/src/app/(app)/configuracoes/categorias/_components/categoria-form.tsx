'use client'

import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
import { z } from 'zod'

import { FormAlert } from '@/components/ui/alert'
import { FormInput } from '@/components/ui/form-input'
import { FormTextarea } from '@/components/ui/form-textarea'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapCategoriaError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'

import { criarCategoria, editarCategoria } from '../_actions'
import type { TipoTransacao } from '../_types'

const schema = z.object({
  nome: z.string().min(1, 'Obrigatório.').max(60, 'O nome deve ter no máximo 60 caracteres.'),
  descricao: z.string().max(255, 'A descrição deve ter no máximo 255 caracteres.').nullable(),
})

function primeiroErro(error: z.ZodError, campo: string): string | undefined {
  return error.issues.find(issue => issue.path[0] === campo)?.message
}

type Props = {
  mode: 'criar' | 'editar'
  categoriaId?: string
  tipo: TipoTransacao
  initialData?: {
    nome: string
    descricao: string | null
  }
}

export function CategoriaForm({ mode, categoriaId, tipo, initialData }: Readonly<Props>) {
  const router = useRouter()

  const [nome, setNome] = useState(initialData?.nome ?? '')
  const [descricao, setDescricao] = useState(initialData?.descricao ?? '')
  const [touched, setTouched] = useState<Partial<Record<'nome' | 'descricao', boolean>>>({})
  const [serverErrors, setServerErrors] = useState<Record<string, string | undefined>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  const validation = schema.safeParse({ nome, descricao: descricao.trim() || null })
  const clientError = !validation.success ? validation.error : null

  function clientErrorFor(field: 'nome' | 'descricao'): string | undefined {
    return touched[field] && clientError ? primeiroErro(clientError, field) : undefined
  }

  const handleSubmit = async (e: React.SyntheticEvent<HTMLFormElement>) => {
    e.preventDefault()

    const payload = { nome: nome.trim(), descricao: descricao.trim() || null }

    const parsed = schema.safeParse(payload)
    if (!parsed.success) {
      setTouched({ nome: true, descricao: true })
      return
    }

    setServerErrors({})
    setGlobalError(null)
    setPending(true)

    const result =
      mode === 'criar'
        ? await criarCategoria({ ...payload, tipo })
        : await editarCategoria(categoriaId ?? '', payload)

    setPending(false)

    applyActionResult(result, {
      mapper: mapCategoriaError,
      onSuccess: () => {
        router.push(`/configuracoes/categorias?tipo=${tipo}`)
      },
      setServerErrors,
      setGlobalError,
    })
  }

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-6"
    >
      {globalError && <FormAlert>{globalError}</FormAlert>}

      <div>
        <span className="block text-sm font-medium text-text-secondary">Tipo</span>
        <p className="mt-2 text-sm text-text-primary">
          {tipo === 'ENTRADA' ? 'Receita' : 'Despesa'}
        </p>
      </div>

      <FormInput
        label="Nome"
        name="nome"
        isRequired
        value={nome}
        onChange={e => {
          setNome(e.target.value)
          setTouched(prev => ({ ...prev, nome: true }))
        }}
        errorMessage={serverErrors.nome ?? clientErrorFor('nome')}
        aria-invalid={!!(serverErrors.nome ?? clientErrorFor('nome'))}
        placeholder="Ex.: Patrocínio"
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
        placeholder="Descreva o uso desta categoria..."
      />

      <div className="flex gap-3 pt-2">
        <Link
          href="/configuracoes/categorias"
          className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-surface"
        >
          Cancelar
        </Link>
        <SubmitButton
          isPending={pending}
          pendingText="Salvando..."
          className="flex-1 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
        >
          {mode === 'criar' ? 'Criar Categoria' : 'Salvar Alterações'}
        </SubmitButton>
      </div>
    </form>
  )
}
