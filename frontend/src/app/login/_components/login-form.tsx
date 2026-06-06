'use client'

import LockOutlined from '@mui/icons-material/LockOutlined'
import PersonOutlined from '@mui/icons-material/PersonOutlined'
import Visibility from '@mui/icons-material/Visibility'
import VisibilityOff from '@mui/icons-material/VisibilityOff'
import { useActionState, useCallback, useState } from 'react'
import { z } from 'zod'

import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'

import { authenticate } from '../_actions'

const loginSchema = z.object({
  email: z.string().min(1, 'Informe seu email.'),
  password: z.string().min(1, 'Informe sua senha.'),
})

function primeiroErro(error: z.ZodError, campo: string): string | undefined {
  return error.issues.find(issue => issue.path[0] === campo)?.message
}

type Props = {
  para?: string
}

export default function LoginForm({ para }: Readonly<Props>) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [touched, setTouched] = useState({ email: false, password: false })

  const validation = loginSchema.safeParse({ email, password })
  const clientError: z.ZodError | null = validation.success ? null : validation.error
  const isFormValid = validation.success

  function clientErrorFor(field: string): string | undefined {
    const touchedField = touched[field as keyof typeof touched]
    return touchedField && clientError ? primeiroErro(clientError, field) : undefined
  }

  function markTouched(field: keyof typeof touched) {
    setTouched(prev => ({ ...prev, [field]: true }))
  }

  const wrappedAuthenticate = useCallback(
    async (...args: Parameters<typeof authenticate>): ReturnType<typeof authenticate> => {
      let result: Awaited<ReturnType<typeof authenticate>>
      try {
        result = await authenticate(...args)
      } catch {
        return {
          name: 'ClientError',
          error_code: 'NETWORK_ERROR',
          message: 'Não foi possível conectar ao servidor. Verifique sua conexão.',
        }
      }
      if (result.error_code !== 'NETWORK_ERROR') {
        setPassword('')
        setShowPassword(false)
      }
      return result
    },
    []
  )

  const [state, formAction] = useActionState(wrappedAuthenticate, null)

  const passwordToggle = (
    <button
      type="button"
      onClick={() => {
        setShowPassword(prev => !prev)
      }}
      tabIndex={-1}
      aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'}
      className="text-text-secondary hover:text-text-primary"
    >
      {showPassword ? <VisibilityOff className="h-5 w-5" /> : <Visibility className="h-5 w-5" />}
    </button>
  )

  return (
    <form
      action={formAction}
      className="w-full space-y-2"
    >
      {para && (
        <input
          type="hidden"
          name="para"
          value={para}
        />
      )}

      <FormInput
        label="Login"
        name="email"
        type="email"
        placeholder="Seu email"
        autoComplete="username"
        isRequired
        icon={<PersonOutlined className="h-5 w-5 text-text-secondary" />}
        errorMessage={state?.field_errors?.email ?? clientErrorFor('email')}
        value={email}
        onChange={e => {
          setEmail(e.target.value)
        }}
        onBlur={() => {
          markTouched('email')
        }}
      />

      <FormInput
        label="Senha"
        name="password"
        type={showPassword ? 'text' : 'password'}
        placeholder="Sua senha"
        autoComplete="current-password"
        isRequired
        icon={<LockOutlined className="h-5 w-5 text-text-secondary" />}
        errorMessage={state?.field_errors?.password ?? clientErrorFor('password')}
        endIcon={passwordToggle}
        value={password}
        onChange={e => {
          setPassword(e.target.value)
        }}
        onBlur={() => {
          markTouched('password')
        }}
      />

      <div className="pt-4">
        <SubmitButton
          pendingText="Conectando..."
          disabled={!isFormValid}
        >
          Conectar
        </SubmitButton>
      </div>

      {state?.message && !state.field_errors && (
        <p
          role="alert"
          className="pt-2 text-sm text-error"
        >
          {state.message}
        </p>
      )}
    </form>
  )
}
