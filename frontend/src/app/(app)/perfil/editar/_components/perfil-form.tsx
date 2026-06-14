'use client'

import Link from 'next/link'
import { useState } from 'react'
import { z } from 'zod'

import { atualizarPerfil } from '@/app/(app)/perfil/_actions'
import { FormAlert } from '@/components/ui/alert'
import { FormDatePicker } from '@/components/ui/date-picker'
import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapUsuarioError } from '@/lib/api/error-mapper'
import { comDataNoPassado } from '@/lib/validation/datas'

const schema = z.object({
  nome: z.string().min(2, 'Mínimo 2 caracteres.').max(120, 'Máximo 120 caracteres.'),
  dataNascimento: comDataNoPassado(z.string().regex(/^\d{4}-\d{2}-\d{2}$/, 'Data inválida.')),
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
  const [values, setValues] = useState({
    nome: currentNome,
    dataNascimento: currentDataNascimento,
  })
  const [touched, setTouched] = useState<Record<string, boolean>>({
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

  const handleSubmit = async (e: React.SyntheticEvent<HTMLFormElement>) => {
    e.preventDefault()

    const parsed = schema.safeParse(values)
    if (!parsed.success) {
      setTouched({ nome: true, dataNascimento: true })
      return
    }

    setServerErrors({})
    setGlobalError(null)
    setPending(true)

    const result = await atualizarPerfil(currentUsername, {
      nome: values.nome.trim(),
      dataNascimento: values.dataNascimento,
    })

    // Reached only on error — success calls redirect('/perfil') inside the action
    setPending(false)
    const { fieldErrors, globalError: gErr } = mapUsuarioError(result.error)
    setServerErrors(fieldErrors)
    setGlobalError(gErr)
  }

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-5"
    >
      {globalError && <FormAlert>{globalError}</FormAlert>}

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
        value={currentEmail}
        disabled
        aria-disabled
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
      <FormDatePicker
        label="Data de nascimento"
        name="dataNascimento"
        isRequired
        value={values.dataNascimento}
        onChange={value => {
          setValues(prev => ({ ...prev, dataNascimento: value }))
          setTouched(prev => ({ ...prev, dataNascimento: true }))
        }}
        errorMessage={serverErrors.dataNascimento ?? clientErrorFor('dataNascimento')}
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
