'use client'

import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
import { z } from 'zod'

import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapUsuarioError } from '@/lib/api/error-mapper'

import { editarUsuario } from '../_actions'

const schema = z
  .object({
    nome: z.string().min(2, 'Mínimo 2 caracteres.').max(120, 'Máximo 120 caracteres.'),
    idDeMolay: z.string().min(1, 'Obrigatório.').max(20, 'Máximo 20 caracteres.'),
    dataNascimento: z
      .string()
      .min(1, 'Obrigatório.')
      .refine(v => new Date(v) < new Date(), 'A data de nascimento deve ser no passado.'),
    dataIniciacao: z
      .string()
      .min(1, 'Obrigatório.')
      .refine(v => new Date(v) <= new Date(), 'A data de iniciação não pode ser futura.'),
    dataElevacao: z.string().nullable(),
  })
  .refine(
    data => {
      if (!data.dataElevacao) return true
      return new Date(data.dataElevacao) >= new Date(data.dataIniciacao)
    },
    { message: 'A data de elevação não pode ser anterior à iniciação.', path: ['dataElevacao'] }
  )

function primeiroErro(error: z.ZodError, campo: string): string | undefined {
  return error.issues.find(issue => issue.path[0] === campo)?.message
}

type Props = {
  currentUsername: string
  currentEmail?: string | null
  currentNome?: string | null
  currentIdDeMolay?: string | null
  currentDataNascimento?: string | null
  currentDataIniciacao?: string | null
  currentDataElevacao?: string | null
}

export function EditarUsuarioForm({
  currentUsername,
  currentEmail,
  currentNome,
  currentIdDeMolay,
  currentDataNascimento,
  currentDataIniciacao,
  currentDataElevacao,
}: Readonly<Props>) {
  const router = useRouter()

  const [values, setValues] = useState({
    nome: currentNome ?? '',
    idDeMolay: currentIdDeMolay ?? '',
    dataNascimento: currentDataNascimento ?? '',
    dataIniciacao: currentDataIniciacao ?? '',
    dataElevacao: currentDataElevacao ?? '',
  })
  const [touched, setTouched] = useState<Partial<Record<string, boolean>>>({})
  const [serverErrors, setServerErrors] = useState<Record<string, string | undefined>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  const validation = schema.safeParse({
    ...values,
    dataElevacao: values.dataElevacao || null,
  })
  const clientError = !validation.success ? validation.error : null

  function clientErrorFor(field: string): string | undefined {
    return touched[field] && clientError ? primeiroErro(clientError, field) : undefined
  }

  function handleField(field: string) {
    return (e: React.ChangeEvent<HTMLInputElement>) => {
      setValues(prev => ({ ...prev, [field]: e.target.value }))
      setTouched(prev => ({ ...prev, [field]: true }))
    }
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    const payload = {
      nome: values.nome.trim(),
      idDeMolay: values.idDeMolay.trim(),
      dataNascimento: values.dataNascimento,
      dataIniciacao: values.dataIniciacao,
      dataElevacao: values.dataElevacao || null,
    }

    const parsed = schema.safeParse(payload)
    if (!parsed.success) {
      const allFields = Object.fromEntries(Object.keys(values).map(k => [k, true]))
      setTouched(allFields)
      return
    }

    setServerErrors({})
    setGlobalError(null)
    setPending(true)

    const result = await editarUsuario(currentUsername, payload)

    setPending(false)

    if (result.success) {
      router.push('/configuracoes/usuarios')
    } else {
      const { fieldErrors, globalError: gErr } = mapUsuarioError(result.error)
      setServerErrors(fieldErrors)
      setGlobalError(gErr)
    }
  }

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-5"
    >
      {globalError && (
        <div
          role="alert"
          className="rounded-lg bg-error/10 p-3 text-sm text-error"
        >
          {globalError}
        </div>
      )}

      <div className="grid gap-5 md:grid-cols-2">
        <FormInput
          label="Username"
          name="username"
          value={currentUsername}
          disabled
          aria-disabled
        />
        <FormInput
          label="Email"
          name="email"
          type="email"
          value={currentEmail ?? ''}
          disabled
          aria-disabled
        />
      </div>

      <FormInput
        label="Nome completo"
        name="nome"
        isRequired
        placeholder="Nome como aparece nos registros"
        value={values.nome}
        onChange={handleField('nome')}
        errorMessage={serverErrors.nome ?? clientErrorFor('nome')}
        aria-invalid={!!(serverErrors.nome ?? clientErrorFor('nome'))}
      />

      <FormInput
        label="ID DeMolay"
        name="idDeMolay"
        isRequired
        placeholder="Ex.: DM0001"
        value={values.idDeMolay}
        onChange={handleField('idDeMolay')}
        errorMessage={serverErrors.idDeMolay ?? clientErrorFor('idDeMolay')}
        aria-invalid={!!(serverErrors.idDeMolay ?? clientErrorFor('idDeMolay'))}
      />

      <div className="grid gap-5 md:grid-cols-3">
        <FormInput
          label="Data de nascimento"
          name="dataNascimento"
          type="date"
          isRequired
          value={values.dataNascimento}
          onChange={handleField('dataNascimento')}
          errorMessage={serverErrors.dataNascimento ?? clientErrorFor('dataNascimento')}
          aria-invalid={!!(serverErrors.dataNascimento ?? clientErrorFor('dataNascimento'))}
        />
        <FormInput
          label="Data de iniciação"
          name="dataIniciacao"
          type="date"
          isRequired
          value={values.dataIniciacao}
          onChange={handleField('dataIniciacao')}
          errorMessage={serverErrors.dataIniciacao ?? clientErrorFor('dataIniciacao')}
          aria-invalid={!!(serverErrors.dataIniciacao ?? clientErrorFor('dataIniciacao'))}
        />
        <FormInput
          label="Data de elevação (opcional)"
          name="dataElevacao"
          type="date"
          value={values.dataElevacao}
          onChange={handleField('dataElevacao')}
          errorMessage={serverErrors.dataElevacao ?? clientErrorFor('dataElevacao')}
          aria-invalid={!!(serverErrors.dataElevacao ?? clientErrorFor('dataElevacao'))}
        />
      </div>

      <div className="flex gap-3 pt-2">
        <Link
          href="/configuracoes/usuarios"
          className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-surface"
        >
          Cancelar
        </Link>
        <SubmitButton
          isPending={pending}
          pendingText="Salvando..."
          className="flex-1 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
        >
          Salvar alterações
        </SubmitButton>
      </div>
    </form>
  )
}
