'use client'

import Visibility from '@mui/icons-material/Visibility'
import VisibilityOff from '@mui/icons-material/VisibilityOff'
import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
import { z } from 'zod'

import { FormInput } from '@/components/ui/form-input'
import { PasswordStrengthIndicator } from '@/components/ui/password-strength-indicator'
import { SubmitButton } from '@/components/ui/submit-button'

import { resetarSenha } from '../_actions'

const schema = z
  .object({
    senhaNova: z
      .string()
      .min(12, 'Mínimo 12 caracteres.')
      .regex(/[a-zA-Z]/, 'Deve conter pelo menos uma letra.')
      .regex(/\d/, 'Deve conter pelo menos um dígito.'),
    confirmarSenha: z.string().min(1, 'Confirme a senha.'),
  })
  .refine(data => data.senhaNova === data.confirmarSenha, {
    message: 'As senhas não coincidem.',
    path: ['confirmarSenha'],
  })

function primeiroErro(error: z.ZodError, campo: string): string | undefined {
  return error.issues.find(issue => issue.path[0] === campo)?.message
}

type Props = { token: string }

export function ResetarSenhaForm({ token }: Readonly<Props>) {
  const router = useRouter()

  const [values, setValues] = useState({ senhaNova: '', confirmarSenha: '' })
  const [touched, setTouched] = useState<Partial<Record<string, boolean>>>({})
  const [showSenha, setShowSenha] = useState(false)
  const [showConfirmar, setShowConfirmar] = useState(false)
  const [pending, setPending] = useState(false)
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [success, setSuccess] = useState(false)

  const validation = schema.safeParse(values)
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

    const parsed = schema.safeParse(values)
    if (!parsed.success) {
      setTouched({ senhaNova: true, confirmarSenha: true })
      return
    }

    setGlobalError(null)
    setPending(true)

    const result = await resetarSenha(token, values.senhaNova)

    setPending(false)

    if (result.success) {
      setSuccess(true)
      setTimeout(() => {
        router.push('/login')
      }, 2000)
    } else {
      const code = result.error.error_code
      if (code === 'TOKEN_INVALIDO') {
        setGlobalError(
          'Link de reset inválido ou expirado. Solicite um novo reset ao administrador.'
        )
      } else if (result.error.status_code === 429) {
        setGlobalError('Muitas tentativas. Aguarde alguns minutos.')
      } else {
        setGlobalError('Ocorreu um erro. Tente novamente.')
      }
    }
  }

  if (success) {
    return (
      <div
        role="status"
        aria-live="polite"
        className="py-4 text-center"
      >
        <p className="text-lg font-semibold text-green-400">Senha redefinida!</p>
        <p className="mt-1 text-sm text-text-secondary">Redirecionando para o login...</p>
      </div>
    )
  }

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-4"
      noValidate
    >
      {globalError && (
        <div
          role="alert"
          aria-live="assertive"
          className="rounded-lg bg-error/10 p-3 text-sm text-error"
        >
          {globalError}
        </div>
      )}

      <div>
        <FormInput
          label="Nova senha"
          name="senhaNova"
          type={showSenha ? 'text' : 'password'}
          isRequired
          autoFocus
          placeholder="Mín. 12 caracteres, com letra e número"
          autoComplete="new-password"
          value={values.senhaNova}
          onChange={handleField('senhaNova')}
          errorMessage={clientErrorFor('senhaNova')}
          aria-invalid={!!clientErrorFor('senhaNova')}
          endIcon={
            <button
              type="button"
              onClick={() => {
                setShowSenha(s => !s)
              }}
              tabIndex={-1}
              aria-label={showSenha ? 'Ocultar senha' : 'Mostrar senha'}
              className="text-text-secondary hover:text-text-primary"
            >
              {showSenha ? (
                <VisibilityOff className="h-5 w-5" />
              ) : (
                <Visibility className="h-5 w-5" />
              )}
            </button>
          }
        />
        <PasswordStrengthIndicator senha={values.senhaNova} />
      </div>

      <FormInput
        label="Confirmar senha"
        name="confirmarSenha"
        type={showConfirmar ? 'text' : 'password'}
        isRequired
        placeholder="Repita a senha"
        autoComplete="new-password"
        value={values.confirmarSenha}
        onChange={handleField('confirmarSenha')}
        errorMessage={clientErrorFor('confirmarSenha')}
        aria-invalid={!!clientErrorFor('confirmarSenha')}
        endIcon={
          <button
            type="button"
            onClick={() => {
              setShowConfirmar(s => !s)
            }}
            tabIndex={-1}
            aria-label={showConfirmar ? 'Ocultar confirmação' : 'Mostrar confirmação'}
            className="text-text-secondary hover:text-text-primary"
          >
            {showConfirmar ? (
              <VisibilityOff className="h-5 w-5" />
            ) : (
              <Visibility className="h-5 w-5" />
            )}
          </button>
        }
      />

      <SubmitButton
        isPending={pending}
        pendingText="Salvando..."
        className="w-full rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
      >
        Redefinir senha
      </SubmitButton>

      <p className="text-center text-xs text-text-secondary">
        Não esperava este email?{' '}
        <Link
          href="/login"
          className="text-action-primary hover:underline"
        >
          Voltar ao login
        </Link>
      </p>
    </form>
  )
}
