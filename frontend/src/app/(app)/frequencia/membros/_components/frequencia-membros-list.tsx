'use client'

import Link from 'next/link'
import { useState } from 'react'

import { ListError } from '@/components/ui/list-error'
import { Pagination } from '@/components/ui/pagination'
import { SkeletonList } from '@/components/ui/skeleton'
import { cn } from '@/lib/utils'

import { useFrequenciaMembros } from '../../_hooks/use-frequencia-membros'
import type { ResumoFrequenciaMembro } from '../../_types'

const LIMITE_FREQUENCIA = 0.7

function PercentualBarra({ valor }: Readonly<{ valor: number }>) {
  const pct = Math.round(valor * 100)
  const corBarra =
    valor >= LIMITE_FREQUENCIA ? 'bg-success-400' : pct >= 50 ? 'bg-warning' : 'bg-error'
  const corTexto =
    valor >= LIMITE_FREQUENCIA ? 'text-success-400' : pct >= 50 ? 'text-warning' : 'text-error'
  return (
    <div className="flex items-center gap-2">
      <div className="h-1.5 w-16 overflow-hidden rounded-full bg-white/10">
        <div
          className={`h-full rounded-full transition-all ${corBarra}`}
          style={{ width: `${String(Math.min(pct, 100))}%` }}
        />
      </div>
      <span className={`min-w-[2.5rem] text-xs font-medium ${corTexto}`}>{pct}%</span>
    </div>
  )
}

function MembroRow({ membro }: Readonly<{ membro: ResumoFrequenciaMembro }>) {
  const ausencias = membro.total_registros - membro.total_presencas
  const abaixoLimite = membro.percentual < LIMITE_FREQUENCIA
  return (
    <tr
      className={cn(
        'border-b border-white/5 transition-colors hover:bg-white/[0.02]',
        abaixoLimite && 'bg-error/[0.04]'
      )}
    >
      <td className="px-4 py-3">
        <div className="flex items-center gap-2">
          <Link
            href={`/frequencia/membros/${membro.membro_id}`}
            className="text-sm font-medium text-text-primary hover:underline"
          >
            {membro.membro_nome}
          </Link>
          {abaixoLimite && (
            <span className="rounded-full bg-error/15 px-1.5 py-0.5 text-[10px] font-semibold text-error">
              Abaixo de 70%
            </span>
          )}
        </div>
      </td>
      <td className="px-4 py-3 text-sm text-text-secondary">{membro.total_presencas}</td>
      <td className="px-4 py-3 text-sm text-text-secondary">{ausencias}</td>
      <td className="px-4 py-3 text-sm text-text-secondary">{membro.total_registros}</td>
      <td className="px-4 py-3">
        <PercentualBarra valor={membro.percentual} />
      </td>
    </tr>
  )
}

function MembroCard({ membro }: Readonly<{ membro: ResumoFrequenciaMembro }>) {
  const pct = Math.round(membro.percentual * 100)
  const ausencias = membro.total_registros - membro.total_presencas
  const abaixoLimite = membro.percentual < LIMITE_FREQUENCIA
  return (
    <div
      className={cn(
        'rounded-xl border bg-surface p-4',
        abaixoLimite ? 'border-error/40' : 'border-white/10'
      )}
    >
      <div className="flex items-start justify-between">
        <div className="min-w-0">
          <div className="flex flex-wrap items-center gap-1.5">
            <Link
              href={`/frequencia/membros/${membro.membro_id}`}
              className="text-sm font-medium text-text-primary hover:underline"
            >
              {membro.membro_nome}
            </Link>
            {abaixoLimite && (
              <span className="rounded-full bg-error/15 px-1.5 py-0.5 text-[10px] font-semibold text-error">
                Abaixo de 70%
              </span>
            )}
          </div>
          <p className="mt-0.5 text-xs text-text-secondary">
            {membro.total_presencas} pres. · {ausencias} aus. · {membro.total_registros} eventos
          </p>
        </div>
        <span className="shrink-0 text-lg font-bold text-text-primary">{pct}%</span>
      </div>
      <div className="mt-3">
        <PercentualBarra valor={membro.percentual} />
      </div>
    </div>
  )
}

export function FrequenciaMembrosList() {
  const [page, setPage] = useState(0)
  const { membros, totalPages, isLoading, error, mutate } = useFrequenciaMembros(page)

  if (isLoading) return <SkeletonList count={8} />

  if (error) {
    return (
      <ListError
        message={error instanceof Error ? error.message : 'Erro ao carregar frequência.'}
        onRetry={() => void mutate()}
      />
    )
  }

  if (membros.length === 0) {
    return (
      <p className="py-8 text-center text-sm text-text-secondary">
        Nenhum registro de frequência encontrado.
      </p>
    )
  }

  return (
    <div className="space-y-4">
      {/* Tabela — md+ */}
      <div className="hidden md:block">
        <table className="w-full">
          <thead>
            <tr className="border-b border-white/10">
              <th className="px-4 py-2 text-left text-xs font-medium uppercase tracking-wide text-text-secondary">
                Membro
              </th>
              <th className="px-4 py-2 text-left text-xs font-medium uppercase tracking-wide text-text-secondary">
                Presenças
              </th>
              <th className="px-4 py-2 text-left text-xs font-medium uppercase tracking-wide text-text-secondary">
                Ausências
              </th>
              <th className="px-4 py-2 text-left text-xs font-medium uppercase tracking-wide text-text-secondary">
                Total
              </th>
              <th className="px-4 py-2 text-left text-xs font-medium uppercase tracking-wide text-text-secondary">
                Frequência
              </th>
            </tr>
          </thead>
          <tbody>
            {membros.map(m => (
              <MembroRow
                key={m.membro_id}
                membro={m}
              />
            ))}
          </tbody>
        </table>
      </div>

      {/* Cards — mobile */}
      <div className="space-y-3 md:hidden">
        {membros.map(m => (
          <MembroCard
            key={m.membro_id}
            membro={m}
          />
        ))}
      </div>

      <Pagination
        page={page}
        totalPages={totalPages}
        onPrev={() => {
          setPage(p => Math.max(0, p - 1))
        }}
        onNext={() => {
          setPage(p => p + 1)
        }}
      />
    </div>
  )
}
