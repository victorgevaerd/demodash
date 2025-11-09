'use client'

import LockOutlined from '@mui/icons-material/LockOutlined'
import PersonOutlined from '@mui/icons-material/PersonOutlined'
import { useActionState } from 'react'

import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'

import { authenticate } from '../_actions'

export default function LoginForm() {
  const [state, formAction] = useActionState(authenticate, null)

  return (
    <form
      action={formAction}
      className="w-full space-y-2"
    >
      <FormInput
        label="Login"
        name="login"
        type="text"
        placeholder="Seu email"
        isRequired
        icon={<PersonOutlined className="h-5 w-5 text-text-secondary" />}
      />

      <FormInput
        label="Senha"
        name="password"
        type="password"
        placeholder="Sua senha"
        isRequired
        icon={<LockOutlined className="h-5 w-5 text-text-secondary" />}
      />

      <div className="pt-4">
        <SubmitButton>Conectar</SubmitButton>
      </div>

      {state?.message && <p className="pt-2 text-sm text-red-500">{state.message}</p>}
    </form>
  )
}
