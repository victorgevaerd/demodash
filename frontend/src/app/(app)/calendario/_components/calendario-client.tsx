'use client'

import CalendarMonthOutlined from '@mui/icons-material/CalendarMonthOutlined'
import CalendarViewDayOutlined from '@mui/icons-material/CalendarViewDayOutlined'
import FormatListBulletedOutlined from '@mui/icons-material/FormatListBulletedOutlined'
import NavigateBeforeOutlined from '@mui/icons-material/NavigateBeforeOutlined'
import NavigateNextOutlined from '@mui/icons-material/NavigateNextOutlined'
import { useEffect, useRef, useState } from 'react'

import { ListError } from '@/components/ui/list-error'
import { SkeletonList } from '@/components/ui/skeleton'
import type { MeData } from '@/utils/auth'
import { formatarDataLocal } from '@/utils/formatters'

import { useEventos } from '../_hooks/use-eventos'
import { useIsMobile } from '../_hooks/use-is-mobile'
import {
  mesAnterior,
  mesDaChave,
  nomeMes,
  primeiroDiaDoMes,
  proximoMes,
  ultimoDiaDoMes,
} from '../_utils/calendario-datas'
import { CalendarioGrade } from './calendario-grade'
import { EventosAgenda } from './eventos-agenda'
import { EventosDia } from './eventos-dia'

type Visao = 'grade' | 'dia' | 'agenda'

type Props = { me: MeData }

export function CalendarioClient({ me }: Readonly<Props>) {
  const isMobile = useIsMobile()
  const visaoTocada = useRef(false)

  const [visao, setVisao] = useState<Visao>('grade')
  const [diaSelecionado, setDiaSelecionado] = useState(() => formatarDataLocal(new Date()))

  // Ano/mês para navegação na grade e agenda.
  const [ano, setAno] = useState(() => new Date().getFullYear())
  const [mes, setMes] = useState(() => new Date().getMonth())

  // Ajusta a visão padrão conforme o dispositivo, a menos que o usuário já tenha tocado no toggle.
  useEffect(() => {
    if (!visaoTocada.current) {
      setVisao(isMobile ? 'dia' : 'grade')
    }
  }, [isMobile])

  // Na visão por dia, a janela de fetch segue o mês do dia selecionado (derivado, sem efeito).
  // Isso garante que navegar por dias cruzando a virada de mês recarrega os eventos corretos.
  const { ano: anoDia, mes: mesDia } = mesDaChave(diaSelecionado)
  const anoFetch = visao === 'dia' ? anoDia : ano
  const mesFetch = visao === 'dia' ? mesDia : mes

  const de = primeiroDiaDoMes(anoFetch, mesFetch)
  const ate = ultimoDiaDoMes(anoFetch, mesFetch)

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

  const trocarVisao = (v: Visao) => {
    visaoTocada.current = true
    setVisao(v)
  }

  return (
    <div>
      {/* Toolbar: navegação de mês (oculta na visão por dia) + toggle de visão */}
      <div className="mb-4 flex items-center justify-between gap-2">
        {visao !== 'dia' ? (
          <div className="flex items-center gap-2">
            <button
              onClick={irParaMesAnterior}
              className="rounded-lg border border-white/10 p-1.5 text-text-secondary transition-colors hover:bg-surface hover:text-text-primary"
              aria-label="Mês anterior"
            >
              <NavigateBeforeOutlined fontSize="small" />
            </button>
            <h2 className="text-center text-base font-semibold capitalize text-text-primary sm:min-w-[160px]">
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
        ) : (
          /* Espaço reservado para manter o toggle alinhado à direita */
          <div />
        )}

        <div className="flex items-center gap-1 rounded-lg border border-white/10 p-1">
          <button
            onClick={() => {
              trocarVisao('grade')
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
              trocarVisao('dia')
            }}
            className={`rounded p-1.5 transition-colors ${
              visao === 'dia'
                ? 'bg-brand-primary/20 text-brand-primary'
                : 'text-text-secondary hover:text-text-primary'
            }`}
            aria-label="Vista por dia"
            title="Dia"
          >
            <CalendarViewDayOutlined fontSize="small" />
          </button>
          <button
            onClick={() => {
              trocarVisao('agenda')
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
        <ListError
          message="Não foi possível carregar os eventos."
          onRetry={() => {
            void mutate()
          }}
        />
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
      ) : visao === 'dia' ? (
        <EventosDia
          eventos={eventos}
          me={me}
          dia={diaSelecionado}
          onMudarDia={novaChave => {
            setDiaSelecionado(novaChave)
          }}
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
