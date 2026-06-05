'use client'

import CalendarMonthOutlined from '@mui/icons-material/CalendarMonthOutlined'
import FormatListBulletedOutlined from '@mui/icons-material/FormatListBulletedOutlined'
import NavigateBeforeOutlined from '@mui/icons-material/NavigateBeforeOutlined'
import NavigateNextOutlined from '@mui/icons-material/NavigateNextOutlined'
import { useState } from 'react'

import { SkeletonList } from '@/components/ui/skeleton'
import type { MeData } from '@/utils/auth'

import { useEventos } from '../_hooks/use-eventos'
import {
  mesAnterior,
  nomeMes,
  primeiroDiaDoMes,
  proximoMes,
  ultimoDiaDoMes,
} from '../_utils/calendario-datas'
import { CalendarioGrade } from './calendario-grade'
import { EventosAgenda } from './eventos-agenda'

type Visao = 'grade' | 'agenda'

type Props = { me: MeData }

export function CalendarioClient({ me }: Readonly<Props>) {
  const hoje = new Date()
  const [ano, setAno] = useState(hoje.getFullYear())
  const [mes, setMes] = useState(hoje.getMonth())
  const [visao, setVisao] = useState<Visao>('grade')

  const de = primeiroDiaDoMes(ano, mes)
  const ate = ultimoDiaDoMes(ano, mes)

  const { eventos, isLoading, error, mutate } = useEventos(de, ate)

  const irParaMesAnterior = () => {
    const { ano: novoAno, mes: novoMes } = mesAnterior(ano, mes)
    setAno(novoAno)
    setMes(novoMes)
  }

  const irParaProximoMes = () => {
    const { ano: novoAno, mes: novoMes } = proximoMes(ano, mes)
    setAno(novoAno)
    setMes(novoMes)
  }

  return (
    <div>
      {/* Toolbar: navegação de mês + toggle de visão */}
      <div className="mb-4 flex items-center justify-between gap-2">
        <div className="flex items-center gap-2">
          <button
            onClick={irParaMesAnterior}
            className="rounded-lg border border-white/10 p-1.5 text-text-secondary transition-colors hover:bg-surface hover:text-text-primary"
            aria-label="Mês anterior"
          >
            <NavigateBeforeOutlined fontSize="small" />
          </button>
          <h2 className="min-w-[160px] text-center text-base font-semibold capitalize text-text-primary">
            {nomeMes(ano, mes)} {ano}
          </h2>
          <button
            onClick={irParaProximoMes}
            className="rounded-lg border border-white/10 p-1.5 text-text-secondary transition-colors hover:bg-surface hover:text-text-primary"
            aria-label="Próximo mês"
          >
            <NavigateNextOutlined fontSize="small" />
          </button>
        </div>

        <div className="flex items-center gap-1 rounded-lg border border-white/10 p-1">
          <button
            onClick={() => {
              setVisao('grade')
            }}
            className={`rounded p-1.5 transition-colors ${
              visao === 'grade'
                ? 'bg-brand-primary/20 text-brand-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
            aria-label="Vista em grade"
            title="Grade mensal"
          >
            <CalendarMonthOutlined fontSize="small" />
          </button>
          <button
            onClick={() => {
              setVisao('agenda')
            }}
            className={`rounded p-1.5 transition-colors ${
              visao === 'agenda'
                ? 'bg-brand-primary/20 text-brand-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
            aria-label="Vista em agenda"
            title="Agenda"
          >
            <FormatListBulletedOutlined fontSize="small" />
          </button>
        </div>
      </div>

      {/* Conteúdo */}
      {isLoading ? (
        <SkeletonList />
      ) : error ? (
        <div
          role="alert"
          className="py-8 text-center text-sm text-error"
        >
          Não foi possível carregar os eventos.{' '}
          <button
            onClick={() => {
              void mutate()
            }}
            className="underline"
          >
            Tentar novamente
          </button>
        </div>
      ) : visao === 'grade' ? (
        <CalendarioGrade
          ano={ano}
          mes={mes}
          eventos={eventos}
          me={me}
          onMutate={() => {
            void mutate()
          }}
        />
      ) : (
        <EventosAgenda
          eventos={eventos}
          me={me}
          onMutate={() => {
            void mutate()
          }}
        />
      )}
    </div>
  )
}
