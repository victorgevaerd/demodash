'use client'

import { useState } from 'react'

import { Pagination } from '@/components/ui/pagination'
import { SkeletonList } from '@/components/ui/skeleton'
import type { MeData } from '@/utils/auth'

import { useRoles } from '../_hooks/use-roles'
import { RoleList } from './role-list'

type Props = { me: MeData }

export function RoleListClient({ me }: Readonly<Props>) {
  const [page, setPage] = useState(0)
  const { roles, totalPages, isLoading, error, mutate } = useRoles(page)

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
    <div className="space-y-4">
      <RoleList
        roles={roles}
        me={me}
        onMutate={() => {
          void mutate()
        }}
      />
      <Pagination
        page={page}
        totalPages={totalPages}
        onPrev={() => {
          setPage(p => p - 1)
        }}
        onNext={() => {
          setPage(p => p + 1)
        }}
      />
    </div>
  )
}
