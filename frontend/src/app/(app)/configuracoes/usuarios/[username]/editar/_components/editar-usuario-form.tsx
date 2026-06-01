'use client'

import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
import { z } from 'zod'

import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapUsuarioError } from '@/lib/api/error-mapper'

import { editarUsuario } from '../_actions'

const usernameSchema = z
  .string()
  .min(3, 'Mínimo 3 caracteres.')
  .max(30, 'Máximo 30 caracteres.')
  .regex(/^[a-z0-9_.-]+$/, 'Apenas letras minúsculas, números, ponto, hífen e underscore.')

const schemaComEmail = z.object({ username: usernameSchema, email: z.email('Email inválido.') })
const schemaSemEmail = z.object({ username: usernameSchema })

type Props = {
  currentUsername: string
  currentEmail?: string | null
}

export function EditarUsuarioForm({ currentUsername, currentEmail }: Readonly<Props>) {
  const router = useRouter()
  const hasEmail = currentEmail != null

  const [values, setValues] = useState({ username: currentUsername, email: currentEmail ?? '' })
  const [touched, setTouched] = useState<Record<string, boolean>>({})
  const [serverErrors, setServerErrors] = useState<Record<string, string | undefined>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  const schema = hasEmail ? schemaComEmail : schemaSemEmail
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
      setTouched(hasEmail ? { username: true, email: true } : { username: true })
      return
    }

    setServerErrors({})
    setGlobalError(null)
    setPending(true)

    const result = await editarUsuario(currentUsername, {
      username: values.username.trim(),
      ...(hasEmail ? { email: values.email.trim() } : {}),
    })

    setPending(false)

    if (result.success) {
      router.push(`/usuarios/${encodeURIComponent(result.data.username)}`)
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
        label="Username"
        name="username"
        isRequired
        placeholder="ex.: joao.silva"
        value={values.username}
        onChange={handleField('username')}
        errorMessage={serverErrors.username ?? clientErrorFor('username')}
        aria-invalid={!!(serverErrors.username ?? clientErrorFor('username'))}
      />
      {hasEmail ? (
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
      ) : (
        <p className="text-sm text-text-secondary">Email não disponível.</p>
      )}

      <div className="flex gap-3 pt-2">
        <Link
          href={`/usuarios/${encodeURIComponent(currentUsername)}`}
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
