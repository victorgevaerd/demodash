'use client'

import type { MeData } from '@/utils/auth'

import { useRoles } from '../_hooks/use-roles'
import { RoleList } from './role-list'

type Props = { me: MeData }

export function RoleListClient({ me }: Readonly<Props>) {
  const { roles, isLoading, error, mutate } = useRoles()

  if (isLoading) {
    return (
      <div className="animate-pulse space-y-3">
        {[1, 2, 3].map(i => (
          <div
            key={i}
            className="h-12 rounded-lg bg-white/5"
          />
        ))}
      </div>
    )
  }

  if (error) {
    return (
      <div
        role="alert"
        className="py-8 text-center text-sm text-error"
      >
        Não foi possível carregar os perfis.{' '}
        <button
          onClick={() => {
            void mutate()
          }}
          className="underline"
        >
          Tentar novamente
        </button>
      </div>
    )
  }

  return (
    <RoleList
      roles={roles}
      me={me}
      onMutate={() => {
        void mutate()
      }}
    />
  )
}
