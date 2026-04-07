'use client'

import LockOutlined from '@mui/icons-material/LockOutlined'
import PersonOutlined from '@mui/icons-material/PersonOutlined'
import { useActionState } from 'react'

import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'

import { authenticate } from '../_actions'

type Props = {
  from?: string
}

export default function LoginForm({ from }: Props) {
  const [state, formAction] = useActionState(authenticate, null)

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
        name="login"
        type="text"
        placeholder="Seu email"
        isRequired
        icon={<PersonOutlined className="h-5 w-5 text-text-secondary" />}
        errorMessage={state?.field_errors?.username}
      />

      <FormInput
        label="Senha"
        name="password"
        type="password"
        placeholder="Sua senha"
        isRequired
        icon={<LockOutlined className="h-5 w-5 text-text-secondary" />}
        errorMessage={state?.field_errors?.password}
      />

      <div className="pt-4">
        <SubmitButton>Conectar</SubmitButton>
      </div>

      {state?.message && !state.field_errors && (
        <p className="pt-2 text-sm text-red-500">{state.message}</p>
      )}
    </form>
  )
}
