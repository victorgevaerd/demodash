'use client'

import { useRouter, useSearchParams } from 'next/navigation'

import { Pagination } from '@/components/ui/pagination'

type Props = {
  page: number
  totalPages: number
}

export function TransacoesPagination({ page, totalPages }: Readonly<Props>) {
  const router = useRouter()
  const searchParams = useSearchParams()

  const irPara = (novaPagina: number) => {
    const params = new URLSearchParams(searchParams.toString())
    params.set('page', String(novaPagina))
    router.push(`/financeiro/transacoes?${params.toString()}`)
  }

  return (
    <Pagination
      page={page}
      totalPages={totalPages}
      onPrev={() => {
        irPara(page - 1)
      }}
      onNext={() => {
        irPara(page + 1)
      }}
    />
  )
}
