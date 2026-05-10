'use client'

import { useRouter } from 'next/navigation'
import { useState } from 'react'

import type { Permission } from '@/lib/auth/permissions.generated'
import { PermissionLabels } from '@/lib/auth/permissions.generated'

import { criarRole, editarRole } from '../_actions'
import type { PermissionItem } from '../_types'

type Props = {
  mode: 'criar' | 'editar'
  roleId?: string
  initialData?: {
    nome: string
    descricao: string | null
    permissionIds: string[]
  }
  permissions: PermissionItem[]
  isSuperuser: boolean
}

const NOME_REGEX = /^[\p{L}\p{N}_\- ]+$/u

export function RoleForm({ mode, roleId, initialData, permissions, isSuperuser }: Props) {
  const router = useRouter()
  const [nome, setNome] = useState(initialData?.nome ?? '')
  const [descricao, setDescricao] = useState(initialData?.descricao ?? '')
  const [selectedIds, setSelectedIds] = useState<Set<string>>(
    new Set(initialData?.permissionIds ?? [])
  )
  const [errors, setErrors] = useState<Record<string, string>>({})
  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)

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

  const validate = (): Record<string, string> => {
    const errs: Record<string, string> = {}
    const trimmed = nome.trim()
    if (trimmed.length < 3) errs.nome = 'O nome deve ter ao menos 3 caracteres.'
    else if (trimmed.length > 60) errs.nome = 'O nome deve ter no máximo 60 caracteres.'
    else if (!NOME_REGEX.test(trimmed))
      errs.nome = 'O nome deve conter apenas letras, números, espaços, hifens ou underscores.'
    if (selectedIds.size === 0) errs.permissionIds = 'Selecione ao menos uma permissão.'
    return errs
  }

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    const errs = validate()
    if (Object.keys(errs).length > 0) {
      setErrors(errs)
      return
    }
    setErrors({})
    setGlobalError(null)
    setPending(true)

    const payload = {
      nome: nome.trim(),
      descricao: descricao.trim() || null,
      permissionIds: Array.from(selectedIds),
    }

    const result =
      mode === 'criar' ? await criarRole(payload) : await editarRole(roleId ?? '', payload)

    setPending(false)

    if (result.success) {
      router.push('/configuracoes/perfis')
    } else {
      const err = result.error
      if (err.error_code === 'ROLE_NOME_DUPLICADO') {
        setErrors({ nome: 'Já existe um perfil com este nome.' })
      } else if (err.error_code === 'PERMISSAO_SISTEMA_REQUER_ADMIN') {
        setGlobalError('Atribuição de permissões do sistema requer privilégios de administrador.')
      } else if (err.field_errors && Object.keys(err.field_errors).length > 0) {
        setErrors(err.field_errors)
      } else {
        setGlobalError(err.message)
      }
    }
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

      <div>
        <label
          htmlFor="nome"
          className="mb-1 block text-sm font-medium text-text-primary"
        >
          Nome <span className="text-error">*</span>
        </label>
        <input
          id="nome"
          type="text"
          value={nome}
          onChange={e => {
            setNome(e.target.value)
          }}
          aria-invalid={!!errors.nome}
          aria-describedby={errors.nome ? 'nome-error' : undefined}
          className={`w-full rounded-lg border bg-background px-3 py-2 text-text-primary outline-none focus:ring-2 focus:ring-brand-primary ${
            errors.nome ? 'border-error ring-1 ring-error' : 'border-white/10'
          }`}
          placeholder="Ex.: Secretário"
        />
        {errors.nome && (
          <p
            id="nome-error"
            role="alert"
            className="mt-1 text-xs text-error"
          >
            {errors.nome}
          </p>
        )}
      </div>

      <div>
        <label
          htmlFor="descricao"
          className="mb-1 block text-sm font-medium text-text-primary"
        >
          Descrição <span className="text-text-secondary">(opcional)</span>
        </label>
        <textarea
          id="descricao"
          value={descricao}
          onChange={e => {
            setDescricao(e.target.value)
          }}
          rows={3}
          className="w-full rounded-lg border border-white/10 bg-background px-3 py-2 text-text-primary outline-none focus:ring-2 focus:ring-brand-primary"
          placeholder="Descreva o propósito deste perfil..."
        />
      </div>

      <div>
        <p className="mb-2 text-sm font-medium text-text-primary">
          Permissões <span className="text-error">*</span>
        </p>
        {errors.permissionIds && (
          <p
            role="alert"
            className="mb-2 text-xs text-error"
          >
            {errors.permissionIds}
          </p>
        )}
        <div className="grid gap-2 sm:grid-cols-2">
          {permissions.map(p => (
            <label
              key={p.id}
              className={`flex cursor-pointer items-center gap-3 rounded-lg border px-3 py-2 transition-colors ${
                selectedIds.has(p.id)
                  ? 'border-brand-primary bg-brand-primary/10 text-text-primary'
                  : 'border-white/10 bg-surface text-text-secondary hover:border-white/20'
              }`}
            >
              <input
                type="checkbox"
                className="accent-brand-primary"
                checked={selectedIds.has(p.id)}
                onChange={() => {
                  togglePermission(p.id)
                }}
              />
              <span className="text-sm">{PermissionLabels[p.nome as Permission]}</span>
              {p.sistema && isSuperuser && (
                <span className="ml-auto rounded bg-yellow-500/20 px-1 text-xs text-yellow-400">
                  Sistema
                </span>
              )}
            </label>
          ))}
        </div>
      </div>

      <div className="flex gap-3 pt-2">
        <button
          type="button"
          onClick={() => {
            router.push('/configuracoes/perfis')
          }}
          className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-surface"
        >
          Cancelar
        </button>
        <button
          type="submit"
          disabled={pending}
          className="flex-1 rounded-lg bg-brand-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-brand-primary/90 disabled:opacity-50"
        >
          {pending ? 'Salvando...' : mode === 'criar' ? 'Criar Perfil' : 'Salvar Alterações'}
        </button>
      </div>
    </form>
  )
}
