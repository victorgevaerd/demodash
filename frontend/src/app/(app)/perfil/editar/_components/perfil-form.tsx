'use client'

import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
import { z } from 'zod'

import { atualizarPerfil } from '@/app/(app)/perfil/_actions'
import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapUsuarioError } from '@/lib/api/error-mapper'

const schema = z.object({
  email: z.email('Email inválido.'),
  nome: z.string().min(2, 'Mínimo 2 caracteres.').max(120, 'Máximo 120 caracteres.'),
  dataNascimento: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, 'Data inválida.')
    .refine(v => new Date(v) < new Date(), 'A data de nascimento deve ser no passado.'),
})

type Props = {
  currentUsername: string
  currentEmail: string
  currentNome: string
  currentDataNascimento: string
}

export function PerfilForm({
  currentUsername,
  currentEmail,
  currentNome,
  currentDataNascimento,
}: Readonly<Props>) {
  const router = useRouter()

  const [values, setValues] = useState({
    email: currentEmail,
    nome: currentNome,
    dataNascimento: currentDataNascimento,
  })
  const [touched, setTouched] = useState<Record<string, boolean>>({
    email: !currentEmail,
    nome: !currentNome,
    dataNascimento: !currentDataNascimento,
  })
  const [serverErrors, setServerErrors] = useState<Record<string, string | undefined>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  const validation = schema.safeParse(values)
  const clientError = !validation.success ? validation.error : null

  function clientErrorFor(field: string) {
    if (!touched[field] || !clientError) return undefined
    return clientError.issues.find(i => i.path[0] === field)?.message
  }

  function handleField(field: string) {
    return (e: React.ChangeEvent<HTMLInputElement>) => {
      setValues(prev => ({ ...prev, [field]: e.target.value }))
      setTouched(prev => ({ ...prev, [field]: true }))
    }
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    const parsed = schema.safeParse(values)
    if (!parsed.success) {
      setTouched({ email: true, nome: true, dataNascimento: true })
      return
    }

    setServerErrors({})
    setGlobalError(null)
    setPending(true)

    const result = await atualizarPerfil(currentUsername, {
      email: values.email.trim(),
      nome: values.nome.trim(),
      dataNascimento: values.dataNascimento,
    })

    setPending(false)

    if (result.success) {
      router.push('/perfil')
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

      <FormInput
        label="Nome de usuário"
        name="username"
        value={currentUsername}
        disabled
        aria-disabled
      />
      <FormInput
        label="Email"
        name="email"
        type="email"
        isRequired
        placeholder="email@exemplo.com"
        value={values.email}
        onChange={handleField('email')}
        errorMessage={serverErrors.email ?? clientErrorFor('email')}
        aria-invalid={!!(serverErrors.email ?? clientErrorFor('email'))}
      />
      <FormInput
        label="Nome completo"
        name="nome"
        isRequired
        placeholder="Ex.: João da Silva"
        value={values.nome}
        onChange={handleField('nome')}
        errorMessage={serverErrors.nome ?? clientErrorFor('nome')}
        aria-invalid={!!(serverErrors.nome ?? clientErrorFor('nome'))}
      />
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

      <div className="flex gap-3 pt-2">
        <Link
          href="/perfil"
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
