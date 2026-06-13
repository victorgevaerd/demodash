import Link from 'next/link'

import type { EventoItem, TipoEvento } from '../calendario/_types'
import {
  CABECALHO_SEMANA,
  chaveDiaLocal,
  diasNoMes,
  nomeMes,
  offsetPrimeiroDia,
} from '../calendario/_utils/calendario-datas'

const TIPO_EVENTO_COR: Record<TipoEvento, string> = {
  SESSAO: 'bg-brand-primary',
  REUNIAO: 'bg-action-primary',
  SOCIAL: 'bg-success-400',
  EXTERNO: 'bg-warning',
  OUTRO: 'bg-white/40',
}

type Props = {
  eventos: EventoItem[]
  ano: number
  mes: number
  hoje: string
}

export function MiniCalendario({ eventos, ano, mes, hoje }: Readonly<Props>) {
  const totalDias = diasNoMes(ano, mes)
  const offset = offsetPrimeiroDia(ano, mes)
  const nomeDoMes = nomeMes(ano, mes)

  const eventosPorDia = new Map<string, Set<TipoEvento>>()
  for (const evento of eventos) {
    const chave = chaveDiaLocal(evento.data_inicio)
    const tipos = eventosPorDia.get(chave) ?? new Set<TipoEvento>()
    tipos.add(evento.tipo)
    eventosPorDia.set(chave, tipos)
  }

  return (
    <div className="rounded-xl border border-white/10 bg-surface p-4">
      <div className="mb-3 flex items-center justify-between">
        <h2 className="text-sm font-semibold capitalize text-text-primary">
          {nomeDoMes} {ano}
        </h2>
        <Link
          href="/calendario"
          className="text-xs text-brand-primary hover:underline"
        >
          Ver calendário
        </Link>
      </div>

      <div className="mb-1 grid grid-cols-7 text-center">
        {CABECALHO_SEMANA.map(d => (
          <span
            key={d}
            className="text-[10px] font-medium text-text-secondary"
          >
            {d}
          </span>
        ))}
      </div>

      <div className="grid grid-cols-7">
        {Array.from({ length: offset }).map((_, i) => (
          <div key={`off-${String(i)}`} />
        ))}
        {Array.from({ length: totalDias }).map((_, i) => {
          const num = i + 1
          const mm = String(mes + 1).padStart(2, '0')
          const dd = String(num).padStart(2, '0')
          const chave = `${String(ano)}-${mm}-${dd}`
          const isHoje = chave === hoje
          const tipos = eventosPorDia.get(chave)

          return (
            <div
              key={chave}
              className={`flex flex-col items-center py-1 ${isHoje ? 'rounded bg-action-primary/20' : ''}`}
            >
              <span
                className={`text-xs leading-none ${
                  isHoje ? 'font-bold text-action-primary' : 'text-text-primary'
                }`}
              >
                {num}
              </span>
              {tipos && tipos.size > 0 && (
                <div className="mt-0.5 flex gap-0.5">
                  {Array.from(tipos)
                    .slice(0, 3)
                    .map(tipo => (
                      <span
                        key={tipo}
                        className={`h-1 w-1 rounded-full ${TIPO_EVENTO_COR[tipo]}`}
                      />
                    ))}
                </div>
              )}
            </div>
          )
        })}
      </div>
    </div>
  )
}
