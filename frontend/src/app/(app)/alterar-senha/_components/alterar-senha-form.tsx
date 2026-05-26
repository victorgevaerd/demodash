'use client'

import LockOutlined from '@mui/icons-material/LockOutlined'
import LockResetOutlined from '@mui/icons-material/LockResetOutlined'
import Visibility from '@mui/icons-material/Visibility'
import VisibilityOff from '@mui/icons-material/VisibilityOff'
import { useActionState, useState } from 'react'
import { z } from 'zod'

import { FormInput } from '@/components/ui/form-input'
import { PasswordStrengthIndicator } from '@/components/ui/password-strength-indicator'
import { SubmitButton } from '@/components/ui/submit-button'

import { alterarSenha, type AlterarSenhaState } from '../_actions'

const schema = z
  .object({
    senhaAtual: z.string().min(1, 'A senha atual é obrigatória.'),
    senhaNova: z
      .string()
      .min(12, 'A nova senha deve ter no mínimo 12 caracteres.')
      .regex(/[a-zA-Z]/, 'A nova senha deve conter pelo menos uma letra.')
      .regex(/\d/, 'A nova senha deve conter pelo menos um dígito.'),
    confirmarSenhaNova: z.string().min(1, 'Confirme a nova senha.'),
  })
  .refine(data => data.senhaNova === data.confirmarSenhaNova, {
    message: 'As senhas não coincidem.',
    path: ['confirmarSenhaNova'],
  })
  .refine(data => data.senhaNova !== data.senhaAtual, {
    message: 'A nova senha deve ser diferente da senha atual.',
    path: ['senhaNova'],
  })

type FormValues = z.infer<typeof schema>

function primeiroErro(error: z.ZodError, campo: string): string | undefined {
  return error.issues.find(issue => issue.path[0] === campo)?.message
}

type Props = {
  para?: string
}

export function AlterarSenhaForm({ para }: Readonly<Props>) {
  const [state, formAction] = useActionState<AlterarSenhaState, FormData>(alterarSenha, null)

  const [values, setValues] = useState<FormValues>({
    senhaAtual: '',
    senhaNova: '',
    confirmarSenhaNova: '',
  })
  const [touched, setTouched] = useState<Partial<Record<keyof FormValues, boolean>>>({})
  const [showSenhaAtual, setShowSenhaAtual] = useState(false)
  const [showSenhaNova, setShowSenhaNova] = useState(false)
  const [showConfirmar, setShowConfirmar] = useState(false)

  const validation = schema.safeParse(values)
  const clientError = !validation.success ? validation.error : null

  const serverFieldErrors: Record<string, string | undefined> = state
    ? (state.field_errors ?? {})
    : {}

  const globalError = state && !state.field_errors ? state.message : null

  const isFormValid = validation.success

  function handleChange(field: keyof FormValues) {
    return (e: React.ChangeEvent<HTMLInputElement>) => {
      setValues(prev => ({ ...prev, [field]: e.target.value }))
      setTouched(prev => ({ ...prev, [field]: true }))
    }
  }

  function clientErrorFor(field: keyof FormValues): string | undefined {
    return touched[field] && clientError ? primeiroErro(clientError, field) : undefined
  }

  function visibilityToggle(show: boolean, setShow: (visible: boolean) => void, label: string) {
    return (
      <button
        type="button"
        onClick={() => {
          setShow(!show)
        }}
        tabIndex={-1}
        aria-label={show ? `Ocultar ${label}` : `Mostrar ${label}`}
        className="text-text-secondary hover:text-text-primary"
      >
        {show ? <VisibilityOff className="h-5 w-5" /> : <Visibility className="h-5 w-5" />}
      </button>
    )
  }

  return (
    <form
      action={formAction}
      className="w-full space-y-2"
      aria-label="Formulário de alteração de senha"
      noValidate
    >
      <input
        type="hidden"
        name="para"
        value={para ?? '/'}
      />
      <FormInput
        label="Senha atual"
        name="senhaAtual"
        type={showSenhaAtual ? 'text' : 'password'}
        placeholder="Sua senha atual"
        autoComplete="current-password"
        isRequired
        icon={<LockOutlined className="h-5 w-5 text-text-secondary" />}
        endIcon={visibilityToggle(showSenhaAtual, setShowSenhaAtual, 'senha atual')}
        errorMessage={serverFieldErrors.senhaAtual ?? clientErrorFor('senhaAtual')}
        value={values.senhaAtual}
        onChange={handleChange('senhaAtual')}
        aria-invalid={!!serverFieldErrors.senhaAtual || !!clientErrorFor('senhaAtual')}
      />

      <div>
        <FormInput
          label="Nova senha"
          name="senhaNova"
          type={showSenhaNova ? 'text' : 'password'}
          placeholder="Mín. 12 caracteres, com letra e número"
          autoComplete="new-password"
          isRequired
          icon={<LockResetOutlined className="h-5 w-5 text-text-secondary" />}
          endIcon={visibilityToggle(showSenhaNova, setShowSenhaNova, 'nova senha')}
          errorMessage={serverFieldErrors.senhaNova ?? clientErrorFor('senhaNova')}
          value={values.senhaNova}
          onChange={handleChange('senhaNova')}
          aria-invalid={!!serverFieldErrors.senhaNova || !!clientErrorFor('senhaNova')}
        />
        <PasswordStrengthIndicator senha={values.senhaNova} />
      </div>

      <FormInput
        label="Confirmar nova senha"
        name="confirmarSenhaNova"
        type={showConfirmar ? 'text' : 'password'}
        placeholder="Repita a nova senha"
        autoComplete="new-password"
        isRequired
        icon={<LockOutlined className="h-5 w-5 text-text-secondary" />}
        endIcon={visibilityToggle(showConfirmar, setShowConfirmar, 'confirmação de senha')}
        errorMessage={clientErrorFor('confirmarSenhaNova')}
        value={values.confirmarSenhaNova}
        onChange={handleChange('confirmarSenhaNova')}
        aria-invalid={!!clientErrorFor('confirmarSenhaNova')}
      />

      <div className="pt-4">
        <SubmitButton
          disabled={!isFormValid}
          pendingText="Alterando..."
        >
          Alterar senha
        </SubmitButton>
      </div>

      {globalError && (
        <p
          role="alert"
          aria-live="polite"
          className="pt-2 text-sm text-error"
        >
          {globalError}
        </p>
      )}
    </form>
  )
}
