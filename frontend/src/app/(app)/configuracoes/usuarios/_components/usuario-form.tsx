'use client'

import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
import { z } from 'zod'

import { FormAlert } from '@/components/ui/alert'
import { FormInput } from '@/components/ui/form-input'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapUsuarioError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'
import { SystemPermissions } from '@/lib/auth/permissions.generated'

import type { RoleItem } from '../../perfis/_types'
import { criarUsuario } from '../_actions'
import type { UsuarioPayload } from '../_types'

const schema = z
  .object({
    username: z
      .string()
      .min(3, 'Mínimo 3 caracteres.')
      .max(30, 'Máximo 30 caracteres.')
      .regex(/^[a-z0-9_.-]+$/, 'Apenas letras minúsculas, números, ponto, hífen e underscore.'),
    email: z.email('Email inválido.'),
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
    roleIds: z.array(z.string()).min(1, 'Selecione ao menos um perfil.'),
  })
  .refine(data => new Date(data.dataIniciacao) > new Date(data.dataNascimento), {
    message: 'A data de iniciação deve ser posterior à data de nascimento.',
    path: ['dataIniciacao'],
  })
  .refine(
    data => {
      if (!data.dataElevacao) return true
      return new Date(data.dataElevacao) > new Date(data.dataIniciacao)
    },
    { message: 'A data de elevação deve ser posterior à iniciação.', path: ['dataElevacao'] }
  )

function primeiroErro(error: z.ZodError, campo: string): string | undefined {
  return error.issues.find(issue => issue.path[0] === campo)?.message
}

type Props = {
  roles: RoleItem[]
  isSuperuser: boolean
  callerPodeAtribuirRole: boolean
}

function roleTemPermissaoSistema(role: RoleItem): boolean {
  return role.permissions?.some(p => SystemPermissions.has(p.nome as never)) ?? true
}

export function UsuarioForm({ roles, isSuperuser, callerPodeAtribuirRole }: Readonly<Props>) {
  const router = useRouter()

  const [values, setValues] = useState({
    username: '',
    email: '',
    nome: '',
    idDeMolay: '',
    dataNascimento: '',
    dataIniciacao: '',
    dataElevacao: '',
  })
  const [selectedRoleIds, setSelectedRoleIds] = useState<Set<string>>(
    // Pré-seleciona os perfis padrão
    new Set(roles.filter(r => r.padrao).map(r => r.id))
  )
  const [touched, setTouched] = useState<Partial<Record<string, boolean>>>({})
  const [serverErrors, setServerErrors] = useState<Record<string, string | undefined>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  const validation = schema.safeParse({
    ...values,
    dataElevacao: values.dataElevacao || null,
    roleIds: Array.from(selectedRoleIds),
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

  function toggleRole(id: string) {
    setSelectedRoleIds(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
    setTouched(prev => ({ ...prev, roleIds: true }))
  }

  const handleSubmit = async (e: React.SyntheticEvent<HTMLFormElement>) => {
    e.preventDefault()

    const payload: UsuarioPayload = {
      username: values.username.trim(),
      email: values.email.trim(),
      nome: values.nome.trim(),
      idDeMolay: values.idDeMolay.trim(),
      dataNascimento: values.dataNascimento,
      dataIniciacao: values.dataIniciacao,
      dataElevacao: values.dataElevacao || null,
      roleIds: Array.from(selectedRoleIds),
    }

    const parsed = schema.safeParse({ ...payload, roleIds: payload.roleIds })
    if (!parsed.success) {
      const allFields = Object.fromEntries(Object.keys(values).map(k => [k, true])) as Record<
        string,
        boolean
      >
      setTouched({ ...allFields, roleIds: true })
      return
    }

    setServerErrors({})
    setGlobalError(null)
    setPending(true)

    const result = await criarUsuario(payload)

    setPending(false)

    applyActionResult(result, {
      mapper: mapUsuarioError,
      onSuccess: () => {
        router.push('/configuracoes/usuarios')
      },
      setServerErrors,
      setGlobalError,
    })
  }

  const rolesError =
    touched.roleIds && clientError && selectedRoleIds.size === 0
      ? primeiroErro(clientError, 'roleIds')
      : undefined

  const defaultRoleIds = new Set(roles.filter(r => r.padrao).map(r => r.id))

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-5"
    >
      {globalError && <FormAlert>{globalError}</FormAlert>}

      <div className="grid gap-5 md:grid-cols-2">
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

      <fieldset>
        <legend className="mb-2 text-sm font-medium text-text-primary">
          Perfis <span className="text-error">*</span>
        </legend>
        {!callerPodeAtribuirRole && (
          <p className="mb-2 text-xs text-text-secondary">
            Os perfis padrão do sistema serão atribuídos automaticamente.
          </p>
        )}
        {roles.length === 0 ? (
          <p className="text-sm text-text-secondary">
            Nenhum perfil disponível.{' '}
            <Link
              href="/configuracoes/perfis/novo"
              className="text-action-primary hover:underline"
            >
              Criar perfil
            </Link>
          </p>
        ) : (
          <div className="grid grid-cols-2 gap-2 md:grid-cols-3">
            {roles.map(role => {
              const isDefault = defaultRoleIds.has(role.id)
              // Sem ATRIBUIR_ROLE: somente exibe as roles padrão, travadas
              if (!callerPodeAtribuirRole && !isDefault) return null
              const restricted =
                !callerPodeAtribuirRole || (!isSuperuser && roleTemPermissaoSistema(role))
              return (
                <label
                  key={role.id}
                  title={
                    !callerPodeAtribuirRole
                      ? 'Atribuído automaticamente como perfil padrão'
                      : restricted
                        ? 'Requer superusuário para atribuir este perfil'
                        : undefined
                  }
                  className={`flex items-center gap-2 rounded-lg border p-3 text-sm transition-colors ${
                    restricted
                      ? 'cursor-not-allowed border-white/5 opacity-40'
                      : 'cursor-pointer border-white/10 hover:border-white/20 has-[:checked]:border-brand-primary/50 has-[:checked]:bg-brand-primary/5'
                  }`}
                >
                  <input
                    type="checkbox"
                    checked={selectedRoleIds.has(role.id)}
                    onChange={() => {
                      if (!restricted) toggleRole(role.id)
                    }}
                    disabled={restricted}
                    className="rounded"
                  />
                  <span className="text-text-primary">{role.nome}</span>
                </label>
              )
            })}
          </div>
        )}
        {rolesError && (
          <p
            className="mt-1 text-xs text-error"
            role="alert"
          >
            {rolesError}
          </p>
        )}
      </fieldset>

      <div className="flex gap-3 pt-2">
        <Link
          href="/configuracoes/usuarios"
          className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-surface"
        >
          Cancelar
        </Link>
        <SubmitButton
          isPending={pending}
          pendingText="Criando..."
          className="flex-1 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
        >
          Criar Usuário
        </SubmitButton>
      </div>
    </form>
  )
}
