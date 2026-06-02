'use client'

import { useMemo } from 'react'

import type { Permission } from '@/lib/auth/permissions.generated'
import {
  PermissionActionLabels,
  PermissionModuleLabels,
  PermissionsByModule,
} from '@/lib/auth/permissions.generated'

import type { PermissionItem } from '../_types'
import { MasterCheckbox } from './master-checkbox'

type PermissionPickerProps = {
  permissions: PermissionItem[]
  selectedIds: Set<string>
  isSuperuser: boolean
  error?: string
  onTogglePermission: (id: string) => void
  onToggleModule: (modulePerms: PermissionItem[]) => void
}

export function PermissionPicker({
  permissions,
  selectedIds,
  isSuperuser,
  error,
  onTogglePermission,
  onToggleModule,
}: Readonly<PermissionPickerProps>) {
  const permByNome = useMemo(() => new Map(permissions.map(p => [p.nome, p])), [permissions])

  const modules = useMemo(
    () =>
      Object.entries(PermissionsByModule).flatMap(([modulo, codes]) => {
        const modulePerms = (codes as Permission[])
          .map(code => permByNome.get(code))
          .filter((p): p is PermissionItem => p !== undefined)
        return modulePerms.length > 0 ? [{ modulo, modulePerms }] : []
      }),
    [permByNome]
  )

  return (
    <div>
      <p className="mb-3 text-sm font-medium text-text-primary">
        Permissões <span className="text-error">*</span>
      </p>
      {error && (
        <p
          role="alert"
          className="mb-2 text-xs text-error"
        >
          {error}
        </p>
      )}
      <div className="space-y-3">
        {modules.map(({ modulo, modulePerms }) => {
          const togglable = modulePerms.filter(p => !(p.sistema && !isSuperuser))
          const allSelected = togglable.length > 0 && togglable.every(p => selectedIds.has(p.id))
          const someSelected = togglable.some(p => selectedIds.has(p.id)) && !allSelected
          return (
            <div
              key={modulo}
              className="rounded-lg border border-white/10 bg-background"
            >
              <label
                className={`flex items-center gap-3 px-3 py-2.5 ${togglable.length > 0 ? 'cursor-pointer' : 'cursor-default'}`}
              >
                <MasterCheckbox
                  allSelected={allSelected}
                  someSelected={someSelected}
                  onChange={() => {
                    onToggleModule(togglable)
                  }}
                  disabled={togglable.length === 0}
                />
                <span className="text-sm font-medium text-text-primary">
                  {PermissionModuleLabels[modulo]}
                </span>
              </label>
              <div className="border-t border-white/10 px-3 py-2">
                {modulePerms.map(p => {
                  const locked = p.sistema && !isSuperuser
                  return (
                    <label
                      key={p.id}
                      className={`flex items-center gap-3 rounded-md px-2 py-1.5 transition-colors ${locked ? 'cursor-not-allowed opacity-60' : 'cursor-pointer'} ${
                        selectedIds.has(p.id)
                          ? 'text-text-primary'
                          : 'text-text-secondary hover:text-text-primary'
                      }`}
                    >
                      <input
                        type="checkbox"
                        className="accent-brand-primary"
                        checked={selectedIds.has(p.id)}
                        disabled={locked}
                        onChange={() => {
                          onTogglePermission(p.id)
                        }}
                      />
                      <span className="text-sm">
                        {PermissionActionLabels[p.nome as Permission]}
                      </span>
                      {p.sistema && (
                        <span className="ml-auto rounded bg-yellow-500/20 px-1 text-xs text-yellow-400">
                          Sistema
                        </span>
                      )}
                    </label>
                  )
                })}
              </div>
            </div>
          )
        })}
      </div>
    </div>
  )
}
