'use client'

import { SkeletonList } from '@/components/ui/skeleton'
import type { MeData } from '@/utils/auth'

import { useRoles } from '../_hooks/use-roles'
import { RoleList } from './role-list'

type Props = { me: MeData }

export function RoleListClient({ me }: Readonly<Props>) {
  const { roles, isLoading, error, mutate } = useRoles()

  if (isLoading) {
    return <SkeletonList />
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
