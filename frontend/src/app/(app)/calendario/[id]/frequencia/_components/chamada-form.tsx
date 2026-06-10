'use client'

import CancelOutlined from '@mui/icons-material/CancelOutlined'
import CheckCircleOutlined from '@mui/icons-material/CheckCircleOutlined'
import HelpOutlineOutlined from '@mui/icons-material/HelpOutlineOutlined'
import { useRouter } from 'next/navigation'
import { useState } from 'react'

import { FormAlert } from '@/components/ui/alert'
import { SubmitButton } from '@/components/ui/submit-button'
import { mapFrequenciaError } from '@/lib/api/error-mapper'
import { applyActionResult } from '@/lib/api/form-result'

import { salvarChamada } from '../_actions'
import type { ItemChamadaEvento } from '../_types'

type Props = {
  eventoId: string
  chamadaInicial: ItemChamadaEvento[]
}

type EstadoPresenca = boolean | null

function PresencaToggle({
  estado,
  onChange,
  nome,
}: Readonly<{ estado: EstadoPresenca; onChange: (v: EstadoPresenca) => void; nome: string }>) {
  return (
    <div className="flex items-center gap-2">
      <button
        type="button"
        title="Presente"
        onClick={() => {
          onChange(estado === true ? null : true)
        }}
        className={`rounded-full p-1 transition-colors ${
          estado === true ? 'text-success-400' : 'hover:text-success-400 text-text-secondary'
        }`}
        aria-label={`Marcar ${nome} como presente`}
        aria-pressed={estado === true}
      >
        <CheckCircleOutlined fontSize="small" />
      </button>
      <button
        type="button"
        title="Ausente"
        onClick={() => {
          onChange(estado === false ? null : false)
        }}
        className={`rounded-full p-1 transition-colors ${
          estado === false ? 'text-error' : 'text-text-secondary hover:text-error'
        }`}
        aria-label={`Marcar ${nome} como ausente`}
        aria-pressed={estado === false}
      >
        <CancelOutlined fontSize="small" />
      </button>
    </div>
  )
}

function StatusPresencaIcon({ estado }: Readonly<{ estado: EstadoPresenca }>) {
  if (estado === true)
    return (
      <CheckCircleOutlined
        fontSize="small"
        className="text-success-400"
      />
    )
  if (estado === false)
    return (
      <CancelOutlined
        fontSize="small"
        className="text-error"
      />
    )
  return (
    <HelpOutlineOutlined
      fontSize="small"
      className="text-text-secondary opacity-40"
    />
  )
}

export function ChamadaForm({ eventoId, chamadaInicial }: Readonly<Props>) {
  const router = useRouter()

  const [presencas, setPresencas] = useState<Map<string, EstadoPresenca>>(() => {
    const m = new Map<string, EstadoPresenca>()
    for (const item of chamadaInicial) {
      m.set(item.membro_id, item.presente)
    }
    return m
  })

  const [globalError, setGlobalError] = useState<string | null>(null)
  const [pending, setPending] = useState(false)
  const [salvo, setSalvo] = useState(false)

  const totalPresentes = Array.from(presencas.values()).filter(v => v === true).length
  const totalAusentes = Array.from(presencas.values()).filter(v => v === false).length
  const totalNaoMarcados = Array.from(presencas.values()).filter(v => v === null).length

  function setEstado(membroId: string, estado: EstadoPresenca) {
    setPresencas(prev => {
      const next = new Map(prev)
      next.set(membroId, estado)
      return next
    })
    setSalvo(false)
  }

  const handleSubmit = async (e: React.SyntheticEvent<HTMLFormElement>) => {
    e.preventDefault()
    setGlobalError(null)
    setSalvo(false)
    setPending(true)

    // Só envia membros marcados (presente=true ou presente=false)
    const marcados = chamadaInicial.flatMap(item => {
      const estado = presencas.get(item.membro_id)
      if (estado === null || estado === undefined) return []
      return [{ membro_id: item.membro_id, presente: estado }]
    })

    const result = await salvarChamada(eventoId, marcados)
    setPending(false)

    applyActionResult(result, {
      mapper: mapFrequenciaError,
      onSuccess: () => {
        setSalvo(true)
      },
      setGlobalError,
    })
  }

  if (chamadaInicial.length === 0) {
    return (
      <p className="py-8 text-center text-sm text-text-secondary">
        Nenhum membro cadastrado no sistema.
      </p>
    )
  }

  return (
    <form
      onSubmit={e => {
        void handleSubmit(e)
      }}
      className="space-y-4"
    >
      {globalError && <FormAlert>{globalError}</FormAlert>}

      {salvo && (
        <div
          role="status"
          className="bg-success-400/10 text-success-400 rounded-lg px-4 py-2 text-sm"
        >
          Chamada salva com sucesso.
        </div>
      )}

      {/* Resumo */}
      <div className="flex flex-wrap gap-4 text-sm text-text-secondary">
        <span>
          <span className="text-success-400 font-medium">{totalPresentes}</span> presente
          {totalPresentes !== 1 ? 's' : ''}
        </span>
        <span>
          <span className="font-medium text-error">{totalAusentes}</span> ausente
          {totalAusentes !== 1 ? 's' : ''}
        </span>
        {totalNaoMarcados > 0 && (
          <span>
            <span className="font-medium text-text-secondary">{totalNaoMarcados}</span> não marcado
            {totalNaoMarcados !== 1 ? 's' : ''}
          </span>
        )}
      </div>

      {/* Lista de membros */}
      <div className="divide-y divide-white/5 rounded-xl border border-white/10 bg-surface">
        {chamadaInicial.map(item => {
          const estado = presencas.get(item.membro_id) ?? null
          return (
            <div
              key={item.membro_id}
              className="flex items-center gap-3 px-4 py-3"
            >
              <StatusPresencaIcon estado={estado} />
              <span className="min-w-0 flex-1 text-sm text-text-primary">{item.membro_nome}</span>
              <PresencaToggle
                estado={estado}
                onChange={v => {
                  setEstado(item.membro_id, v)
                }}
                nome={item.membro_nome}
              />
            </div>
          )
        })}
      </div>

      <div className="flex gap-3 pt-2">
        <button
          type="button"
          onClick={() => {
            router.back()
          }}
          className="rounded-lg border border-white/10 px-4 py-2 text-sm text-text-secondary transition-colors hover:bg-surface"
        >
          Voltar
        </button>
        <SubmitButton
          isPending={pending}
          pendingText="Salvando..."
          className="flex-1 rounded-lg bg-action-primary px-4 py-2 text-sm font-medium text-white transition-colors hover:bg-action-primary/90 disabled:opacity-50"
        >
          Salvar Chamada
        </SubmitButton>
      </div>
    </form>
  )
}
