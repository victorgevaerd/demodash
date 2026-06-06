'use client'

import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { useState } from 'react'
import { z } from 'zod'

import { FormInput } from '@/components/ui/form-input'
import { FormTextarea } from '@/components/ui/form-textarea'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapRoleError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'

import { criarRole, editarRole } from '../_actions'
import type { PermissionItem, RolePayload } from '../_types'
import { PermissionPicker } from './permission-picker'

const schema = z.object({
  nome: z
    .string()
    .min(3, 'O nome deve ter ao menos 3 caracteres.')
    .max(60, 'O nome deve ter no máximo 60 caracteres.')
    .regex(
      /^[\p{L}\p{N}_\- ]+$/u,
      'O nome deve conter apenas letras, números, espaços, hifens ou underscores.'
    ),
  descricao: z.string().max(255, 'A descrição deve ter no máximo 255 caracteres.').nullable(),
  permissionIds: z.array(z.string()).min(1, 'Selecione ao menos uma permissão.'),
})

function primeiroErro(error: z.ZodError, campo: string): string | undefined {
  return error.issues.find(issue => issue.path[0] === campo)?.message
}

type Props = {
  mode: 'criar' | 'editar'
  roleId?: string
  initialData?: {
    nome: string
    descricao: string | null
    padrao?: boolean
    permissionIds: string[]
  }
  permissions: PermissionItem[]
  isSuperuser: boolean
}

export function RoleForm({ mode, roleId, initialData, permissions, isSuperuser }: Readonly<Props>) {
  const router = useRouter()

  const [nome, setNome] = useState(initialData?.nome ?? '')
  const [descricao, setDescricao] = useState(initialData?.descricao ?? '')
  const [sistema, setSistema] = useState(false)
  const [padrao, setPadrao] = useState(initialData?.padrao ?? false)
  const [selectedIds, setSelectedIds] = useState<Set<string>>(
    new Set(initialData?.permissionIds ?? [])
  )
  const [touched, setTouched] = useState<Partial<Record<'nome' | 'descricao', boolean>>>({})
  const [submitAttempted, setSubmitAttempted] = useState(false)
  const [serverErrors, setServerErrors] = useState<Record<string, string | undefined>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

  const validation = schema.safeParse({
    nome,
    descricao: descricao.trim() || null,
    permissionIds: Array.from(selectedIds),
  })
  const clientError = !validation.success ? validation.error : null

  function clientErrorFor(field: 'nome' | 'descricao'): string | undefined {
    return touched[field] && clientError ? primeiroErro(clientError, field) : undefined
  }

  // Invariante: perfil padrão não pode conter permissões do sistema.
  const padraoComSistema = padrao && permissions.some(p => selectedIds.has(p.id) && p.sistema)

  // Erro de permissões: servidor tem prioridade; depois cai para validação cliente pós-submit.
  const permissionsError =
    serverErrors.permissionIds ??
    (submitAttempted && selectedIds.size === 0 ? 'Selecione ao menos uma permissão.' : undefined)

  const togglePermission = (id: string) => {
    setSelectedIds(prev => {
      const next = new Set(prev)
      if (next.has(id)) {
        next.delete(id)
      } else {
        next.add(id)
      }
      return next
    })
  }

  const toggleModule = (modulePerms: PermissionItem[]) => {
    const allSelected = modulePerms.every(p => selectedIds.has(p.id))
    setSelectedIds(prev => {
      const next = new Set(prev)
      if (allSelected) {
        modulePerms.forEach(p => next.delete(p.id))
      } else {
        modulePerms.forEach(p => next.add(p.id))
      }
      return next
    })
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()

    const payload: RolePayload = {
      nome: nome.trim(),
      descricao: descricao.trim() || null,
      sistema: mode === 'criar' && isSuperuser ? sistema : undefined,
      padrao,
      permissionIds: Array.from(selectedIds),
    }

    const parsed = schema.safeParse(payload)
    if (!parsed.success || padraoComSistema) {
      setTouched({ nome: true, descricao: true })
      setSubmitAttempted(true)
      return
    }

    setServerErrors({})
    setGlobalError(null)
    setPending(true)

    const result =
      mode === 'criar' ? await criarRole(payload) : await editarRole(roleId ?? '', payload)

    setPending(false)

    applyActionResult(result, {
      mapper: mapRoleError,
      onSuccess: () => {
        router.push('/configuracoes/perfis')
      },
      setServerErrors,
      setGlobalError,
    })
  }

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-6"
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
        label="Nome"
        name="nome"
        isRequired
        value={nome}
        onChange={e => {
          setNome(e.target.value)
          setTouched(prev => ({ ...prev, nome: true }))
        }}
        errorMessage={serverErrors.nome ?? clientErrorFor('nome')}
        aria-invalid={!!(serverErrors.nome ?? clientErrorFor('nome'))}
        placeholder="Ex.: Secretário"
      />

      <FormTextarea
        label="Descrição (opcional)"
        name="descricao"
        rows={3}
        value={descricao}
        onChange={e => {
          setDescricao(e.target.value)
          setTouched(prev => ({ ...prev, descricao: true }))
        }}
        errorMessage={serverErrors.descricao ?? clientErrorFor('descricao')}
        placeholder="Descreva o propósito deste perfil..."
      />

      {mode === 'criar' && isSuperuser && (
        <label className="flex cursor-pointer items-center gap-3">
          <input
            type="checkbox"
            checked={sistema}
            onChange={e => {
              setSistema(e.target.checked)
            }}
            className="h-4 w-4 rounded border-white/20 bg-surface accent-action-primary"
          />
          <span className="text-sm text-text-secondary">
            Perfil do sistema{' '}
            <span className="text-xs text-yellow-400">(imutável após criação)</span>
          </span>
        </label>
      )}

      <div className="space-y-1">
        <label className="flex cursor-pointer items-center gap-3">
          <input
            type="checkbox"
            checked={padrao}
            onChange={e => {
              setPadrao(e.target.checked)
            }}
            className="h-4 w-4 rounded border-white/20 bg-surface accent-action-primary"
          />
          <span className="text-sm text-text-secondary">
            Perfil padrão{' '}
            <span className="text-xs text-text-secondary">
              (pré-selecionado ao criar novos usuários)
            </span>
          </span>
        </label>
        {padraoComSistema && (
          <p
            role="alert"
            className="pl-7 text-xs text-error"
          >
            Um perfil padrão não pode conter permissões do sistema.
          </p>
        )}
      </div>

      <PermissionPicker
        permissions={permissions}
        selectedIds={selectedIds}
        isSuperuser={isSuperuser}
        error={permissionsError}
        onTogglePermission={togglePermission}
        onToggleModule={toggleModule}
      />

      <div className="flex gap-3 pt-2">
        <Link
          href="/configuracoes/perfis"
          className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-surface"
        >
          Cancelar
        </Link>
        <SubmitButton
          isPending={pending}
          pendingText="Salvando..."
          className="flex-1 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
        >
          {mode === 'criar' ? 'Criar Perfil' : 'Salvar Alterações'}
        </SubmitButton>
      </div>
    </form>
  )
}
