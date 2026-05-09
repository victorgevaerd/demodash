'use client'

import LockOutlined from '@mui/icons-material/LockOutlined'
import PersonOutlined from '@mui/icons-material/PersonOutlined'
import Visibility from '@mui/icons-material/Visibility'
import VisibilityOff from '@mui/icons-material/VisibilityOff'
import { useActionState, useCallback, useState } from 'react'

import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'

import { authenticate } from '../_actions'

type Props = {
  from?: string
}

export default function LoginForm({ from }: Readonly<Props>) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)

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
      {from && (
        <input
          type="hidden"
          name="from"
          value={from}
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
        errorMessage={state?.field_errors?.email}
        value={email}
        onChange={e => {
          setEmail(e.target.value)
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
        errorMessage={state?.field_errors?.password}
        endIcon={passwordToggle}
        value={password}
        onChange={e => {
          setPassword(e.target.value)
        }}
      />

      <div className="pt-4">
        <SubmitButton pendingText="Conectando...">Conectar</SubmitButton>
      </div>

      {state?.message && !state.field_errors && (
        <p className="pt-2 text-sm text-red-500">{state.message}</p>
      )}
    </form>
  )
}
